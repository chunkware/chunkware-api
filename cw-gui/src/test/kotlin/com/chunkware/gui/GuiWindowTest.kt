package com.chunkware.gui

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

// Minimal stub dla GuiWindow
class GuiWindow(val size: Int) {
    private val handlers = mutableMapOf<Int, (Int) -> Unit>()

    fun setItem(slot: Int, action: (Int) -> Unit) {
        handlers[slot] = action
    }

    fun simulateClick(slot: Int) {
        handlers[slot]?.invoke(slot)
    }
}

class GuiWindowTest {
    @Test
    fun `click handler invoked when item clicked`() {
        var called = false
        val window = GuiWindow(9)
        window.setItem(0) { _ -> called = true }

        window.simulateClick(0)

        assertTrue(called)
    }
}

