package com.chunkware.config

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.nio.file.Files
import kotlin.io.path.writeText

// Minimal stub dla ConfigurationBase
open class ConfigurationBase(val file: java.io.File) {
    private var data: Map<String, String> = emptyMap()

    open fun reload() {
        val text = file.readText()
        // prosty parser: linia "key: value"
        data = text.lines().mapNotNull {
            val idx = it.indexOf(":")
            if (idx <= 0) return@mapNotNull null
            val k = it.substring(0, idx).trim()
            val v = it.substring(idx + 1).trim()
            k to v
        }.toMap()
    }

    fun getString(path: String): String? = data[path]
}

class ConfigurationReloadTest {
    @Test
    fun `reload reads file`() {
        val temp = Files.createTempFile("test-config", ".yml")
        temp.writeText("testValue: hello")

        val cfg = object : ConfigurationBase(temp.toFile()) {}
        cfg.reload()

        assertEquals("hello", cfg.getString("testValue"))
    }
}

