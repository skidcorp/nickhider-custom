package dev.deftu.streamhider.redact

class Redaction(val start: Int, val end: Int, val replacement: String)

/**
 * [sources] holds, for each output char, the index of the input char whose style it should take.
 */
class Rewritten(val text: String, val sources: IntArray)

object Rewriter {
    private const val RESET = "${LegacyText.SECTION}r"

    /**
     * Redaction ranges count visible chars only. Hidden chars (formatting codes) inside a redacted
     * range are kept and written straight after the replacement, so later text keeps its style.
     * A replacement with its own formatting codes is followed by a reset and the codes that were
     * in effect before it, so its colour never spreads to the text around it.
     */
    fun rewrite(text: String, hidden: BooleanArray?, redactions: List<Redaction>): Rewritten {
        val out = Output(text.length + 16)
        var visible = 0
        var next = 0
        var index = 0
        var active = ""
        while (index < text.length) {
            if (hidden != null && hidden[index]) {
                // Hidden chars always come in pairs: the section sign, then its code.
                active = ColorCodes.apply(active, text[index + 1])
                out.emit(text[index], index)
                out.emit(text[index + 1], index + 1)
                index += 2
                continue
            }

            val redaction = if (next < redactions.size) redactions[next] else null
            if (redaction == null || visible != redaction.start) {
                out.emit(text[index], index)
                visible++
                index++
                continue
            }

            val replacement = redaction.replacement
            val rangeStart = index
            for (char in replacement) out.emit(char, index)
            if (LegacyText.SECTION in replacement) {
                for (char in RESET + active) out.emit(char, index)
            }
            while (index < text.length && visible < redaction.end) {
                if (hidden == null || !hidden[index]) visible++
                index++
            }
            if (hidden != null) {
                for (kept in rangeStart until index) {
                    if (!hidden[kept]) continue
                    out.emit(text[kept], kept)
                    if (text[kept] != LegacyText.SECTION) active = ColorCodes.apply(active, text[kept])
                }
            }
            next++
        }
        return out.finish()
    }

    private class Output(capacity: Int) {
        private val text = StringBuilder(capacity)
        private var sources = IntArray(capacity)
        private var size = 0

        fun emit(char: Char, source: Int) {
            if (size == sources.size) sources = sources.copyOf(size * 2)
            text.append(char)
            sources[size++] = source
        }

        fun finish(): Rewritten = Rewritten(text.toString(), sources.copyOf(size))
    }
}
