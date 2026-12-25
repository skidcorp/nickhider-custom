package dev.deftu.streamhider.game

import java.lang.reflect.Method

/**
 * Polydium caches prepared text and text widths by the raw text, which doesn't change when the
 * hiding rules do, so its caches are cleared whenever they change.
 */
object TextCaches {
    private val polydiumBump: Method? = try {
        Class.forName("org.polyfrost.polydium.client.perf.FontGeneration").getMethod("bump")
    } catch (_: ReflectiveOperationException) {
        null
    }

    fun invalidate() {
        polydiumBump?.invoke(null)
    }
}
