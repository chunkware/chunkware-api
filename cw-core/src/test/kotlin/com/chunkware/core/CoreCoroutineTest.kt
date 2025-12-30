package com.chunkware.core

import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CoreCoroutineTest {
    @Test
    fun `suspending function completes`() = runTest {
        // prosty test korzystający z kotlinx-coroutines-test
        suspend fun work(): String {
            delay(10)
            return "ok"
        }

        val result = work()
        assertEquals("ok", result)
    }
}

