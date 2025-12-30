package com.chunkware.api.core.util

import java.text.DecimalFormat
import java.time.Duration

object FormatUtils {

    private val decimalFormat = DecimalFormat("#,###.##")

    fun formatNumber(number: Double): String {
        return decimalFormat.format(number)
    }

    fun formatTime(millis: Long): String {
        val duration = Duration.ofMillis(millis)
        val hours = duration.toHours()
        val minutes = duration.toMinutesPart()
        val seconds = duration.toSecondsPart()

        val sb = StringBuilder()
        if (hours > 0) sb.append("${hours}h ")
        if (minutes > 0) sb.append("${minutes}m ")
        if (seconds > 0 || sb.isEmpty()) sb.append("${seconds}s")

        return sb.toString().trim()
    }
}

// Extensiony
fun Double.format(): String = FormatUtils.formatNumber(this)
fun Long.formatTime(): String = FormatUtils.formatTime(this)