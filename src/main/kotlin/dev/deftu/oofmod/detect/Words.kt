package dev.deftu.oofmod.detect

object Words {
    /** Whether [word] appears in [text] on its own, so "Steve" isn't found inside "Steven" */
    fun contains(text: String, word: String): Boolean {
        var index = text.indexOf(word, ignoreCase = true)
        while (index >= 0) {
            val end = index + word.length
            if ((index == 0 || !isNameChar(text[index - 1])) && (end == text.length || !isNameChar(text[end]))) return true
            index = text.indexOf(word, index + 1, ignoreCase = true)
        }
        return false
    }

    private fun isNameChar(char: Char): Boolean = char.isLetterOrDigit() || char == '_'
}
