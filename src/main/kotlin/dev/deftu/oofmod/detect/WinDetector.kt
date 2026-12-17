package dev.deftu.oofmod.detect

import dev.deftu.oofmod.config.OofModConfig
import dev.deftu.oofmod.sound.Cue

/** Tells when the local player wins a game, from the title the server shows or the winners listed in chat */
object WinDetector {
    // Servers often send a win title more than once, and a winners line next to it.
    private const val DEBOUNCE_MS = 10_000L

    private var lastWin = 0L

    @JvmStatic
    fun onTitle(title: String) {
        if (OofModConfig.detection.enabled && ServerMessages.isWinTitle(ServerMessages.clean(title))) win()
    }

    /** Returns whether [line] listed the winners, whether or not the local player was one of them */
    fun onChat(line: String, ownName: String): Boolean {
        val winners = ServerMessages.winners(line, ownName) ?: return false
        if (Words.contains(winners, ownName)) win()
        return true
    }

    private fun win() {
        val now = System.currentTimeMillis()
        if (now - lastWin < DEBOUNCE_MS) return
        lastWin = now
        Cue.WIN.play()
    }
}
