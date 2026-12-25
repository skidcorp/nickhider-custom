package dev.deftu.streamhider.redact

import java.util.UUID

enum class OwnName {
    REAL_NAME,
    CUSTOM,
    OFF,
}

enum class SkinMode {
    REAL,
    DEFAULT,
    OFF,
}

/** Equal settings always build equal rules, so rules are only rebuilt when this changes. */
data class HideSettings(
    val hiddenText: String = "[hidden]",
    val ownId: UUID? = null,
    val ownName: String? = null,
    val ownMode: OwnName = OwnName.REAL_NAME,
    val nicknames: List<String> = emptyList(),
    val customName: String = "You",
    val ownSkin: SkinMode = SkinMode.REAL,
    val alts: List<String> = emptyList(),
    val altName: String = "Alt",
    val hideOthers: Boolean = false,
    val otherPrefix: String = "Player",
    val others: Collection<String> = emptyList(),
    val hideOtherSkins: Boolean = false,
    val customRules: String = "",
)

object Rules {
    fun build(settings: HideSettings, pseudonyms: Pseudonyms): RuleSet {
        val custom = CustomRules.parse(settings.customRules, settings.hiddenText)
        return RuleSet(names(settings, pseudonyms), custom.literals.distinctBy { it.text.lowercase() }, custom.patterns)
    }

    /**
     * Your own, alt and prefix names can use & colour codes, like "&cYou".
     *
     * Replacement words are reserved, so a name that is itself a replacement (like a player
     * called "Player") is never hidden again after being swapped in.
     */
    private fun names(settings: HideSettings, pseudonyms: Pseudonyms): Map<String, String> {
        val names = LinkedHashMap<String, String>()
        val own = settings.ownName
        val customName = ColorCodes.translate(settings.customName)
        val altName = ColorCodes.translate(settings.altName)
        val otherPrefix = ColorCodes.translate(settings.otherPrefix)
        val reserved = buildSet {
            add(LegacyText.strip(customName).lowercase())
            add(LegacyText.strip(altName).lowercase())
            add(LegacyText.strip(otherPrefix).lowercase())
            if (settings.ownMode == OwnName.REAL_NAME && own != null) add(own.lowercase())
        }
        fun claim(name: String, replacement: String) {
            val key = name.lowercase()
            if (key.isNotEmpty() && key !in reserved) names.putIfAbsent(key, replacement)
        }

        // A coloured name may be your real one, so it has to be claimed even though it's reserved.
        fun claimOwn(name: String) {
            if (name.isNotEmpty() && LegacyText.SECTION in customName) names.putIfAbsent(name.lowercase(), customName) else claim(name, customName)
        }

        when (settings.ownMode) {
            OwnName.REAL_NAME -> if (own != null) settings.nicknames.forEach { claim(it, own) }
            OwnName.CUSTOM -> {
                own?.let(::claimOwn)
                settings.nicknames.forEach(::claimOwn)
            }
            OwnName.OFF -> Unit
        }
        settings.alts.forEachIndexed { index, alt -> claim(alt, if (index == 0) altName else "$altName ${index + 1}") }
        if (settings.hideOthers) {
            for (other in settings.others) {
                if (own != null && other.equals(own, ignoreCase = true)) continue
                if (settings.nicknames.any { it.equals(other, ignoreCase = true) }) continue
                claim(other, pseudonyms.of(other, otherPrefix))
            }
        }
        return names
    }
}
