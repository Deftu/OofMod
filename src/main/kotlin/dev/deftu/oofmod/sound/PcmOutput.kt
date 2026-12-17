package dev.deftu.oofmod.sound

import java.io.ByteArrayOutputStream
import java.io.IOException
import javax.sound.sampled.AudioFormat

/** Collects PCM bytes and stops accepting more once [AudioDecoder.MAX_BYTES] is reached */
internal class PcmOutput {
    private val bytes = ByteArrayOutputStream()
    var full = false
        private set

    fun write(buffer: ByteArray, length: Int) {
        val room = AudioDecoder.MAX_BYTES - bytes.size()
        if (length >= room) {
            bytes.write(buffer, 0, room)
            full = true
        } else {
            bytes.write(buffer, 0, length)
        }
    }

    fun writeSample(sample: Int) {
        if (full) return
        bytes.write(sample and 0xFF)
        bytes.write((sample shr 8) and 0xFF)
        if (bytes.size() >= AudioDecoder.MAX_BYTES) full = true
    }

    fun finish(format: AudioFormat): DecodedAudio {
        if (bytes.size() == 0) throw IOException("The file has no audio in it")
        val frameSize = format.frameSize.coerceAtLeast(1)
        val data = bytes.toByteArray().let { it.copyOf(it.size - it.size % frameSize) }
        return DecodedAudio(format, data, full)
    }
}
