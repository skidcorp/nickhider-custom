package dev.deftu.streamhider

import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

object Background {
    private val executor = Executors.newSingleThreadScheduledExecutor { runnable ->
        Thread(runnable, "StreamHider background").apply { isDaemon = true; priority = Thread.MIN_PRIORITY }
    }

    // A task that throws would otherwise be cancelled for good by the executor.
    fun every(seconds: Long, initialDelay: Long = 0, task: () -> Unit) {
        executor.scheduleWithFixedDelay({
            runCatching(task).onFailure { StreamHider.LOGGER.warn("A background task failed", it) }
        }, initialDelay, seconds, TimeUnit.SECONDS)
    }
}
