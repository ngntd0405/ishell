package com.ngntd.dynamicisland

import org.junit.Assert.assertEquals
import org.junit.Test

class IslandMonitorRegistryTest {
    @Test
    fun `starts monitors in registration order`() {
        val calls = mutableListOf<String>()
        val registry = IslandMonitorRegistry(FakeMonitorLogger())

        registry.register("first", FakeMonitor("first", calls))
        registry.register("second", FakeMonitor("second", calls))

        registry.startAll()

        assertEquals(listOf("start:first", "start:second"), calls)
    }

    @Test
    fun `stops monitors in reverse registration order`() {
        val calls = mutableListOf<String>()
        val registry = IslandMonitorRegistry(FakeMonitorLogger())

        registry.register("first", FakeMonitor("first", calls))
        registry.register("second", FakeMonitor("second", calls))
        registry.startAll()
        calls.clear()

        registry.stopAll()

        assertEquals(listOf("stop:second", "stop:first"), calls)
    }

    @Test
    fun `continues stopping monitors after one stop fails`() {
        val calls = mutableListOf<String>()
        val logger = FakeMonitorLogger()
        val registry = IslandMonitorRegistry(logger)

        registry.register("first", FakeMonitor("first", calls))
        registry.register("second", FakeMonitor("second", calls, failStop = true))
        registry.register("third", FakeMonitor("third", calls))
        registry.startAll()
        calls.clear()

        registry.stopAll()

        assertEquals(listOf("stop:third", "stop:second", "stop:first"), calls)
        assertEquals(listOf("second monitor cleanup failed: boom"), logger.errors)
    }

    @Test
    fun `starts and stops optional monitor only when enabled state changes`() {
        val calls = mutableListOf<String>()
        val registry = IslandMonitorRegistry(FakeMonitorLogger())
        registry.register("optional", FakeMonitor("optional", calls), enabled = false)

        registry.startAll()
        registry.setEnabled("optional", true)
        registry.setEnabled("optional", true)
        registry.setEnabled("optional", false)
        registry.setEnabled("optional", false)

        assertEquals(listOf("start:optional", "stop:optional"), calls)
    }

    private class FakeMonitor(
        private val name: String,
        private val calls: MutableList<String>,
        private val failStop: Boolean = false
    ) : IslandMonitor {
        override fun start() {
            calls += "start:$name"
        }

        override fun stop() {
            calls += "stop:$name"
            if (failStop) error("boom")
        }
    }

    private class FakeMonitorLogger : IslandMonitorLogger {
        val errors = mutableListOf<String>()

        override fun error(tag: String, message: String, throwable: Throwable?) {
            errors += message
        }

        override fun debug(tag: String, message: String) = Unit
    }
}
