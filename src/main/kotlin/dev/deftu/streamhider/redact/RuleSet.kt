package dev.deftu.streamhider.redact

class Literal(val text: String, val replacement: String)

/**
 * Hides the whole match, or only the named group `h` when the pattern has one.
 */
class PatternRule(val regex: Regex, val replacement: String) {
    private val hidesGroup = "(?<h>" in regex.pattern

    fun collect(text: String, into: MutableList<Redaction>) {
        val matcher = regex.toPattern().matcher(text)
        while (matcher.find()) {
            val start = if (hidesGroup) matcher.start("h") else matcher.start()
            val end = if (hidesGroup) matcher.end("h") else matcher.end()
            if (start in 0 until end) into.add(Redaction(start, end, replacement))
        }
    }
}

class RuleSet(
    names: Map<String, String> = emptyMap(),
    literals: List<Literal> = emptyList(),
    val patterns: List<PatternRule> = emptyList(),
) {
    private val names = NameTable(names)
    private val literals: List<Literal> = literals.filter { it.text.isNotEmpty() }

    val isEmpty: Boolean = this.names.isEmpty && this.literals.isEmpty() && patterns.isEmpty()

    fun find(text: String): List<Redaction> {
        if (isEmpty || text.isEmpty()) return emptyList()
        val found = ArrayList<Redaction>(0)
        if (!names.isEmpty) collectNames(text, found)
        for (literal in literals) collectLiteral(text, literal, found)
        for (pattern in patterns) pattern.collect(text, found)
        return resolve(found)
    }

    private fun collectNames(text: String, into: MutableList<Redaction>) {
        var index = 0
        while (index < text.length) {
            if (!isNameChar(text[index])) {
                index++
                continue
            }
            val start = index
            while (index < text.length && isNameChar(text[index])) index++
            names.get(text, start, index)?.let { into.add(Redaction(start, index, it)) }
        }
    }

    private fun collectLiteral(text: String, literal: Literal, into: MutableList<Redaction>) {
        var from = 0
        while (true) {
            val at = text.indexOf(literal.text, from, ignoreCase = true)
            if (at < 0) return
            into.add(Redaction(at, at + literal.text.length, literal.replacement))
            from = at + literal.text.length
        }
    }

    /** Overlapping matches keep the one that starts first, then the longest. */
    private fun resolve(found: MutableList<Redaction>): List<Redaction> {
        if (found.size <= 1) return found
        found.sortWith(ORDER)
        val kept = ArrayList<Redaction>(found.size)
        var end = -1
        for (redaction in found) {
            if (redaction.start >= end) {
                kept.add(redaction)
                end = redaction.end
            }
        }
        return kept
    }

    companion object {
        private val ORDER = compareBy<Redaction> { it.start }.thenByDescending { it.end }

        fun isNameChar(char: Char): Boolean = char in 'a'..'z' || char in 'A'..'Z' || char in '0'..'9' || char == '_'
    }
}

private class NameTable(names: Map<String, String>) {
    private val mask = (Integer.highestOneBit(maxOf(names.size * 2, 2) - 1) shl 1) - 1
    private val keys = arrayOfNulls<String>(mask + 1)
    private val values = arrayOfNulls<String>(mask + 1)
    private val shortest = names.keys.minOfOrNull { it.length } ?: 0
    private val longest = names.keys.maxOfOrNull { it.length } ?: 0

    val isEmpty: Boolean = names.isEmpty()

    init {
        for ((name, replacement) in names) {
            val key = name.lowercase()
            val slot = slotFor(key)
            keys[slot] = key
            values[slot] = replacement
        }
    }

    private fun slotFor(key: String): Int {
        var slot = hash(key, 0, key.length) and mask
        while (keys[slot] != null && keys[slot] != key) slot = (slot + 1) and mask
        return slot
    }

    fun get(text: String, start: Int, end: Int): String? {
        val length = end - start
        if (length < shortest || length > longest) return null
        var slot = hash(text, start, end) and mask
        while (true) {
            val key = keys[slot] ?: return null
            if (key.length == length && key.regionMatches(0, text, start, length, ignoreCase = true)) return values[slot]
            slot = (slot + 1) and mask
        }
    }

    /** Hashes on ASCII lowercase, which is all [RuleSet.isNameChar] lets through. */
    private fun hash(text: String, start: Int, end: Int): Int {
        var hash = 0
        for (index in start until end) {
            val char = text[index]
            hash = 31 * hash + (if (char in 'A'..'Z') char + 32 else char).code
        }
        return hash xor (hash ushr 16)
    }
}
