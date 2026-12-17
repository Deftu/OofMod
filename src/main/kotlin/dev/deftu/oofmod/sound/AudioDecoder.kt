package dev.deftu.oofmod.sound

import java.io.File
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioInputStream
import javax.sound.sampled.AudioSystem

/** Decodes a sound file into PCM that a Java Sound clip can play */
object AudioDecoder {
    val SUPPORTED_EXTENSIONS = arrayOf("ogg", "mp3", "flac", "wav", "aiff", "aif", "au")

    /** Roughly 45 seconds of 16-bit stereo audio, far longer than any hit sound needs to be */
    const val MAX_BYTES = 8 * 1024 * 1024

    fun decode(file: File): DecodedAudio = when (file.extension.lowercase()) {
        "ogg" -> file.inputStream().buffered().use(OggDecoder::decode)
        "mp3" -> file.inputStream().buffered().use(Mp3Decoder::decode)
        "flac" -> file.inputStream().buffered().use(FlacDecoder::decode)
        else -> AudioSystem.getAudioInputStream(file).use { raw -> toPcm(raw).use(::readPcm) }
    }

    private fun toPcm(stream: AudioInputStream): AudioInputStream {
        val format = stream.format
        if (format.encoding == AudioFormat.Encoding.PCM_SIGNED || format.encoding == AudioFormat.Encoding.PCM_UNSIGNED) {
            return stream
        }

        val target = pcm16(format.sampleRate, format.channels)
        return AudioSystem.getAudioInputStream(target, stream)
    }

    private fun readPcm(stream: AudioInputStream): DecodedAudio {
        val output = PcmOutput()
        val buffer = ByteArray(8192)
        while (!output.full) {
            val read = stream.read(buffer)
            if (read < 0) break
            output.write(buffer, read)
        }

        return output.finish(stream.format)
    }

    fun pcm16(sampleRate: Float, channels: Int) = AudioFormat(sampleRate, 16, channels, true, false)
}
