package dev.deftu.oofmod.detect

import java.util.regex.Pattern

/** Everything [ServerMessages] matches against, from the bundled `formats.json` and the player's own messages */
class MessageFormats(
    val kills: Array<KillRule>,
    val prefix: Pattern,
    val finalKill: Pattern,
    val notKills: Array<String>,
    val deathPhrases: Array<String>,
    val deathPatterns: Array<Pattern>,
    val winners: Array<Pattern>,
    val winTitles: Array<String>,
    val deathTitles: Array<String>,
    val bowWords: Array<String>,
    val throwableWords: Array<String>,
)
