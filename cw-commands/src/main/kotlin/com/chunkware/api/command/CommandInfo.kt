package com.chunkware.api.command

data class CommandInfo(
    val name: String,
    val description: String = "",
    val usage: String = "/<command>",
    val permission: String? = null,
    val aliases: List<String> = emptyList(),
    val playerOnly: Boolean = false,
    val cooldown: Long = 0L
)