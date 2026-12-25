package dev.deftu.streamhider.redact

/** Minecraft's formatting codes, written with & because the § sign can't be typed in most text boxes. */
object ColorCodes {
    private const val MARKER = '&'
    private const val CODES = "0123456789abcdefklmnorABCDEFKLMNOR"

    /** An & with no valid code after it stays as it is. */
    fun translate(text: String): String {
        if (MARKER !in text) return text
        val out = StringBuilder(text)
        for (index in 0 until text.length - 1) {
            if (text[index] == MARKER && text[index + 1] in CODES) out[index] = LegacyText.SECTION
        }
        return out.toString()
    }

    /** Cuts [text] after [length] visible characters, so codes never use up room in a name. */
    fun take(text: String, length: Int): String {
        var visible = 0
        var index = 0
        while (index < text.length) {
            if (text[index] == MARKER && index + 1 < text.length && text[index + 1] in CODES) {
                index += 2
                continue
            }
            if (visible == length) return text.substring(0, index)
            visible++
            index++
        }
        return text
    }

    fun isBlank(text: String): Boolean = LegacyText.strip(translate(text)).isBlank()

    /** The formatting in effect once [code] follows [active]: colours and resets clear styles, styles add up. */
    fun apply(active: String, code: Char): String = when (code.lowercaseChar()) {
        in '0'..'9', in 'a'..'f' -> "${LegacyText.SECTION}$code"
        in 'k'..'o' -> "$active${LegacyText.SECTION}$code"
        'r' -> ""
        else -> active
    }
}
