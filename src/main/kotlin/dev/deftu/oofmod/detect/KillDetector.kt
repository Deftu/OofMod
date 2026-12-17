package dev.deftu.oofmod.detect

import dev.deftu.oofmod.config.OofModConfig
import dev.deftu.oofmod.platform.Platform
import java.util.WeakHashMap

/**
 * Tells when the local player gets a kill, from what they recently hit and from kill messages in chat
 *
 * Entities are keyed by identity and held weakly, so unloaded ones drop out on their own.
 */
object KillDetector {
    // Covers a target knocked into the void or burning to death a few seconds after the last hit.
    private const val KILL_WINDOW_MS = 10_000L

    // The server echoes a melee hit back as a hurt event, which must not be mistaken for a projectile hit.
    private const val MELEE_ECHO_MS = 600L

    // A death event and a kill message for the same victim arrive close together and count once.
    private const val SAME_KILL_MS = 3000L
    private const val MAX_RECENT = 32
    private const val PRUNE_EVERY_MS = 1000L

    private class Hit(val name: String?, var type: KillType, var time: Long)

    private val hits = WeakHashMap<Any, Hit>()
    private val recent = LinkedHashMap<String, Long>()
    private var lastPrune = 0L

    @JvmStatic
    fun onMelee(target: Any) {
        record(target, KillType.MELEE)
    }

    /** [type] is how the local player hurt [target], or null when the server didn't say who did it */
    @JvmStatic
    fun onHurt(target: Any, type: KillType?) {
        val settings = OofModConfig.detection
        if (!settings.enabled) return
        if (type == null) {
            // Every hurt entity in view lands here, so skip the projectile scan for targets that can't count.
            if (!settings.mobKills && !Platform.isOtherPlayer(target)) return
            val existing = hits[target]
            if (existing != null && existing.type == KillType.MELEE && System.currentTimeMillis() - existing.time < MELEE_ECHO_MS) return
        }

        record(target, type ?: Platform.rangedHitOn(target) ?: return)
    }

    @JvmStatic
    fun onDeath(target: Any) {
        val hit = hits.remove(target) ?: return
        val settings = OofModConfig.detection
        if (!settings.enabled || System.currentTimeMillis() - hit.time > KILL_WINDOW_MS) return
        if (hit.name == null && !settings.mobKills) return
        kill(hit.name, hit.type, final = false)
    }

    /** [parsed] is [line] read as a kill message, or null when no known format matched */
    fun onChat(line: String, parsed: KillMessage?, ownName: String) {
        if (parsed != null) {
            if (parsed.killer.equals(ownName, ignoreCase = true)) kill(parsed.victim, parsed.victim?.let(::typeOf) ?: parsed.type, parsed.final)
            return
        }

        // Unknown formats still count when they name both players shortly after a hit, victim first.
        if (hits.isEmpty() || !Words.contains(line, ownName)) return
        val now = System.currentTimeMillis()
        for (hit in hits.values) {
            val name = hit.name ?: continue
            if (now - hit.time > KILL_WINDOW_MS || name.equals(ownName, ignoreCase = true)) continue
            if (!Words.contains(line, name)) continue
            if (line.indexOf(name, ignoreCase = true) > line.indexOf(ownName, ignoreCase = true)) continue
            kill(name, hit.type, ServerMessages.isFinal(line))
            return
        }
    }

    fun clear() {
        hits.clear()
    }

    private fun typeOf(name: String): KillType? {
        val now = System.currentTimeMillis()
        return hits.values.firstOrNull { it.name.equals(name, ignoreCase = true) && now - it.time <= KILL_WINDOW_MS }?.type
    }

    private fun kill(victim: String?, type: KillType?, final: Boolean) {
        val now = System.currentTimeMillis()
        if (victim != null) {
            val key = victim.lowercase()
            val last = recent[key]
            if (last != null && now - last < SAME_KILL_MS) return
            recent.remove(key)
            recent[key] = now
            if (recent.size > MAX_RECENT) recent.remove(recent.keys.first())
            hits.values.removeIf { it.name.equals(victim, ignoreCase = true) }
        }

        KillStreak.onKill(type, final)
    }

    private fun record(target: Any, type: KillType) {
        if (!OofModConfig.detection.enabled) return
        val now = System.currentTimeMillis()
        if (now - lastPrune > PRUNE_EVERY_MS) {
            lastPrune = now
            hits.values.removeIf { now - it.time > KILL_WINDOW_MS }
        }
        val hit = hits[target]
        if (hit != null) {
            hit.type = type
            hit.time = now
        } else {
            hits[target] = Hit(Platform.playerName(target), type, now)
        }
    }
}
