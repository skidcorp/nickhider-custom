package dev.deftu.streamhider

import dev.deftu.streamhider.config.StreamHiderConfig
import dev.deftu.streamhider.config.StreamHiderConfig.Activation
import dev.deftu.streamhider.game.GameState
import dev.deftu.streamhider.game.TextCaches
import dev.deftu.streamhider.redact.ColorCodes
import dev.deftu.streamhider.redact.CustomRules
import dev.deftu.streamhider.redact.HideSettings
import dev.deftu.streamhider.redact.Nicknames
import dev.deftu.streamhider.redact.Pseudonyms
import dev.deftu.streamhider.redact.Rules
import dev.deftu.streamhider.stream.StreamDetector
import net.fabricmc.api.ClientModInitializer
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.polyfrost.oneconfig.api.commands.v1.CommandManager
import org.polyfrost.oneconfig.api.event.v1.EventManager
import org.polyfrost.oneconfig.api.event.v1.events.ChatEvent
import org.polyfrost.oneconfig.api.event.v1.events.TickEvent
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.OneConfigUI
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigDestination
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigPages

object StreamHider : ClientModInitializer {
    const val NAME = "Stream Hider"
    const val ID = "streamhider"
    const val ICON = "/assets/streamhider/streamhider.svg"

    private const val REFRESH_TICKS = 10

    @JvmField
    val LOGGER: Logger = LogManager.getLogger(NAME)

    private val pseudonyms = Pseudonyms()
    private var ticks = 0

    private var lastSettings: HideSettings? = null
    private var wasActive = false

    override fun onInitializeClient() {
        StreamHiderConfig.preload()
        StreamDetector.start { StreamHiderConfig.enabled && StreamHiderConfig.activation == Activation.WHILE_STREAMING }
        EventManager.register(TickEvent.End::class.java) { _: TickEvent.End -> onTick() }
        EventManager.register(ChatEvent.Receive::class.java) { event: ChatEvent.Receive -> onChat(event) }
        registerCommands()
    }

    fun toggle() {
        StreamHiderConfig.enabled = !StreamHiderConfig.enabled
        StreamHiderConfig.save()
        refresh()
        if (StreamHiderConfig.notifyToggles) {
            if (Hider.active) {
                Notifications.success(NAME, "Hiding is on.")
            } else if (StreamHiderConfig.enabled) {
                Notifications.info(NAME, "Hiding is on, and starts once your streaming app opens.")
            } else {
                Notifications.info(NAME, "Hiding is off.")
            }
        }
    }

    private fun onTick() {
        if (++ticks % REFRESH_TICKS == 0) refresh()
    }

    private fun isActive(): Boolean = StreamHiderConfig.enabled && when (StreamHiderConfig.activation) {
        Activation.ALWAYS -> true
        Activation.WHILE_STREAMING -> StreamDetector.running
    }

    private fun refresh() {
        val active = isActive()
        val settings = readSettings()
        if (active == Hider.active && settings == lastSettings) return
        if (settings.customRules != lastSettings?.customRules) {
            CustomRules.entries(settings.customRules).mapNotNull { it.error?.let { _ -> it.line } }.forEach {
                LOGGER.warn("Skipping custom rule with a broken regex: {}", it)
            }
        }
        lastSettings = settings

        Hider.update(active, settings, Rules.build(settings, pseudonyms))
        TextCaches.invalidate()
        if (active != wasActive) {
            wasActive = active
            GameState.rewrapChat()
        }
    }

    private fun readSettings(): HideSettings {
        val config = StreamHiderConfig
        return HideSettings(
            hiddenText = config.hiddenText.ifBlank { "[hidden]" },
            ownId = GameState.ownId(),
            ownName = GameState.ownName(),
            ownMode = config.nameMode,
            nicknames = CustomRules.names(config.nicknames),
            customName = config.customName.let { name -> if (ColorCodes.isBlank(name)) "You" else ColorCodes.take(name, StreamHiderConfig.MAX_NAME_LENGTH) },
            ownSkin = config.ownSkin,
            alts = CustomRules.names(config.alts),
            altName = config.altName.let { name -> if (ColorCodes.isBlank(name)) "Alt" else name },
            hideOthers = config.hideOthers,
            otherPrefix = config.otherPrefix.let { name -> if (ColorCodes.isBlank(name)) "Player" else name },
            others = if (config.hideOthers) GameState.onlinePlayers() else emptyList(),
            hideOtherSkins = config.hideOtherSkins,
            customRules = config.customRules,
        )
    }

    private fun onChat(event: ChatEvent.Receive) {
        val plain = event.fullyUnformattedMessage ?: return
        if (StreamHiderConfig.detectNicknames) {
            Nicknames.detect(plain)?.let { nickname ->
                Nicknames.add(StreamHiderConfig.nicknames, nickname)?.let {
                    StreamHiderConfig.nicknames = it
                    StreamHiderConfig.save()
                    refresh()
                }
            }
        }
    }

    @OptIn(ExperimentalOneConfigUiApi::class)
    private fun registerCommands() {
        CommandManager.register(
            CommandManager.literal(ID)
                .executes {
                    OneConfigUI.open(OneConfigDestination.ModConfig(OneConfigPages.modConfig(StreamHiderConfig.id)))
                    1
                }
                .then(
                    CommandManager.literal("toggle").executes {
                        toggle()
                        1
                    }
                )
        )
    }
}
