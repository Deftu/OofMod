package dev.deftu.oofmod.detect

import dev.deftu.oofmod.config.OofModConfig
import dev.deftu.oofmod.platform.Platform
import dev.deftu.oofmod.sound.Cue

/** Tells when the local player dies, from their health, a death message in chat or a death title */
object DeathDetector {
    // Health reaching zero and the death message usually both arrive, and should play one sound.
    private const val DEBOUNCE_MS = 3000L

    private var alive = true
    private var lastDeath = 0L

    fun onTick() {
        if (!Platform.isOwnPlayerDead()) {
            alive = true
            return
        }

        if (alive) {
            alive = false
            onDeath()
        }
    }

    @JvmStatic
    fun onTitle(title: String) {
        if (OofModConfig.detection.enabled && ServerMessages.isDeathTitle(ServerMessages.clean(title))) onDeath()
    }

    fun onDeath() {
        val now = System.currentTimeMillis()
        if (now - lastDeath < DEBOUNCE_MS) return
        lastDeath = now
        KillDetector.clear()
        KillStreak.reset()
        Cue.DEATH.play()
    }
}
