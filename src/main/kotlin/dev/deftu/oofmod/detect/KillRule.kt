package dev.deftu.oofmod.detect

import java.util.regex.Pattern

/**
 * A kill message pattern. A missing victim or killer group means the local player is that side, and a pattern
 * with neither is a kill by the local player that doesn't name the victim.
 */
class KillRule(val pattern: Pattern) {
    val hasVictim = pattern.pattern().contains("(?<victim>")
    val hasKiller = pattern.pattern().contains("(?<killer>")
    val namesBoth = hasVictim && hasKiller
}
