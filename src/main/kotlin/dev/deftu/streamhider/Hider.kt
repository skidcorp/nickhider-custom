package dev.deftu.streamhider

import dev.deftu.streamhider.redact.HideSettings
import dev.deftu.streamhider.redact.LegacyText
import dev.deftu.streamhider.redact.Rewriter
import dev.deftu.streamhider.redact.Rewritten
import dev.deftu.streamhider.redact.RuleSet
import dev.deftu.streamhider.redact.SkinMode
import dev.deftu.streamhider.redact.TextCache
import java.util.UUID

object Hider {
    private val NO_MATCH = Any()

    private class State(val active: Boolean, val settings: HideSettings, val rules: RuleSet, val revision: Int) {
        val textActive = active && !rules.isEmpty
        val ownNames: Array<String> = (settings.nicknames + listOfNotNull(settings.ownName)).toTypedArray()
        val plain = TextCache<Any>()
        val legacy = TextCache<Any>()

        fun isOwn(id: UUID?, name: String?): Boolean {
            if (id != null && id == settings.ownId) return true
            return name != null && ownNames.any { it.equals(name, ignoreCase = true) }
        }
    }

    // Swapped whole, so a frame never mixes old and new rules, and the caches go with the rules
    // they were filled under.
    @Volatile
    private var state = State(false, HideSettings(), RuleSet(), 0)

    @JvmStatic
    val active: Boolean
        get() = state.active

    @JvmStatic
    val textActive: Boolean
        get() = state.textActive

    val revision: Int
        get() = state.revision

    fun update(active: Boolean, settings: HideSettings, rules: RuleSet) {
        state = State(active, settings, rules, state.revision + 1)
    }

    /**
     * Some nick systems give your nickname its own UUID, so a player counts as you when either
     * the UUID matches your account or the name is your username or one of your nicknames.
     */
    @JvmStatic
    fun skinFor(id: UUID?, name: String?): SkinMode {
        val state = state
        return when {
            !state.active -> SkinMode.OFF
            state.isOwn(id, name) -> state.settings.ownSkin
            state.settings.hideOtherSkins -> SkinMode.DEFAULT
            else -> SkinMode.OFF
        }
    }

    @JvmStatic
    fun string(text: String?): String? {
        if (text.isNullOrEmpty()) return text
        return rewriteLegacy(text)?.text ?: text
    }

    /** For text drawn by something other than Minecraft's font, which would show the codes as letters. */
    @JvmStatic
    fun uncolored(text: String?): String? {
        if (text.isNullOrEmpty()) return text
        return rewriteLegacy(text)?.let { LegacyText.strip(it.text) } ?: text
    }

    fun rewrite(text: CharSequence): Rewritten? {
        val state = state
        if (!state.textActive || text.isEmpty()) return null
        return cached(state.plain, text) { plain ->
            val found = state.rules.find(plain)
            if (found.isEmpty()) null else Rewriter.rewrite(plain, null, found)
        }
    }

    fun rewriteLegacy(text: CharSequence): Rewritten? {
        val state = state
        if (!state.textActive || text.isEmpty()) return null
        return cached(state.legacy, text) { raw -> LegacyText.rewrite(raw, state.rules) }
    }

    private inline fun cached(cache: TextCache<Any>, text: CharSequence, compute: (String) -> Rewritten?): Rewritten? {
        val hit = cache.get(text)
        if (hit != null) return hit as? Rewritten
        val key = text.toString()
        val result = compute(key)
        cache.put(key, result ?: NO_MATCH)
        return result
    }
}
