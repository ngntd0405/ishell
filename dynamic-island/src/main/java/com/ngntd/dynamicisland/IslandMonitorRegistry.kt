package com.ngntd.dynamicisland

internal class IslandMonitorRegistry(
    private val logger: IslandMonitorLogger
) {
    private val entries = mutableListOf<Entry>()
    private var started = false

    fun <T : IslandMonitor> register(name: String, monitor: T, enabled: Boolean = true): T {
        require(entries.none { it.name == name }) { "Monitor already registered: $name" }
        entries += Entry(name, monitor, enabled = enabled)
        return monitor
    }

    fun startAll() {
        started = true
        entries.filter { it.enabled }.forEach(::startEntry)
    }

    fun setEnabled(name: String, enabled: Boolean) {
        val entry = entries.firstOrNull { it.name == name } ?: return
        if (entry.enabled == enabled) return
        entry.enabled = enabled
        if (!started) return

        if (enabled) startEntry(entry) else stopEntry(entry)
    }

    fun stopAll() {
        entries.asReversed().filter { it.isStarted }.forEach(::stopEntry)
        started = false
    }

    private fun startEntry(entry: Entry) {
        if (entry.isStarted) return
        entry.monitor.start()
        entry.isStarted = true
    }

    private fun stopEntry(entry: Entry) {
        if (!entry.isStarted) return
        try {
            entry.monitor.stop()
        } catch (e: Exception) {
            logger.error("DI_ERROR", "${entry.name} monitor cleanup failed: ${e.message}", e)
        } finally {
            entry.isStarted = false
        }
    }

    private data class Entry(
        val name: String,
        val monitor: IslandMonitor,
        var enabled: Boolean,
        var isStarted: Boolean = false
    )
}
