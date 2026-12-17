package dev.deftu.oofmod.detect

import dev.deftu.oofmod.OofMod
import java.util.regex.Pattern
import java.util.regex.PatternSyntaxException

/** Turns messages typed in the settings, like "{victim} was bonked by {killer}", into patterns */
object MessageTemplates {
    private val PLACEHOLDERS = arrayOf(
        "{killer}" to """(?<killer>\w{1,16})""",
        "{victim}" to """(?<victim>\w{1,16})""",
        "{winners}" to """(?<names>.{1,200}?)""",
    )

    fun compile(template: String): Pattern? {
        val text = ServerMessages.clean(template)
        if (text.isEmpty()) return null
        val out = StringBuilder("^")
        var literalStart = 0
        var i = 0
        while (i < text.length) {
            val replacement = if (text[i] == '*') "*" to ".*?" else placeholderAt(text, i)
            if (replacement == null) {
                i++
                continue
            }

            if (i > literalStart) out.append(Pattern.quote(text.substring(literalStart, i)))
            out.append(replacement.second)
            i += replacement.first.length
            literalStart = i
        }

        if (literalStart < text.length) out.append(Pattern.quote(text.substring(literalStart)))
        // Servers often end a line with punctuation the player won't think to type.
        out.append("[.!]*$")
        return try {
            Pattern.compile(out.toString(), Pattern.CASE_INSENSITIVE)
        } catch (e: PatternSyntaxException) {
            OofMod.LOGGER.warn("Skipping message \"{}\": {}", template, e.description)
            null
        }
    }

    private fun placeholderAt(text: String, index: Int): Pair<String, String>? {
        if (text[index] != '{') return null
        return PLACEHOLDERS.firstOrNull { text.startsWith(it.first, index, ignoreCase = true) }
    }
}
