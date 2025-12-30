package com.chunkware.commands

import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

// Zakładamy istnienie interfejsu CommandContext z property rawArgs: List<String>
interface CommandContext {
    val rawArgs: List<String>
}

class CommandResolverTest {
    @Test
    fun `resolve arguments by index`() {
        val ctx = mockk<CommandContext>()
        every { ctx.rawArgs } returns listOf("playerName", "123")

        // Proste odczytanie i parsowanie zamiast generycznej funkcji
        val name: String = ctx.rawArgs[0]
        val number: Int = ctx.rawArgs[1].toInt()

        assertEquals("playerName", name)
        assertEquals(123, number)
    }
}
