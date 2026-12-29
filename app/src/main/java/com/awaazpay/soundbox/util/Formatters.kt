package com.awaazpay.soundbox.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {

    private val timeFormat = SimpleDateFormat("h:mm a", Locale.US)
    private val dateTimeFormat = SimpleDateFormat("dd MMM, h:mm a", Locale.US)
    private val fullDateFormat = SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.US)
    private val dayHeaderFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.US)
    private val fileTimestampFormat = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US)

    fun pkr(amount: Double, showPrefix: Boolean = true): String {
        val nf = NumberFormat.getNumberInstance(Locale.US)
        val hasDecimals = abs(amount - amount.toLong()) >= 0.01
        nf.minimumFractionDigits = if (hasDecimals) 2 else 0
        nf.maximumFractionDigits = if (hasDecimals) 2 else 0
        val formatted = nf.format(abs(amount))
        val sign = if (amount < 0) "-" else ""
        return if (showPrefix) "${sign}Rs. $formatted" else "$sign$formatted"
    }

    fun pkrCompact(amount: Double): String {
        val value = abs(amount)
        return when {
            value >= 10_000_000 -> String.format(Locale.US, "Rs. %.1fCr", value / 10_000_000)
            value >= 100_000 -> String.format(Locale.US, "Rs. %.1fL", value / 100_000)
            else -> pkr(amount)
        }
    }

    fun relativeTime(timestampMillis: Long): String {
        val diff = System.currentTimeMillis() - timestampMillis
        return when {
            diff < 60_000L -> "Just now"
            diff < 3_600_000L -> "${diff / 60_000L}m ago"
            diff < 86_400_000L -> timeFormat.format(Date(timestampMillis))
            else -> dateTimeFormat.format(Date(timestampMillis))
        }
    }

    fun fullDateTime(timestampMillis: Long): String = fullDateFormat.format(Date(timestampMillis))
    fun dayHeader(timestampMillis: Long): String = dayHeaderFormat.format(Date(timestampMillis))
    fun fileStamp(timestampMillis: Long = System.currentTimeMillis()): String = fileTimestampFormat.format(Date(timestampMillis))
}
