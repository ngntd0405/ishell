package com.ngntd.dynamicisland

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IslandClipboardEventReducerTest {
    @Test
    fun `stores first clip without emitting event`() {
        val (state, event) = IslandClipboardEventReducer.reduce(
            text = "already copied",
            state = IslandClipboardMonitorState()
        )

        assertEquals(IslandClipboardMonitorState(lastClipText = "already copied", isFirstRun = false), state)
        assertNull(event)
    }

    @Test
    fun `emits when clipboard text changes after first run`() {
        val (_, event) = IslandClipboardEventReducer.reduce(
            text = "new text",
            state = IslandClipboardMonitorState(lastClipText = "old text", isFirstRun = false)
        )

        assertEquals(IslandEvent.OnClipboardChanged("new text", ClipType.TEXT), event)
    }

    @Test
    fun `classifies links and phone numbers`() {
        assertEquals(ClipType.LINK, IslandClipboardEventReducer.classify("https://example.com"))
        assertEquals(ClipType.PHONE, IslandClipboardEventReducer.classify("+84 912-345-678"))
        assertEquals(ClipType.TEXT, IslandClipboardEventReducer.classify("hello"))
    }
}
