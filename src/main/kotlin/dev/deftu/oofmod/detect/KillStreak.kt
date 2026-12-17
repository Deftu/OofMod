package dev.deftu.oofmod.detect

import dev.deftu.oofmod.config.OofModConfig
import dev.deftu.oofmod.sound.Cue

/** Counts kills since the last death and picks which sound a kill gets */
object KillStreak {
    private const val PITCH_STEP = 0.05f
    private const val MAX_PITCH = 1.5f

    var streak = 0
        private set
    private var multi = 0
    private var lastKill = 0L

    fun onKill(type: KillType?, final: Boolean) {
        val now = System.currentTimeMillis()
        multi = if (now - lastKill <= OofModConfig.multiKillWindow * 1000f) multi + 1 else 1
        lastKill = now
        streak++

        val every = OofModConfig.streakEvery.toInt().coerceAtLeast(2)
        when {
            final && Cue.FINAL_KILL.isOn() -> Cue.FINAL_KILL.play()
            streak % every == 0 && Cue.STREAK.isOn() -> Cue.STREAK.play()
            multi >= 2 && Cue.MULTI_KILL.isOn() -> Cue.MULTI_KILL.play(1f + (multi - 2) * PITCH_STEP * 2f)
            Cue.KILL.isOn() -> {
                val pitch = if (OofModConfig.climbingPitch) (1f + (streak - 1) * PITCH_STEP).coerceAtMost(MAX_PITCH) else 1f
                val own = type?.let(::cueOf)?.takeIf { it.isOn() }
                (own ?: Cue.KILL).play(pitch)
            }
        }
    }

    fun reset() {
        streak = 0
        multi = 0
    }

    private fun cueOf(type: KillType): Cue = when (type) {
        KillType.MELEE -> Cue.MELEE
        KillType.BOW -> Cue.BOW
        KillType.ROD -> Cue.ROD
        KillType.THROWABLE -> Cue.THROWABLE
    }
}
