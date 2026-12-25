package dev.deftu.streamhider.config

import dev.deftu.streamhider.StreamHider
import dev.deftu.streamhider.config.editor.NameListEditor
import dev.deftu.streamhider.config.editor.RuleListEditor
import dev.deftu.streamhider.redact.OwnName
import dev.deftu.streamhider.redact.SkinMode
import org.polyfrost.oneconfig.api.config.v1.KtConfig
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Visualizer
import org.polyfrost.oneconfig.api.platform.v1.DesktopHelper
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper
import java.net.URI
import org.polyfrost.oneconfig.internal.legacy.InputConstants

object StreamHiderConfig : KtConfig("streamhider.json", StreamHider.NAME, Category.QOL, StreamHider.ICON) {
    private const val GENERAL = "General"
    private const val NAMES = "Names"
    private const val CUSTOM = "Custom"
    private const val SUPPORT = "Support"

    // Matches Minecraft's username limit, so the swapped name takes about as much room as a real one.
    const val MAX_NAME_LENGTH = 16

    // Codes like &c don't count towards the limit.
    private const val CODE = "&[0-9A-FK-ORa-fk-or]"
    const val NAME_REGEX = "(?:(?:$CODE)*+.){1,$MAX_NAME_LENGTH}(?:$CODE)*"

    var enabled by masterToggle()

    var activation by dropdown(
        name = "Hide",
        defaultOption = Activation.ALWAYS,
        options = Activation.entries.toTypedArray(),
        description = "Hide all the time, or only while OBS, Streamlabs, XSplit, Twitch Studio, PRISM or Meld is open.",
        category = GENERAL,
        subcategory = GENERAL,
        stringTransformer = Activation::label,
    )

    var toggleKey by keybind(
        name = "Toggle key",
        def = KeybindHelper.builder().key(InputConstants.KEY_F10).action { pressed: Boolean ->
            if (pressed) StreamHider.toggle()
            true
        }.build(),
        description = "Turns hiding on or off straight away.",
        category = GENERAL,
        subcategory = GENERAL,
    )

    var notifyToggles by switch(
        name = "Toggle notifications",
        def = true,
        description = "Shows a notification when hiding turns on or off.",
        category = GENERAL,
        subcategory = GENERAL,
    )

    var hiddenText by text(
        name = "Hidden text",
        def = "[hidden]",
        description = "What your custom words are replaced with.",
        category = GENERAL,
        subcategory = GENERAL,
    )

    var nameMode by dropdown(
        name = "Your name",
        defaultOption = OwnName.REAL_NAME,
        options = OwnName.entries.toTypedArray(),
        description = "Swaps your server nickname, like one from /nick on Hypixel, back to your real username so viewers can't find you by it. Pick a custom name to hide both.",
        category = NAMES,
        subcategory = "You",
        stringTransformer = ::nameModeLabel,
    )
    var customName by text(name = "Custom name", def = "You", description = "Shown instead of your username and your nicknames. Up to 16 characters. Colour it with Minecraft codes, like &cRed, &b&lBold aqua or &6Two&eTone.", category = NAMES, subcategory = "You", regex = NAME_REGEX)
    var nicknames by Provider(
        "",
        "Your nicknames",
        "Nicknames you use on servers. New ones are added for you when a server says you're nicked.",
        NAMES,
        "You",
        String::class.java,
        Visualizer { prop -> NameListEditor(prop, "Add a nickname", "No nicknames yet.") },
    ).fullWidth()
    var detectNicknames by switch(name = "Add nicknames from chat", def = true, description = "Adds a nickname to your list when a server says \"You are now nicked as\" or \"Your nickname is now\".", category = NAMES, subcategory = "You")
    var ownSkin by dropdown(
        name = "Your skin",
        defaultOption = SkinMode.REAL,
        options = SkinMode.entries.toTypedArray(),
        description = "Puts your own skin back on while you're nicked, so you don't wear the one the server picked. If you show a custom name, pick a default skin too, or viewers can still recognise you.",
        category = NAMES,
        subcategory = "You",
        stringTransformer = ::skinModeLabel,
    )

    var alts by Provider(
        "",
        "Other accounts",
        "Usernames of your other accounts. They're hidden even when other players aren't.",
        NAMES,
        "Other accounts",
        String::class.java,
        Visualizer { prop -> NameListEditor(prop, "Add a username", "No other accounts yet.") },
    ).fullWidth()
    var altName by text(name = "Shown as", def = "Alt", description = "The name your other accounts get. A second one becomes Alt 2, and so on. & colour codes work here too.", category = NAMES, subcategory = "Other accounts")

    var hideOthers by switch(name = "Hide other players' names", def = false, description = "Gives everyone else a numbered name that stays the same until you close the game.", category = NAMES, subcategory = "Other players")
    var otherPrefix by text(name = "Name prefix", def = "Player", description = "Other players show up as this followed by a number. & colour codes work here too.", category = NAMES, subcategory = "Other players")
    var hideOtherSkins by switch(name = "Hide other players' skins", def = false, description = "Shows default skins and no capes on everyone else.", category = NAMES, subcategory = "Other players")

    var customRules by Provider(
        "",
        "Words to hide",
        "Anything else you want hidden, like your real name or socials. Turn on Regex for patterns, like phone numbers. Your rules are only saved on this computer.",
        CUSTOM,
        CUSTOM,
        String::class.java,
        Visualizer { prop -> RuleListEditor(prop) },
    ).fullWidth()

    val copyDebugInfo by button(
        name = "Debug info",
        text = "Copy",
        description = "Copies your versions and mod list, for troubleshooting.",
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

    init {
        hideIf(::customName) { nameMode != OwnName.CUSTOM }
        hideIf(::otherPrefix) { !hideOthers }
        addCallback(::nameMode) {
            refreshHidden()
            false
        }
        addCallback(::hideOthers) {
            refreshHidden()
            false
        }
    }

    private fun refreshHidden() {
        tree?.map?.values?.forEach { (it as? Property<*>)?.revaluateDisplay() }
    }

    private fun nameModeLabel(mode: OwnName): String = when (mode) {
        OwnName.REAL_NAME -> "Show your real name"
        OwnName.CUSTOM -> "Show a custom name"
        OwnName.OFF -> "Don't change it"
    }

    private fun skinModeLabel(mode: SkinMode): String = when (mode) {
        SkinMode.REAL -> "Show your real skin"
        SkinMode.DEFAULT -> "Show a default skin"
        SkinMode.OFF -> "Don't change it"
    }

    enum class Activation(val label: String) {
        ALWAYS("Always"),
        WHILE_STREAMING("While streaming"),
    }
}
