package dev.deftu.oofmod.sound

import com.jcraft.jogg.Packet
import com.jcraft.jogg.Page
import com.jcraft.jogg.StreamState
import com.jcraft.jogg.SyncState
import com.jcraft.jorbis.Block
import com.jcraft.jorbis.Comment
import com.jcraft.jorbis.DspState
import com.jcraft.jorbis.Info
import java.io.IOException
import java.io.InputStream

/**
 * Decodes Ogg Vorbis with JOrbis, which every supported Minecraft version already ships
 *
 * Only the first logical stream is read, which is all a sound effect ever has
 */
internal object OggDecoder {
    private const val CHUNK = 4096

    fun decode(input: InputStream): DecodedAudio {
        val sync = SyncState()
        val stream = StreamState()
        val page = Page()
        val packet = Packet()
        val info = Info()
        val comment = Comment()
        val dsp = DspState()
        val block = Block(dsp)

        fun feed(): Boolean {
            val index = sync.buffer(CHUNK)
            val read = input.read(sync.data, index, CHUNK)
            if (read <= 0) return false
            sync.wrote(read)
            return true
        }

        sync.init()
        try {
            while (sync.pageout(page) != 1) {
                if (!feed()) throw IOException("Not an Ogg file")
            }

            stream.init(page.serialno())
            info.init()
            comment.init()
            if (stream.pagein(page) < 0 || stream.packetout(packet) != 1 || info.synthesis_headerin(comment, packet) < 0) {
                throw IOException("Not an Ogg Vorbis file")
            }

            var headers = 1
            while (headers < 3) {
                when (sync.pageout(page)) {
                    0 -> if (!feed()) throw IOException("The file ends before its Vorbis headers do")

                    1 -> {
                        stream.pagein(page)
                        while (headers < 3) {
                            val result = stream.packetout(packet)
                            if (result == 0) break
                            if (result < 0 || info.synthesis_headerin(comment, packet) < 0) throw IOException("Corrupt Vorbis header")
                            headers++
                        }
                    }
                }
            }

            dsp.synthesis_init(info)
            block.init(dsp)

            val channels = info.channels
            val output = PcmOutput()
            val pcm = arrayOfNulls<Array<FloatArray>>(1)
            val offsets = IntArray(channels)
            var ended = false
            while (!ended && !output.full) {
                when (sync.pageout(page)) {
                    0 -> if (!feed()) ended = true

                    1 -> {
                        stream.pagein(page)
                        while (!output.full) {
                            val result = stream.packetout(packet)
                            if (result == 0) break
                            if (result < 0) continue
                            if (block.synthesis(packet) == 0) dsp.synthesis_blockin(block)

                            while (!output.full) {
                                val samples = dsp.synthesis_pcmout(pcm, offsets)
                                if (samples <= 0) break
                                val channelData = checkNotNull(pcm[0])
                                for (i in 0 until samples) {
                                    for (channel in 0 until channels) {
                                        val sample = channelData[channel][offsets[channel] + i] * 32767f
                                        output.writeSample(sample.toInt().coerceIn(-32768, 32767))
                                    }
                                }

                                dsp.synthesis_read(samples)
                            }
                        }

                        if (page.eos() != 0) ended = true
                    }
                }
            }

            return output.finish(AudioDecoder.pcm16(info.rate.toFloat(), channels))
        } finally {
            stream.clear()
            block.clear()
            dsp.clear()
            info.clear()
            sync.clear()
        }
    }
}
