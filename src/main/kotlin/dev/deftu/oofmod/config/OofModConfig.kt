package dev.deftu.oofmod.config

import dev.deftu.oofmod.OofMod
import dev.deftu.oofmod.detect.MessageTester
import dev.deftu.oofmod.detect.ServerMessages
import dev.deftu.oofmod.sound.AudioDecoder
import dev.deftu.oofmod.sound.Cue
import dev.deftu.oofmod.sound.CueSound
import dev.deftu.oofmod.sound.SoundChoice
import org.polyfrost.oneconfig.api.config.v1.KtConfig
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.platform.v1.DesktopHelper
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper
import java.net.URI

object OofModConfig : KtConfig("oofmod.json", OofMod.NAME, Category.COMBAT, OofMod.ICON) {
    private const val SOUNDS = "Sounds"
    private const val GENERAL = "General"
    private const val KILLS = "Kills"
    private const val KILL_TYPES = "Kill types"
    private const val OTHER = "Deaths and wins"
    private const val SERVERS = "Servers"
    private const val BUILT_IN = "Built in"
    private const val CUSTOM = "Your messages"
    private const val TEST = "Try a message"
    private const val SUPPORT = "Support"

    var enabled by masterToggle(def = false)

    var volume by slider(
        name = "Volume",
        def = 100f,
        min = 0f,
        max = 100f,
        unit = "%",
        description = "How loud OofMod is overall. Every sound also follows your Master and Players volume.",
        category = SOUNDS,
        subcategory = GENERAL,
    )
    var randomPitch by switch(name = "Vary the pitch", def = false, description = "Plays each sound a little higher or lower, so repeats don't sound the same.", category = SOUNDS, subcategory = GENERAL)
    var stopKey by keybind(
        name = "Stop sounds key",
        def = KeybindHelper.builder().action { pressed: Boolean ->
            if (pressed) Cue.stopAll()
            true
        }.build(),
        description = "Stops every sound OofMod is playing. It has no key until you set one.",
        category = SOUNDS,
        subcategory = GENERAL,
    )
    val stopButton by button(name = "Stop sounds", text = "Stop", description = "Stops every sound OofMod is playing.", category = SOUNDS, subcategory = GENERAL) { Cue.stopAll() }

    private val killsGroup = accordion("kills", "Kills", "Plays when you kill a player.", category = SOUNDS, subcategory = KILLS)
    var killSound by switch(name = "Play on kills", def = true, category = SOUNDS, subcategory = KILLS).inside(killsGroup).primary()
    var killChoice by soundChoice(SoundChoice.HURT, KILLS).inside(killsGroup)
    var killFile by soundFile(KILLS).inside(killsGroup)
    var killFolder by soundFolder(KILLS).inside(killsGroup)
    var killVolume by volumeSlider(100f, KILLS).inside(killsGroup)
    var killPitch by pitchSlider(100f, KILLS).inside(killsGroup)
    val killPreview by previewButton(KILLS) { Cue.KILL }.inside(killsGroup)
    var climbingPitch by switch(name = "Raise pitch during streaks", def = false, description = "Each kill in a streak plays a little higher, up to half again as high.", category = SOUNDS, subcategory = KILLS).inside(killsGroup)
    var mobKills by switch(name = "Count mob kills", def = false, description = "Also plays when you kill a mob.", category = SOUNDS, subcategory = KILLS).inside(killsGroup)

    private val finalKillsGroup = accordion("finalKills", "Final kills", "Plays instead of the kill sound when chat says FINAL KILL, like in Bed Wars.", category = SOUNDS, subcategory = KILLS)
    var finalKillSound by switch(name = "Play on final kills", def = false, category = SOUNDS, subcategory = KILLS).inside(finalKillsGroup).primary()
    var finalKillChoice by soundChoice(SoundChoice.THUNDER, KILLS).inside(finalKillsGroup)
    var finalKillFile by soundFile(KILLS).inside(finalKillsGroup)
    var finalKillFolder by soundFolder(KILLS).inside(finalKillsGroup)
    var finalKillVolume by volumeSlider(60f, KILLS).inside(finalKillsGroup)
    var finalKillPitch by pitchSlider(100f, KILLS).inside(finalKillsGroup)
    val finalKillPreview by previewButton(KILLS) { Cue.FINAL_KILL }.inside(finalKillsGroup)

    private val multiKillsGroup = accordion("multiKills", "Multi kills", "Plays instead of the kill sound when you get another kill soon after the last one.", category = SOUNDS, subcategory = KILLS)
    var multiKillSound by switch(name = "Play on multi kills", def = false, category = SOUNDS, subcategory = KILLS).inside(multiKillsGroup).primary()
    var multiKillChoice by soundChoice(SoundChoice.TWINKLE, KILLS).inside(multiKillsGroup)
    var multiKillFile by soundFile(KILLS).inside(multiKillsGroup)
    var multiKillFolder by soundFolder(KILLS).inside(multiKillsGroup)
    var multiKillVolume by volumeSlider(100f, KILLS).inside(multiKillsGroup)
    var multiKillPitch by pitchSlider(100f, KILLS).inside(multiKillsGroup)
    val multiKillPreview by previewButton(KILLS) { Cue.MULTI_KILL }.inside(multiKillsGroup)
    var multiKillWindow by slider(name = "Time between kills", def = 5f, min = 2f, max = 15f, unit = "s", description = "How soon the next kill has to come to count as a multi kill.", category = SOUNDS, subcategory = KILLS).inside(multiKillsGroup)

    private val streaksGroup = accordion("streaks", "Kill streaks", "Plays every few kills you get without dying.", category = SOUNDS, subcategory = KILLS)
    var streakSound by switch(name = "Play on kill streaks", def = false, category = SOUNDS, subcategory = KILLS).inside(streaksGroup).primary()
    var streakChoice by soundChoice(SoundChoice.DRAGON, KILLS).inside(streaksGroup)
    var streakFile by soundFile(KILLS).inside(streaksGroup)
    var streakFolder by soundFolder(KILLS).inside(streaksGroup)
    var streakVolume by volumeSlider(50f, KILLS).inside(streaksGroup)
    var streakPitch by pitchSlider(100f, KILLS).inside(streaksGroup)
    val streakPreview by previewButton(KILLS) { Cue.STREAK }.inside(streaksGroup)
    var streakEvery by slider(name = "Every", def = 5f, min = 2f, max = 25f, unit = " kills", description = "How many kills in a row it takes, without dying in between.", category = SOUNDS, subcategory = KILLS).inside(streaksGroup)

    private val meleeGroup = accordion("melee", "Melee kills", "Kills where your last hit was with your hand or a weapon.", category = SOUNDS, subcategory = KILL_TYPES)
    var meleeSound by switch(name = "Use its own sound", def = false, category = SOUNDS, subcategory = KILL_TYPES).inside(meleeGroup).primary()
    var meleeChoice by soundChoice(SoundChoice.HURT, KILL_TYPES).inside(meleeGroup)
    var meleeFile by soundFile(KILL_TYPES).inside(meleeGroup)
    var meleeFolder by soundFolder(KILL_TYPES).inside(meleeGroup)
    var meleeVolume by volumeSlider(100f, KILL_TYPES).inside(meleeGroup)
    var meleePitch by pitchSlider(100f, KILL_TYPES).inside(meleeGroup)
    val meleePreview by previewButton(KILL_TYPES) { Cue.MELEE }.inside(meleeGroup)

    private val bowGroup = accordion("bow", "Bow kills", "Kills where your last hit was an arrow.", category = SOUNDS, subcategory = KILL_TYPES)
    var bowSound by switch(name = "Use its own sound", def = false, category = SOUNDS, subcategory = KILL_TYPES).inside(bowGroup).primary()
    var bowChoice by soundChoice(SoundChoice.DING, KILL_TYPES).inside(bowGroup)
    var bowFile by soundFile(KILL_TYPES).inside(bowGroup)
    var bowFolder by soundFolder(KILL_TYPES).inside(bowGroup)
    var bowVolume by volumeSlider(100f, KILL_TYPES).inside(bowGroup)
    var bowPitch by pitchSlider(100f, KILL_TYPES).inside(bowGroup)
    val bowPreview by previewButton(KILL_TYPES) { Cue.BOW }.inside(bowGroup)

    private val rodGroup = accordion("rod", "Fishing rod kills", "Kills where your last hit was your fishing rod's hook.", category = SOUNDS, subcategory = KILL_TYPES)
    var rodSound by switch(name = "Use its own sound", def = false, category = SOUNDS, subcategory = KILL_TYPES).inside(rodGroup).primary()
    var rodChoice by soundChoice(SoundChoice.HURT, KILL_TYPES).inside(rodGroup)
    var rodFile by soundFile(KILL_TYPES).inside(rodGroup)
    var rodFolder by soundFolder(KILL_TYPES).inside(rodGroup)
    var rodVolume by volumeSlider(100f, KILL_TYPES).inside(rodGroup)
    var rodPitch by pitchSlider(100f, KILL_TYPES).inside(rodGroup)
    val rodPreview by previewButton(KILL_TYPES) { Cue.ROD }.inside(rodGroup)

    private val throwableGroup = accordion("throwable", "Throwable kills", "Kills where your last hit was a snowball, egg, ender pearl, trident or other thrown item.", category = SOUNDS, subcategory = KILL_TYPES)
    var throwableSound by switch(name = "Use its own sound", def = false, category = SOUNDS, subcategory = KILL_TYPES).inside(throwableGroup).primary()
    var throwableChoice by soundChoice(SoundChoice.HURT, KILL_TYPES).inside(throwableGroup)
    var throwableFile by soundFile(KILL_TYPES).inside(throwableGroup)
    var throwableFolder by soundFolder(KILL_TYPES).inside(throwableGroup)
    var throwableVolume by volumeSlider(100f, KILL_TYPES).inside(throwableGroup)
    var throwablePitch by pitchSlider(100f, KILL_TYPES).inside(throwableGroup)
    val throwablePreview by previewButton(KILL_TYPES) { Cue.THROWABLE }.inside(throwableGroup)

    private val deathsGroup = accordion("deaths", "Deaths", "Plays when you die.", category = SOUNDS, subcategory = OTHER)
    var deathSound by switch(name = "Play on deaths", def = false, category = SOUNDS, subcategory = OTHER).inside(deathsGroup).primary()
    var deathChoice by soundChoice(SoundChoice.HURT, OTHER).inside(deathsGroup)
    var deathFile by soundFile(OTHER).inside(deathsGroup)
    var deathFolder by soundFolder(OTHER).inside(deathsGroup)
    var deathVolume by volumeSlider(100f, OTHER).inside(deathsGroup)
    var deathPitch by pitchSlider(100f, OTHER).inside(deathsGroup)
    val deathPreview by previewButton(OTHER) { Cue.DEATH }.inside(deathsGroup)

    private val winsGroup = accordion("wins", "Wins", "Plays when a game ends and you won.", category = SOUNDS, subcategory = OTHER)
    var winSound by switch(name = "Play on wins", def = true, category = SOUNDS, subcategory = OTHER).inside(winsGroup).primary()
    var winChoice by soundChoice(SoundChoice.LEVEL_UP, OTHER).inside(winsGroup)
    var winFile by soundFile(OTHER).inside(winsGroup)
    var winFolder by soundFolder(OTHER).inside(winsGroup)
    var winVolume by volumeSlider(100f, OTHER).inside(winsGroup)
    var winPitch by pitchSlider(100f, OTHER).inside(winsGroup)
    val winPreview by previewButton(OTHER) { Cue.WIN }.inside(winsGroup)

    var builtInMessages by switch(
        name = "Use built-in messages",
        def = true,
        description = "Reads kill, death and win messages from vanilla, Hypixel, Hoplite, MCC Island and other servers that word them the same way.",
        category = SERVERS,
        subcategory = BUILT_IN,
    )

    val messagesHelp by info(
        name = "Adding a server",
        description = "Type each message the way the server shows it. Put {killer} and {victim} where the names go, and * for any other text. " +
            "Leave a name out when the message means you, like \"You bonked {victim}\". Colors and capitals don't matter.",
        category = SERVERS,
        subcategory = CUSTOM,
    )
    var killMessages by textList(
        name = "Kill messages",
        description = "Example: {victim} was bonked by {killer}",
        placeholder = "{victim} was bonked by {killer}",
        placeholderKey = null,
        addText = "Add message",
        category = SERVERS,
        subcategory = CUSTOM,
    )
    var deathMessages by textList(
        name = "Death messages",
        description = "For deaths with no player to blame. Example: {victim} fell off the map",
        placeholder = "{victim} fell off the map",
        placeholderKey = null,
        addText = "Add message",
        category = SERVERS,
        subcategory = CUSTOM,
    )
    var winMessages by textList(
        name = "Win messages",
        description = "Put {winners} where the winning names go. Example: Winners: {winners}",
        placeholder = "Winners: {winners}",
        placeholderKey = null,
        addText = "Add message",
        category = SERVERS,
        subcategory = CUSTOM,
    )
    var winTitles by textList(
        name = "Win titles",
        description = "Big titles that mean you won. Any title containing one of these counts.",
        placeholder = "VICTORY",
        placeholderKey = null,
        addText = "Add title",
        category = SERVERS,
        subcategory = CUSTOM,
    )
    var deathTitles by textList(
        name = "Death titles",
        description = "Big titles that mean you died. Any title containing one of these counts.",
        placeholder = "YOU DIED",
        placeholderKey = null,
        addText = "Add title",
        category = SERVERS,
        subcategory = CUSTOM,
    )

    var testMessage by text(
        name = "Message",
        description = "Paste a line from chat to see what OofMod makes of it.",
        placeholder = "Bob was bonked by Steve. FINAL KILL!",
        placeholderKey = null,
        category = SERVERS,
        subcategory = TEST,
    )
    val testButton by button(name = "Check it", text = "Check", category = SERVERS, subcategory = TEST) { MessageTester.test(testMessage) }

    val openDiscord by button(
        name = "Discord",
        text = "Join",
        description = "Get help or suggest features.",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DesktopHelper.browse(URI("https://discord.gg/ubpYRpUknB")) }

    val reportBug by button(
        name = "Report a bug",
        text = "Open",
        description = "Open an issue on GitHub.",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DesktopHelper.browse(URI("https://github.com/Deftu/OofMod/issues")) }

    val copyDebugInfo by button(
        name = "Debug info",
        text = "Copy",
        description = "Copies your versions and mod list, so you can paste them into a bug report.",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DebugInfo.copy() }

    val openKofi by button(
        name = "Ko-fi",
        text = "Open",
        description = "Leave a tip if you enjoy the mod.",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DesktopHelper.browse(URI("https://go.deftu.dev/kofi")) }

    val moreMods by button(
        name = "More of my mods",
        text = "Open",
        description = "See my other mods on Modrinth.",
        category = SUPPORT,
        subcategory = SUPPORT,
    ) { DesktopHelper.browse(URI("https://go.deftu.dev/modrinth")) }

    @Volatile
    var detection = DetectionSettings(enabled = false, mobKills = false)
        private set

    init {
        addCallback(::enabled) {
            refreshDetection()
            if (!enabled) Cue.stopAll()
            false
        }
        addCallback(::mobKills) {
            refreshDetection()
            false
        }
        addCallback(::builtInMessages) {
            ServerMessages.reload()
            false
        }
        addCallback(::killMessages) {
            ServerMessages.reload()
            false
        }
        addCallback(::deathMessages) {
            ServerMessages.reload()
            false
        }
        addCallback(::winMessages) {
            ServerMessages.reload()
            false
        }
        addCallback(::winTitles) {
            ServerMessages.reload()
            false
        }
        addCallback(::deathTitles) {
            ServerMessages.reload()
            false
        }
        hideIf(::killFile) { killChoice != SoundChoice.FILE }
        hideIf(::killFolder) { killChoice != SoundChoice.FOLDER }
        addCallback(::killChoice) {
            refreshHidden()
            false
        }
        hideIf(::finalKillFile) { finalKillChoice != SoundChoice.FILE }
        hideIf(::finalKillFolder) { finalKillChoice != SoundChoice.FOLDER }
        addCallback(::finalKillChoice) {
            refreshHidden()
            false
        }
        hideIf(::multiKillFile) { multiKillChoice != SoundChoice.FILE }
        hideIf(::multiKillFolder) { multiKillChoice != SoundChoice.FOLDER }
        addCallback(::multiKillChoice) {
            refreshHidden()
            false
        }
        hideIf(::streakFile) { streakChoice != SoundChoice.FILE }
        hideIf(::streakFolder) { streakChoice != SoundChoice.FOLDER }
        addCallback(::streakChoice) {
            refreshHidden()
            false
        }
        hideIf(::meleeFile) { meleeChoice != SoundChoice.FILE }
        hideIf(::meleeFolder) { meleeChoice != SoundChoice.FOLDER }
        addCallback(::meleeChoice) {
            refreshHidden()
            false
        }
        hideIf(::bowFile) { bowChoice != SoundChoice.FILE }
        hideIf(::bowFolder) { bowChoice != SoundChoice.FOLDER }
        addCallback(::bowChoice) {
            refreshHidden()
            false
        }
        hideIf(::rodFile) { rodChoice != SoundChoice.FILE }
        hideIf(::rodFolder) { rodChoice != SoundChoice.FOLDER }
        addCallback(::rodChoice) {
            refreshHidden()
            false
        }
        hideIf(::throwableFile) { throwableChoice != SoundChoice.FILE }
        hideIf(::throwableFolder) { throwableChoice != SoundChoice.FOLDER }
        addCallback(::throwableChoice) {
            refreshHidden()
            false
        }
        hideIf(::deathFile) { deathChoice != SoundChoice.FILE }
        hideIf(::deathFolder) { deathChoice != SoundChoice.FOLDER }
        addCallback(::deathChoice) {
            refreshHidden()
            false
        }
        hideIf(::winFile) { winChoice != SoundChoice.FILE }
        hideIf(::winFolder) { winChoice != SoundChoice.FOLDER }
        addCallback(::winChoice) {
            refreshHidden()
            false
        }
    }

    fun isOn(cue: Cue): Boolean = when (cue) {
        Cue.KILL -> killSound
        Cue.FINAL_KILL -> finalKillSound
        Cue.MULTI_KILL -> multiKillSound
        Cue.STREAK -> streakSound
        Cue.MELEE -> meleeSound
        Cue.BOW -> bowSound
        Cue.ROD -> rodSound
        Cue.THROWABLE -> throwableSound
        Cue.DEATH -> deathSound
        Cue.WIN -> winSound
    }

    fun sound(cue: Cue): CueSound = when (cue) {
        Cue.KILL -> CueSound(killChoice, if (killChoice == SoundChoice.FOLDER) killFolder else killFile, killVolume / 100f, killPitch / 100f)
        Cue.FINAL_KILL -> CueSound(finalKillChoice, if (finalKillChoice == SoundChoice.FOLDER) finalKillFolder else finalKillFile, finalKillVolume / 100f, finalKillPitch / 100f)
        Cue.MULTI_KILL -> CueSound(multiKillChoice, if (multiKillChoice == SoundChoice.FOLDER) multiKillFolder else multiKillFile, multiKillVolume / 100f, multiKillPitch / 100f)
        Cue.STREAK -> CueSound(streakChoice, if (streakChoice == SoundChoice.FOLDER) streakFolder else streakFile, streakVolume / 100f, streakPitch / 100f)
        Cue.MELEE -> CueSound(meleeChoice, if (meleeChoice == SoundChoice.FOLDER) meleeFolder else meleeFile, meleeVolume / 100f, meleePitch / 100f)
        Cue.BOW -> CueSound(bowChoice, if (bowChoice == SoundChoice.FOLDER) bowFolder else bowFile, bowVolume / 100f, bowPitch / 100f)
        Cue.ROD -> CueSound(rodChoice, if (rodChoice == SoundChoice.FOLDER) rodFolder else rodFile, rodVolume / 100f, rodPitch / 100f)
        Cue.THROWABLE -> CueSound(throwableChoice, if (throwableChoice == SoundChoice.FOLDER) throwableFolder else throwableFile, throwableVolume / 100f, throwablePitch / 100f)
        Cue.DEATH -> CueSound(deathChoice, if (deathChoice == SoundChoice.FOLDER) deathFolder else deathFile, deathVolume / 100f, deathPitch / 100f)
        Cue.WIN -> CueSound(winChoice, if (winChoice == SoundChoice.FOLDER) winFolder else winFile, winVolume / 100f, winPitch / 100f)
    }

    fun refreshDetection() {
        detection = DetectionSettings(enabled, mobKills)
    }

    private fun refreshHidden() {
        tree?.map?.values?.forEach { refresh(it) }
    }

    private fun refresh(node: Any?) {
        when (node) {
            is Property<*> -> node.revaluateDisplay()
            is Tree -> node.map.values.forEach(::refresh)
        }
    }

    private fun soundChoice(def: SoundChoice, subcategory: String) = dropdown(
        name = "Sound",
        defaultOption = def,
        options = SoundChoice.entries.toTypedArray(),
        description = "One of Minecraft's sounds, a sound file of your own, or a random file from a folder.",
        category = SOUNDS,
        subcategory = subcategory,
        stringTransformer = SoundChoice::label,
    )

    private fun soundFile(subcategory: String) = file(
        name = "File",
        description = "An OGG, MP3, FLAC, WAV, AIFF or AU file.",
        types = AudioDecoder.SUPPORTED_EXTENSIONS,
        filterName = "Sound files",
        category = SOUNDS,
        subcategory = subcategory,
    )

    private fun soundFolder(subcategory: String) = file(
        name = "Folder",
        description = "Each time, one of the OGG, MP3, FLAC, WAV, AIFF or AU files in this folder plays at random.",
        directory = true,
        category = SOUNDS,
        subcategory = subcategory,
    )

    private fun volumeSlider(def: Float, subcategory: String) =
        slider(name = "Volume", def = def, min = 0f, max = 100f, unit = "%", category = SOUNDS, subcategory = subcategory)

    private fun pitchSlider(def: Float, subcategory: String) =
        slider(name = "Pitch", def = def, min = 50f, max = 200f, unit = "%", category = SOUNDS, subcategory = subcategory)

    private fun previewButton(subcategory: String, cue: () -> Cue) =
        button(name = "Preview", text = "Play", description = "Plays this sound, even while it's turned off.", category = SOUNDS, subcategory = subcategory) { cue().preview() }
}
