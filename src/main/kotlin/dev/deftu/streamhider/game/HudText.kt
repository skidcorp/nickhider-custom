@file:OptIn(ExperimentalOneConfigUiApi::class)

package dev.deftu.streamhider.game

import dev.deftu.streamhider.Hider
import dev.deftu.streamhider.redact.LegacyText
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.hud.v1.TextRun
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi

object HudText {
    private const val CELL_GAP = ' '
    private const val GAP = -1
    private const val OPAQUE = 0xFF shl 24

    private val COLORS = intArrayOf(
        0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
        0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF,
    )

    @JvmStatic
    fun lines(source: Function0<List<List<TextRun>>>?): Function0<List<List<TextRun>>>? =
        source?.let { Cached(it) { lines -> lines.map { line -> redactCells(listOf(line)).first() } } }

    @JvmStatic
    fun cells(source: Function0<List<List<List<TextRun>>>>?): Function0<List<List<List<TextRun>>>>? =
        source?.let { Cached(it) { lines -> lines.map(::redactCells) } }

    /**
     * Cells of one line are joined with a space before matching, so a phrase split over
     * several cells is still found. Replacement text goes in the cell where the match starts.
     */
    fun redactCells(cells: List<List<TextRun>>): List<List<TextRun>> {
        val length = cells.sumOf { cell -> cell.sumOf { it.text.length } } + maxOf(cells.size - 1, 0)
        val plain = StringBuilder(length)
        val origins = IntArray(length)
        cells.forEachIndexed { cellIndex, cell ->
            if (cellIndex > 0) {
                origins[plain.length] = GAP
                plain.append(CELL_GAP)
            }
            cell.forEachIndexed { runIndex, run ->
                for (char in run.text) {
                    origins[plain.length] = (cellIndex shl 16) or runIndex
                    plain.append(char)
                }
            }
        }

        val rewritten = Hider.rewrite(plain) ?: return cells
        val output = rewritten.text
        val result = List(cells.size) { ArrayList<TextRun>() }
        var start = 0
        while (start < output.length) {
            val origin = origins[rewritten.sources[start]]
            var end = start + 1
            while (end < output.length && origins[rewritten.sources[end]] == origin) end++
            if (origin != GAP) {
                val cell = origin ushr 16
                appendColored(output.substring(start, end), cells[cell][origin and 0xFFFF], result[cell])
            }
            start = end
        }
        return result
    }

    /** Runs keep their colour in a field and draw § codes as letters, so coloured names become runs of their own. */
    private fun appendColored(text: String, base: TextRun, into: MutableList<TextRun>) {
        var style = base
        var start = 0
        var index = 0
        while (index < text.length) {
            if (text[index] != LegacyText.SECTION || index + 1 == text.length) {
                index++
                continue
            }
            if (index > start) into.add(style.copy(text = text.substring(start, index)))
            style = styled(style, base, text[index + 1].lowercaseChar())
            index += 2
            start = index
        }
        if (start < text.length) into.add(style.copy(text = text.substring(start)))
    }

    private fun styled(style: TextRun, base: TextRun, code: Char): TextRun = when (code) {
        'l' -> style.copy(bold = true)
        'o' -> style.copy(italic = true)
        'n' -> style.copy(underline = true)
        'r' -> base
        else -> {
            val color = COLORS.getOrNull(Character.digit(code, 16))
            if (color == null) style else TextRun(style.text, PolyColor(OPAQUE or color))
        }
    }

    /** HUDs call their provider every frame, but usually hand back the same list until it changes. */
    private class Cached<T : Any>(private val source: () -> T, private val redact: (T) -> T) : () -> T {
        private var lastInput: T? = null
        private var lastRevision = -1
        private var lastOutput: T? = null

        override fun invoke(): T {
            val input = source()
            if (!Hider.textActive) return input
            val revision = Hider.revision
            if (input === lastInput && revision == lastRevision) return lastOutput ?: input
            val output = redact(input)
            lastInput = input
            lastRevision = revision
            lastOutput = output
            return output
        }
    }
}
