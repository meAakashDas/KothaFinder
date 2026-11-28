package com.example.kothafinder.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    fun formatNpr(amount: Int): String {
        val clamped = if (amount < 0) 0 else amount
        val formatted = NumberFormat.getIntegerInstance(Locale.US).format(clamped)
        return "NPR $formatted"
    }

    fun formatNpr(amount: Long): String {
        val clamped = if (amount < 0L) 0L else amount
        val formatted = NumberFormat.getIntegerInstance(Locale.US).format(clamped)
        return "NPR $formatted"
    }

    fun formatTimestamp(timestamp: Long): String {
        if (timestamp <= 0L) {
            return "-"
        }
        return try {
            SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(timestamp))
        } catch (_: Throwable) {
            "-"
        }
    }

    fun safeInt(raw: String, fallback: Int = 0): Int {
        val cleaned = raw.replace(",", "").replace(" ", "").trim()
        return cleaned.toIntOrNull() ?: fallback
    }

    fun safePositiveIntOrNull(raw: String): Int? {
        val cleaned = raw.replace(",", "").replace(" ", "").trim()
        val parsed = cleaned.toIntOrNull() ?: return null
        return if (parsed > 0) parsed else null
    }

    fun initials(fullName: String): String {
        val parts = fullName.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        if (parts.isEmpty()) {
            return "K"
        }
        return parts.take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
    }
}
