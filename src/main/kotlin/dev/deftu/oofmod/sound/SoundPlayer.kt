package dev.deftu.oofmod.sound

import dev.deftu.oofmod.OofMod
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.ThreadLocalRandom
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import javax.sound.sampled.LineEvent
import kotlin.math.log10

/**
 * Plays sound files through Java Sound, separately from Minecraft's own sound engine
 *
 * Reading folders, decoding files and opening clips all happen on one background thread, so a slow disk never stalls
 * the game. The cache and the warned set are only touched from that thread.
 */
object SoundPlayer {
    /** Each playing clip holds a mixer line, and spam clicking can otherwise exhaust them */
    private const val MAX_PLAYING = 16
    private const val MAX_CACHED = 8
    private const val MAX_WARNED = 64

    private val executor = Executors.newSingleThreadExecutor { Thread(it, "${OofMod.NAME} Sound").apply { isDaemon = true } }
    private val playing = AtomicInteger()
    private val clips = ConcurrentHashMap.newKeySet<Clip>()

    private val cache = object : LinkedHashMap<String, LoadedSound>(MAX_CACHED, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, LoadedSound>) = size > MAX_CACHED
    }

    /** Problems already reported, so a broken sound doesn't send a notification every time it plays */
    private val warned = HashSet<Any>()

    /** [volume] is linear, from 0 to 1, and [file] can be a folder to play a random sound from */
    fun play(file: File?, volume: Float, pitch: Float) {
        if (volume <= 0f) return
        if (playing.incrementAndGet() > MAX_PLAYING) {
            playing.decrementAndGet()
            return
        }

        executor.execute {
            val sound = load(pick(file))
            if (sound != null) start(sound, volume, pitch) else playing.decrementAndGet()
        }
    }

    /** Plays the sound and reports any problem with it again, even if it was already reported */
    fun preview(file: File?, volume: Float, pitch: Float) {
        executor.execute(warned::clear)
        play(file, volume, pitch)
    }

    fun stopAll() {
        executor.execute { clips.forEach(Clip::stop) }
    }

    private fun pick(file: File?): File? {
        if (file == null || !file.isDirectory) return file
        val sounds = file.listFiles { child -> child.isFile && child.extension.lowercase() in AudioDecoder.SUPPORTED_EXTENSIONS }
        if (sounds.isNullOrEmpty()) {
            warnOnce(file.absolutePath, "No sounds in folder", "${file.name} has no OGG, MP3, FLAC, WAV, AIFF or AU files.")
            return null
        }

        return sounds[ThreadLocalRandom.current().nextInt(sounds.size)]
    }

    private fun load(file: File?): LoadedSound? {
        if (file == null) {
            warnOnce(Unit, "No sound file", "Pick a sound file or folder in the ${OofMod.NAME} settings.")
            return null
        }

        if (!file.isFile) {
            warnOnce(file.absolutePath, "Sound file missing", "${file.path} doesn't exist.")
            return null
        }

        val key = SoundKey(file.absolutePath, file.lastModified(), file.length())
        cache[key.path]?.takeIf { it.key == key }?.let { return it }

        return try {
            val audio = AudioDecoder.decode(file)
            if (audio.truncated) {
                OofMod.LOGGER.warn("{} is very long, only its start will be played", file)
            }

            LoadedSound(key, audio).also {
                cache[key.path] = it
                warned.removeAll { warning -> warning == key.path || (warning is SoundKey && warning.path == key.path) }
            }
        } catch (e: Throwable) {
            OofMod.LOGGER.error("Failed to load sound {}", file, e)
            warnOnce(key, "Couldn't load sound", "${file.name}: ${e.message ?: e::class.java.simpleName}")
            null
        }
    }

    private fun start(sound: LoadedSound, volume: Float, pitch: Float) {
        val clip = try {
            AudioSystem.getClip()
        } catch (e: Exception) {
            playing.decrementAndGet()
            OofMod.LOGGER.error("No audio line available to play a sound", e)
            return
        }

        val released = AtomicBoolean()
        fun release() {
            if (released.compareAndSet(false, true)) {
                clips.remove(clip)
                playing.decrementAndGet()
                // Closing from inside a line listener can deadlock on some mixers
                executor.execute(clip::close)
            }
        }

        clip.addLineListener { if (it.type == LineEvent.Type.STOP) release() }
        try {
            val audio = sound.audio
            clip.open(pitched(audio.format, pitch), audio.data, 0, audio.data.size)
            applyVolume(clip, volume)
            clips.add(clip)
            clip.start()
        } catch (e: Exception) {
            OofMod.LOGGER.error("Failed to play a sound", e)
            release()
        }
    }

    // Playing the samples faster or slower shifts the pitch the same way Minecraft does.
    private fun pitched(format: AudioFormat, pitch: Float): AudioFormat {
        if (pitch == 1f) return format
        val rate = format.sampleRate * pitch
        return AudioFormat(format.encoding, rate, format.sampleSizeInBits, format.channels, format.frameSize, rate, format.isBigEndian)
    }

    private fun applyVolume(clip: Clip, volume: Float) {
        if (volume >= 1f || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) return
        val control = clip.getControl(FloatControl.Type.MASTER_GAIN) as FloatControl
        val decibels = (20.0 * log10(volume.toDouble())).toFloat()
        control.value = decibels.coerceIn(control.minimum, control.maximum)
    }

    private fun warnOnce(key: Any, title: String, message: String) {
        if (warned.size >= MAX_WARNED) warned.clear()
        if (!warned.add(key)) return
        Notifications.error(title, message)
    }
}
