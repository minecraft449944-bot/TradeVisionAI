package com.tradevision.ai.util

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

private val dateFormat = SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault())

fun formatTimestamp(timestamp: Long): String = dateFormat.format(java.util.Date(timestamp))

fun formatRelativeTime(timestamp: Long, now: Long = System.currentTimeMillis()): String {
    val minutes = TimeUnit.MILLISECONDS.toMinutes(now - timestamp).coerceAtLeast(0)
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        minutes < 1440 -> "${minutes / 60}h ago"
        minutes < 10080 -> "${minutes / 1440}d ago"
        else -> formatTimestamp(timestamp)
    }
}
