package dev.deftu.streamhider.redact

object LegacyText {
    const val SECTION = '§'

    fun hiddenMask(text: String): BooleanArray? {
        if (text.indexOf(SECTION) < 0) return null
        val hidden = BooleanArray(text.length)
        var index = 0
        while (index < text.length) {
            if (text[index] == SECTION && index + 1 < text.length) {
                hidden[index] = true
                hidden[index + 1] = true
                index += 2
            } else {
                index++
            }
        }
        return hidden
    }

    fun visible(text: String, hidden: BooleanArray?): String {
        if (hidden == null) return text
        val out = StringBuilder(text.length)
        for (index in text.indices) if (!hidden[index]) out.append(text[index])
        return out.toString()
    }

    fun strip(text: String): String = visible(text, hiddenMask(text))

    fun rewrite(text: String, rules: RuleSet): Rewritten? {
        val hidden = hiddenMask(text)
        val found = rules.find(visible(text, hidden))
        val redactions = if (hidden == null) found else found.filterNot { isApplied(text, hidden, it) }
        return if (redactions.isEmpty()) null else Rewriter.rewrite(text, hidden, redactions)
    }

    /**
     * Text can pass through here twice, once for the whole draw and once per layer. A name that
     * already has its colour is left alone, or the codes would pile up.
     */
    private fun isApplied(text: String, hidden: BooleanArray, redaction: Redaction): Boolean {
        val replacement = redaction.replacement
        if (SECTION !in replacement) return false
        var visible = 0
        var index = 0
        while (index < text.length && (hidden[index] || visible < redaction.start)) {
            if (!hidden[index]) visible++
            index++
        }
        var codes = 0
        while (codes + 1 < replacement.length && replacement[codes] == SECTION) codes += 2
        return index >= codes && text.startsWith(replacement + SECTION + 'r', index - codes)
    }

    fun redact(text: String, rules: RuleSet): String = rewrite(text, rules)?.text ?: text
}
