package dev.deftu.oofmod.detect

/**
 * Kill, death and win messages from vanilla, minigame servers and the player's own list, built by [MessageFormatLoader]
 *
 * Lines go through [clean] first, which drops color codes and the icon glyphs servers put around names.
 */
object ServerMessages {
    @Volatile
    private var loaded: MessageFormats? = null

    private val formats: MessageFormats
        get() = checkNotNull(loaded) { "The message formats aren't loaded yet" }

    /** Compiles the built-in formats and the player's messages, at startup and whenever the player edits them */
    fun reload() {
        loaded = MessageFormatLoader.load()
    }

    /** Drops color codes and turns anything outside printable ASCII into a single space */
    fun clean(message: String): String {
        val out = StringBuilder(message.length)
        var space = true
        var i = 0
        while (i < message.length) {
            val char = message[i]
            if (char == '§') {
                i += 2
                continue
            }

            if (char.code in 33..126) {
                out.append(char)
                space = false
            } else if (!space) {
                out.append(' ')
                space = true
            }

            i++
        }

        if (out.isNotEmpty() && out[out.length - 1] == ' ') out.setLength(out.length - 1)
        return out.toString()
    }

    /** Whether a cleaned line is a player talking rather than the server, like "<Name> text" or "[MVP+] Name: text" */
    fun isPlayerChat(line: String): Boolean {
        if (line.indexOf(':') >= 0) return true
        val angle = line.indexOf('<')
        return angle == 0 || angle > 0 && line[0] == '[' && line.indexOf(']') == angle - 1
    }

    fun isFinal(line: String): Boolean = formats.finalKill.matcher(line).find()

    /** With [othersToo] false, kills that don't involve the local player may be skipped and return null */
    fun parse(line: String, ownName: String, othersToo: Boolean = false): KillMessage? {
        if (line.length < 8 || line.indexOf(' ') < 0) return null
        // A rule naming both players can only involve the local player when the line has their name.
        val named = othersToo || line.contains(ownName, ignoreCase = true)
        val formats = formats
        // Lines like "Red Bed was dismantled by Bob" read like kills.
        if (formats.notKills.any { line.contains(it) }) return null
        val suffix = formats.finalKill.matcher(line)
        val final = suffix.find()
        val body = if (final) line.substring(0, suffix.start()) else line
        for (rule in formats.kills) {
            if (rule.namesBoth && !named) continue
            val matcher = rule.pattern.matcher(body)
            if (!matcher.find()) continue
            val victim = if (rule.hasVictim) matcher.group("victim") else if (rule.hasKiller) ownName else null
            val killer = if (rule.hasKiller) matcher.group("killer") else ownName
            return KillMessage(victim, killer, final, typeOf(formats, body, victim, killer))
        }

        return null
    }

    /** Whether a cleaned line is the local player dying with no player to blame, like a fall into the void */
    fun isOwnDeath(line: String, ownName: String): Boolean {
        val formats = formats
        for (pattern in formats.deathPatterns) {
            val matcher = pattern.matcher(line)
            if (!matcher.find()) continue
            return !pattern.pattern().contains("(?<victim>") || matcher.group("victim").equals(ownName, ignoreCase = true)
        }

        val prefix = formats.prefix.matcher(line)
        val start = if (prefix.lookingAt()) prefix.end() else 0
        if (!line.startsWith(ownName, start, ignoreCase = true)) return false
        val after = start + ownName.length
        return formats.deathPhrases.any { line.startsWith(it, after, ignoreCase = true) }
    }

    /**
     * The names listed in a game-over line like "Winners: Alice, Bob", or null when [line] isn't one. A line that
     * names no one, like "You won!", gives [ownName].
     */
    fun winners(line: String, ownName: String): String? {
        for (pattern in formats.winners) {
            val matcher = pattern.matcher(line)
            if (!matcher.find()) continue
            return if (pattern.pattern().contains("(?<names>")) matcher.group("names") else ownName
        }

        return null
    }

    fun isWinTitle(title: String): Boolean = formats.winTitles.any { title.contains(it, ignoreCase = true) }

    fun isDeathTitle(title: String): Boolean = formats.deathTitles.any { title.contains(it, ignoreCase = true) }

    // Skips words that are one of the names, so a player called "Bow" doesn't make every kill a bow kill.
    private fun typeOf(formats: MessageFormats, line: String, victim: String?, killer: String): KillType? = when {
        formats.bowWords.any { isMethod(line, it, victim, killer) } -> KillType.BOW
        formats.throwableWords.any { isMethod(line, it, victim, killer) } -> KillType.THROWABLE
        else -> null
    }

    private fun isMethod(line: String, word: String, victim: String?, killer: String): Boolean =
        !word.equals(victim, ignoreCase = true) && !word.equals(killer, ignoreCase = true) && Words.contains(line, word)
}
