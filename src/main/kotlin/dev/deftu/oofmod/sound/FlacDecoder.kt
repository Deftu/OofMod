package dev.deftu.oofmod.sound

import java.io.EOFException
import java.io.IOException
import java.io.InputStream

/** Decodes FLAC, following the format in RFC 9639 */
internal object FlacDecoder {
    private const val FLAC_MAGIC = 0x664C6143L
    private const val ID3_MAGIC = 0x494433L
    private const val FRAME_SYNC = 0x3FFE

    private val FIXED_COEFFICIENTS = arrayOf(
        longArrayOf(),
        longArrayOf(1),
        longArrayOf(2, -1),
        longArrayOf(3, -3, 1),
        longArrayOf(4, -6, 4, -1),
    )

    fun decode(input: InputStream): DecodedAudio {
        val bits = BitReader(input)
        var magic = bits.read(32)
        // Some taggers put an ID3 tag in front of the FLAC stream.
        if (magic ushr 8 == ID3_MAGIC) {
            bits.read(8)
            val flags = bits.read(8).toInt()
            var size = 0L
            repeat(4) { size = (size shl 7) or (bits.read(8) and 0x7F) }
            bits.skipBytes(size + if (flags and 0x10 != 0) 10 else 0)
            magic = bits.read(32)
        }

        if (magic != FLAC_MAGIC) throw IOException("Not a FLAC file")

        var sampleRate = 0
        var channels = 0
        var depth = 0
        var last = false
        while (!last) {
            last = bits.read(1) == 1L
            val type = bits.read(7).toInt()
            val length = bits.read(24)
            if (type == 0) {
                bits.read(32)
                bits.read(24)
                bits.read(24)
                sampleRate = bits.read(20).toInt()
                channels = bits.read(3).toInt() + 1
                depth = bits.read(5).toInt() + 1
                bits.read(36)
                bits.skipBytes(16)
            } else {
                bits.skipBytes(length)
            }
        }

        if (sampleRate == 0) throw IOException("The FLAC file has no stream info")
        val output = PcmOutput()
        try {
            var more = true
            while (more && !output.full) more = decodeFrame(bits, channels, depth, output)
        } catch (_: EOFException) {
            // A cut-off last frame still leaves everything before it playable.
        }

        return output.finish(AudioDecoder.pcm16(sampleRate.toFloat(), channels))
    }

    private fun decodeFrame(bits: BitReader, channels: Int, depth: Int, output: PcmOutput): Boolean {
        val first = bits.readByteOrEnd()
        if (first < 0) return false
        if ((first shl 6) or bits.read(6).toInt() != FRAME_SYNC) throw IOException("Lost sync between FLAC frames")
        bits.read(2)

        val blockSizeCode = bits.read(4).toInt()
        val sampleRateCode = bits.read(4).toInt()
        val assignment = bits.read(4).toInt()
        bits.read(4)

        // The frame number is UTF-8 style, one to seven bytes.
        var lead = bits.read(8).toInt()
        while (lead >= 0xC0) {
            bits.read(8)
            lead = (lead shl 1) and 0xFF
        }

        val blockSize = when (blockSizeCode) {
            1 -> 192
            in 2..5 -> 576 shl (blockSizeCode - 2)
            6 -> bits.read(8).toInt() + 1
            7 -> bits.read(16).toInt() + 1
            in 8..15 -> 256 shl (blockSizeCode - 8)
            else -> throw IOException("Reserved FLAC block size")
        }

        when (sampleRateCode) {
            12 -> bits.read(8)
            13, 14 -> bits.read(16)
        }

        bits.read(8)

        val samples = Array(channels) { LongArray(blockSize) }
        when (assignment) {
            in 0..7 -> {
                if (assignment + 1 != channels) throw IOException("FLAC frame has the wrong channel count")
                for (channel in 0 until channels) decodeSubframe(bits, depth, samples[channel])
            }

            8 -> {
                decodeSubframe(bits, depth, samples[0])
                decodeSubframe(bits, depth + 1, samples[1])
                for (i in 0 until blockSize) samples[1][i] = samples[0][i] - samples[1][i]
            }

            9 -> {
                decodeSubframe(bits, depth + 1, samples[0])
                decodeSubframe(bits, depth, samples[1])
                for (i in 0 until blockSize) samples[0][i] += samples[1][i]
            }

            10 -> {
                decodeSubframe(bits, depth, samples[0])
                decodeSubframe(bits, depth + 1, samples[1])
                for (i in 0 until blockSize) {
                    val side = samples[1][i]
                    val right = samples[0][i] - (side shr 1)
                    samples[1][i] = right
                    samples[0][i] = right + side
                }
            }

            else -> throw IOException("Reserved FLAC channel assignment")
        }

        bits.alignToByte()
        bits.read(16)

        for (i in 0 until blockSize) {
            for (channel in 0 until channels) output.writeSample(to16Bit(samples[channel][i], depth))
        }

        return true
    }

    private fun decodeSubframe(bits: BitReader, frameDepth: Int, out: LongArray) {
        bits.read(1)
        val type = bits.read(6).toInt()
        var wasted = 0
        if (bits.read(1) == 1L) {
            wasted = 1
            while (bits.read(1) == 0L) wasted++
        }

        val depth = frameDepth - wasted
        when (type) {
            0 -> out.fill(bits.readSigned(depth))

            1 -> for (i in out.indices) out[i] = bits.readSigned(depth)

            in 8..12 -> {
                val order = type - 8
                for (i in 0 until order) out[i] = bits.readSigned(depth)
                readResiduals(bits, order, out)
                restore(out, FIXED_COEFFICIENTS[order], 0)
            }

            in 32..63 -> {
                val order = type - 31
                for (i in 0 until order) out[i] = bits.readSigned(depth)
                val precision = bits.read(4).toInt() + 1
                if (precision == 16) throw IOException("Invalid FLAC coefficient precision")
                val shift = bits.readSigned(5).toInt()
                if (shift < 0) throw IOException("Negative FLAC prediction shift")
                val coefficients = LongArray(order) { bits.readSigned(precision) }
                readResiduals(bits, order, out)
                restore(out, coefficients, shift)
            }

            else -> throw IOException("Reserved FLAC subframe type")
        }

        if (wasted > 0) {
            for (i in out.indices) out[i] = out[i] shl wasted
        }
    }

    private fun readResiduals(bits: BitReader, warmup: Int, out: LongArray) {
        val method = bits.read(2).toInt()
        if (method >= 2) throw IOException("Reserved FLAC residual coding")
        val parameterBits = if (method == 0) 4 else 5
        val escape = if (method == 0) 15 else 31

        val partitions = 1 shl bits.read(4).toInt()
        if (out.size % partitions != 0) throw IOException("FLAC partitions don't fit the block")
        val partitionSize = out.size / partitions
        if (partitionSize < warmup) throw IOException("FLAC partition is smaller than the predictor order")

        var index = warmup
        for (partition in 0 until partitions) {
            val end = (partition + 1) * partitionSize
            val parameter = bits.read(parameterBits).toInt()
            if (parameter < escape) {
                while (index < end) out[index++] = bits.readRice(parameter)
            } else {
                val width = bits.read(5).toInt()
                while (index < end) out[index++] = bits.readSigned(width)
            }
        }
    }

    // Residuals become samples by adding the prediction from the samples before them.
    private fun restore(out: LongArray, coefficients: LongArray, shift: Int) {
        for (i in coefficients.size until out.size) {
            var sum = 0L
            for (j in coefficients.indices) sum += coefficients[j] * out[i - 1 - j]
            out[i] += sum shr shift
        }
    }

    private fun to16Bit(sample: Long, depth: Int): Int =
        if (depth >= 16) (sample shr (depth - 16)).toInt() else (sample shl (16 - depth)).toInt()

    private class BitReader(private val input: InputStream) {
        private var buffer = 0L
        private var count = 0

        /** Reads up to 56 bits as an unsigned number */
        fun read(bits: Int): Long {
            if (bits == 0) return 0
            while (count < bits) {
                val byte = input.read()
                if (byte < 0) throw EOFException()
                buffer = (buffer shl 8) or byte.toLong()
                count += 8
            }

            count -= bits
            return (buffer ushr count) and ((1L shl bits) - 1)
        }

        fun readSigned(bits: Int): Long {
            if (bits == 0) return 0
            return (read(bits) shl (64 - bits)) shr (64 - bits)
        }

        fun readRice(parameter: Int): Long {
            var quotient = 0L
            while (read(1) == 0L) quotient++
            val value = (quotient shl parameter) or read(parameter)
            return (value ushr 1) xor -(value and 1)
        }

        /** The next byte, or -1 at the end of the stream, which only a frame boundary may end on */
        fun readByteOrEnd(): Int {
            if (count >= 8) return read(8).toInt()
            return input.read()
        }

        fun alignToByte() {
            count -= count % 8
        }

        fun skipBytes(bytes: Long) {
            var remaining = bytes - count / 8
            count %= 8
            while (remaining > 0) {
                val skipped = input.skip(remaining)
                if (skipped <= 0) {
                    if (input.read() < 0) throw EOFException()
                    remaining--
                } else {
                    remaining -= skipped
                }
            }
        }
    }
}
