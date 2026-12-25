package dev.deftu.streamhider.stream

import dev.deftu.streamhider.Background

object StreamDetector {
    private val knownApps = setOf(
        "obs", "obs64", "obs32", "obs-studio",
        "streamlabs obs", "streamlabs desktop", "slobs",
        "xsplit.core", "xsplit broadcaster",
        "twitch studio",
        "prismlivestudio",
        "meld studio",
    )

    @Volatile
    var running: Boolean = false
        private set

    private var started = false

    fun isStreamingApp(command: String): Boolean {
        val file = command.replace('\\', '/').substringAfterLast('/').lowercase()
        val name = file.removeSuffix(".exe").removeSuffix(".app")
        return name in knownApps
    }

    /**
     * Listing every process is slow on Windows, so nothing is scanned unless [needed] says the
     * result is used.
     */
    @Synchronized
    fun start(needed: () -> Boolean) {
        if (started) return
        started = true
        Background.every(5) { running = needed() && scan() }
    }

    private fun scan(): Boolean =
        ProcessHandle.allProcesses().anyMatch { handle -> handle.info().command().map(::isStreamingApp).orElse(false) }
}
