package dev.deftu.oofmod.detect

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dev.deftu.oofmod.OofMod
import dev.deftu.oofmod.config.OofModConfig
import java.io.InputStreamReader
import java.io.Reader
import java.nio.charset.StandardCharsets
import java.util.regex.Pattern
import java.util.regex.PatternSyntaxException

/**
 * Builds [MessageFormats] from the bundled `formats.json` and the messages the player added in the settings
 *
 * The player's messages are tried before the built-in ones, so they win when both match.
 */
object MessageFormatLoader {
    private const val BUNDLED = "/assets/oofmod/formats.json"

    private val bundled: MessageFormats by lazy { readBundled() }

    fun load(): MessageFormats {
        val base = bundled
        val builtIn = OofModConfig.builtInMessages
        val kills = ArrayList<KillRule>()
        for (message in OofModConfig.killMessages) kills.add(KillRule(MessageTemplates.compile(message) ?: continue))
        if (builtIn) kills.addAll(base.kills)

        return MessageFormats(
            kills = kills.toTypedArray(),
            prefix = base.prefix,
            finalKill = base.finalKill,
            notKills = base.notKills,
            deathPhrases = if (builtIn) base.deathPhrases else emptyArray(),
            deathPatterns = templates(OofModConfig.deathMessages),
            winners = templates(OofModConfig.winMessages) + if (builtIn) base.winners else emptyArray(),
            winTitles = words(OofModConfig.winTitles) + if (builtIn) base.winTitles else emptyArray(),
            deathTitles = words(OofModConfig.deathTitles) + if (builtIn) base.deathTitles else emptyArray(),
            bowWords = base.bowWords,
            throwableWords = base.throwableWords,
        )
    }

    private fun templates(messages: Array<String>): Array<Pattern> = messages.mapNotNull(MessageTemplates::compile).toTypedArray()

    private fun words(entries: Array<String>): Array<String> = entries.map(ServerMessages::clean).filter(String::isNotEmpty).toTypedArray()

    private fun readBundled(): MessageFormats {
        val stream = MessageFormatLoader::class.java.getResourceAsStream(BUNDLED) ?: error("$BUNDLED is missing from the jar")
        val json = InputStreamReader(stream, StandardCharsets.UTF_8).use(::parse)
        val parts = LinkedHashMap<String, String>()
        json.getAsJsonObject("parts")?.entrySet()?.forEach { (name, value) -> parts[name] = expand(value.asString, parts) }

        val kills = ArrayList<KillRule>()
        json.getAsJsonArray("kills")?.forEach { element ->
            val regex = element.asJsonObject.get("pattern")?.asString ?: return@forEach
            compile(regex, parts)?.let { kills.add(KillRule(it)) }
        }

        return MessageFormats(
            kills = kills.toTypedArray(),
            prefix = compile("^{PREFIX}", parts) ?: Pattern.compile("^"),
            finalKill = compile(json.get("finalKill").asString, parts) ?: error("finalKill in $BUNDLED isn't a valid pattern"),
            notKills = strings(json.getAsJsonArray("notKills")),
            deathPhrases = strings(json.getAsJsonArray("deaths")),
            deathPatterns = emptyArray(),
            winners = strings(json.getAsJsonArray("winners")).mapNotNull { compile(it, parts) }.toTypedArray(),
            winTitles = strings(json.getAsJsonArray("winTitles")),
            deathTitles = strings(json.getAsJsonArray("deathTitles")),
            bowWords = strings(json.getAsJsonArray("bowWords")),
            throwableWords = strings(json.getAsJsonArray("throwableWords")),
        )
    }

    private fun parse(reader: Reader): JsonObject =
        //? if >=1.21 {
        JsonParser.parseReader(reader).asJsonObject
        //?} else {
        /*JsonParser().parse(reader).asJsonObject
        *///?}

    private fun strings(array: JsonArray?): Array<String> {
        if (array == null) return emptyArray()
        return Array(array.size()) { array.get(it).asString }
    }

    private fun compile(regex: String, parts: Map<String, String>): Pattern? =
        try {
            Pattern.compile(expand(regex, parts), Pattern.CASE_INSENSITIVE)
        } catch (e: PatternSyntaxException) {
            OofMod.LOGGER.warn("Skipping a built-in message pattern that isn't valid: {}", e.description)
            null
        }

    // Parts may use parts declared before them.
    private fun expand(regex: String, parts: Map<String, String>): String {
        var out = regex
        for ((name, value) in parts) out = out.replace("{$name}", value)
        return out
    }
}
