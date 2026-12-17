package dev.deftu.oofmod.detect

import dev.deftu.oofmod.OofMod
import dev.deftu.oofmod.platform.Platform
import org.polyfrost.oneconfig.api.notifications.v1.Notifications

/** Shows what OofMod reads from a chat line pasted into the settings */
object MessageTester {
    fun test(message: String) {
        val line = ServerMessages.clean(message)
        if (line.isEmpty()) {
            Notifications.warning(OofMod.NAME, "Paste a line from chat first.")
            return
        }

        Notifications.info(OofMod.NAME, describe(line, Platform.ownName() ?: "You"))
    }

    private fun describe(line: String, ownName: String): String {
        val winners = ServerMessages.winners(line, ownName)
        if (winners != null) return if (Words.contains(winners, ownName)) "A win for you." else "A list of winners, but you aren't on it."
        if (ServerMessages.isPlayerChat(line)) return "A player talking. OofMod skips those."

        val kill = ServerMessages.parse(line, ownName, othersToo = true)
            ?: return if (ServerMessages.isOwnDeath(line, ownName)) "Your death." else "No match. Add it under Your messages."
        if (kill.victim.equals(ownName, ignoreCase = true)) return "Your death, killed by ${kill.killer}."
        if (!kill.killer.equals(ownName, ignoreCase = true)) return "${kill.killer} killing ${kill.victim ?: "someone"}. Only your kills play a sound."

        val final = if (kill.final) "final kill" else "kill"
        val victim = kill.victim?.let { " of $it" }.orEmpty()
        val method = when (kill.type) {
            KillType.BOW -> " with a bow"
            KillType.THROWABLE -> " with a thrown item"
            else -> ""
        }

        return "Your $final$victim$method."
    }
}
