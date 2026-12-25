package dev.deftu.streamhider.redact

/**
 * One rule per line: `text`, `text => replacement`, `/regex/` or `/regex/ => replacement`.
 * A rule with no replacement uses the default one.
 */
object CustomRules {
    private const val ARROW = "=>"

    class Parsed(val literals: List<Literal>, val patterns: List<PatternRule>, val invalid: List<String>)

    data class Entry(val find: String, val replacement: String = "", val regex: Boolean = false) {
        val line: String
            get() {
                val target = if (regex) "/$find/" else find
                return if (replacement.isBlank()) target else "$target $ARROW $replacement"
            }

        val error: String? by lazy {
            if (!regex) null else runCatching { Regex(find) }.exceptionOrNull()?.let { it.message?.lineSequence()?.first() ?: "Invalid regex" }
        }
    }

    fun entries(source: String): List<Entry> = source.lines().mapNotNull { raw ->
        val line = raw.trim()
        val arrow = line.lastIndexOf(ARROW)
        val target = (if (arrow >= 0) line.substring(0, arrow) else line).trim()
        val replacement = if (arrow >= 0) line.substring(arrow + ARROW.length).trim() else ""
        when {
            target.isEmpty() -> null
            target.length > 2 && target.startsWith('/') && target.endsWith('/') -> Entry(target.substring(1, target.length - 1), replacement, regex = true)
            else -> Entry(target, replacement)
        }
    }

    /** Blank entries are dropped, so a half-filled row in the editor never becomes a rule. */
    fun encode(entries: List<Entry>): String = entries.filter { it.find.isNotBlank() }.joinToString("\n") { it.line }

    fun parse(source: String, defaultReplacement: String): Parsed {
        val literals = mutableListOf<Literal>()
        val patterns = mutableListOf<PatternRule>()
        val invalid = mutableListOf<String>()

        for (entry in entries(source)) {
            val replacement = entry.replacement.ifBlank { defaultReplacement }
            if (entry.regex) {
                val regex = runCatching { Regex(entry.find, RegexOption.IGNORE_CASE) }.getOrNull()
                if (regex == null) invalid.add(entry.line) else patterns.add(PatternRule(regex, replacement))
            } else {
                literals.add(Literal(entry.find, replacement))
            }
        }

        return Parsed(literals, patterns, invalid)
    }

    fun names(source: String): List<String> = source.split(',', '\n', ' ', '\t').map { it.trim() }.filter { it.isNotEmpty() }

    fun encodeNames(names: List<String>): String = names.joinToString("\n")
}
