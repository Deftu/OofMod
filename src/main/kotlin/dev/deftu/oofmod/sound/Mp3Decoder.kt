package dev.deftu.oofmod.sound

import javazoom.jl.decoder.Bitstream
import javazoom.jl.decoder.Decoder
import javazoom.jl.decoder.SampleBuffer
import java.io.IOException
import java.io.InputStream
import javax.sound.sampled.AudioFormat

internal object Mp3Decoder {
    fun decode(input: InputStream): DecodedAudio {
        val bitstream = Bitstream(input)
        val decoder = Decoder()
        val output = PcmOutput()
        var format: AudioFormat? = null
        try {
            while (!output.full) {
                val header = bitstream.readFrame() ?: break
                val buffer = decoder.decodeFrame(header, bitstream) as SampleBuffer
                if (format == null) {
                    format = AudioDecoder.pcm16(decoder.outputFrequency.toFloat(), decoder.outputChannels)
                }

                val samples = buffer.buffer
                for (i in 0 until buffer.bufferLength) {
                    output.writeSample(samples[i].toInt())
                }

                bitstream.closeFrame()
            }
        } finally {
            bitstream.close()
        }

        return output.finish(format ?: throw IOException("Not an MP3 file"))
    }
}
