package dev.deftu.oofmod

import dev.deftu.oofmod.config.OofModConfig
import dev.deftu.oofmod.detect.DeathDetector
import dev.deftu.oofmod.detect.KillDetector
import dev.deftu.oofmod.detect.ServerMessages
import dev.deftu.oofmod.detect.WinDetector
import dev.deftu.oofmod.platform.Platform
import net.fabricmc.api.ClientModInitializer
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.polyfrost.oneconfig.api.commands.v1.CommandManager
import org.polyfrost.oneconfig.api.event.v1.EventManager
import org.polyfrost.oneconfig.api.event.v1.events.ChatEvent
import org.polyfrost.oneconfig.api.event.v1.events.TickEvent
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.OneConfigUI
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigDestination
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigPages

object OofMod : ClientModInitializer {
    const val NAME = "OofMod"
    const val ID = "oofmod"
    const val ICON = "/assets/oofmod/oofmod.svg"

    @JvmField
    val LOGGER: Logger = LogManager.getLogger(NAME)

    override fun onInitializeClient() {
        OofModConfig.preload()
        OofModConfig.refreshDetection()
        ServerMessages.reload()
        EventManager.register(TickEvent.End::class.java) { _: TickEvent.End -> if (OofModConfig.detection.enabled) DeathDetector.onTick() }
        EventManager.register(ChatEvent.Receive::class.java) { event: ChatEvent.Receive -> onChat(event) }
        CommandManager.register(
            CommandManager.literal(ID).executes {
                openConfig()
                1
            }
        )
    }

    private fun onChat(event: ChatEvent.Receive) {
        if (!OofModConfig.detection.enabled) return
        val raw = event.fullyUnformattedMessage ?: return
        val ownName = Platform.ownName() ?: return
        val line = ServerMessages.clean(raw)
        // Winner lines use a colon, so they're read before player chat is ruled out.
        if (WinDetector.onChat(line, ownName) || ServerMessages.isPlayerChat(line)) return
        val parsed = ServerMessages.parse(line, ownName)
        if (parsed?.victim.equals(ownName, ignoreCase = true) || parsed == null && ServerMessages.isOwnDeath(line, ownName)) {
            DeathDetector.onDeath()
        } else {
            KillDetector.onChat(line, parsed, ownName)
        }
    }

    @OptIn(ExperimentalOneConfigUiApi::class)
    private fun openConfig() {
        OneConfigUI.open(OneConfigDestination.ModConfig(OneConfigPages.modConfig(OofModConfig.id)))
    }
}
