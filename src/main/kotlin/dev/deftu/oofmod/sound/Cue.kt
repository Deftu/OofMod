package dev.deftu.oofmod.sound

import dev.deftu.oofmod.config.OofModConfig
import dev.deftu.oofmod.platform.Platform
import java.io.File
import java.util.concurrent.ThreadLocalRandom

enum class Cue {
    KILL,
    MELEE,
    BOW,
    ROD,
    THROWABLE,
    FINAL_KILL,
    MULTI_KILL,
    STREAK,
    DEATH,
    WIN;

    fun isOn(): Boolean = OofModConfig.detection.enabled && OofModConfig.isOn(this)

    /** [pitchBoost] multiplies the pitch, so streaks can climb */
    fun play(pitchBoost: Float = 1f) {
        if (isOn()) start(OofModConfig.sound(this), pitchBoost, preview = false)
    }

    fun preview() = start(OofModConfig.sound(this), 1f, preview = true)

    private fun start(sound: CueSound, pitchBoost: Float, preview: Boolean) {
        val volume = (OofModConfig.volume / 100f * sound.volume).coerceIn(0f, 1f)
        if (volume <= 0f) return
        var pitch = sound.pitch * pitchBoost
        if (OofModConfig.randomPitch) pitch *= 1f + ThreadLocalRandom.current().nextFloat() * 0.16f - 0.08f
        pitch = pitch.coerceIn(0.5f, 2f)

        if (sound.choice != SoundChoice.FILE && sound.choice != SoundChoice.FOLDER) {
            Platform.play(sound.choice, volume, pitch)
            return
        }

        val file = sound.path.takeIf { it.isNotBlank() }?.let(::File)
        val scaled = volume * Platform.playersVolume()
        if (preview) SoundPlayer.preview(file, scaled, pitch) else SoundPlayer.play(file, scaled, pitch)
    }

    companion object {
        /** Stops every sound OofMod is playing. Call it on the game thread. */
        fun stopAll() {
            Platform.stopSounds()
            SoundPlayer.stopAll()
        }
    }
}
