package com.example.spider_fin.util

import com.example.spider_fin.data.local.TransactionEntity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val inrLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()
    private val inrFormat = NumberFormat.getCurrencyInstance(inrLocale).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 2
    }
    private val dayFormat = SimpleDateFormat("d MMM", Locale.getDefault())


    fun formatInr(paise: Long, signedPrefix: String = ""): String {
        val rupees = abs(paise) / 100.0
        val formatted = inrFormat.format(rupees).let {
            if (paise % 100 == 0L) it.removeSuffix(".00") else it
        }
        return if (paise < 0 && signedPrefix.isEmpty()) "-$formatted" else "$signedPrefix$formatted"
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatTime(millis: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatDay(millis: Long): String = dayFormat.format(Date(millis))


    fun formatDayRange(startMillis: Long, endMillis: Long): String {
        val start = Calendar.getInstance().apply { timeInMillis = startMillis }
        val end = Calendar.getInstance().apply { timeInMillis = endMillis }
        val sameYear = start.get(Calendar.YEAR) == end.get(Calendar.YEAR)
        val sameDay = sameYear && start.get(Calendar.DAY_OF_YEAR) == end.get(Calendar.DAY_OF_YEAR)
        val sameMonth = sameYear && start.get(Calendar.MONTH) == end.get(Calendar.MONTH)
        return when {
            sameDay -> formatDay(endMillis)
            sameMonth -> "${start.get(Calendar.DAY_OF_MONTH)}–${formatDay(endMillis)}"
            else -> "${formatDay(startMillis)}–${formatDay(endMillis)}"
        }
    }

    fun toCsv(transactions: List<TransactionEntity>): String {
        val header = "Date,Person,Direction,Category,AmountINR,Note"
        val rows = transactions.map { tx ->
            val amount = String.format(Locale.US, "%.2f", tx.amountPaise / 100.0)
            val safeName = "\"${tx.personName.replace("\"", "\"\"")}\""
            val safeNote = "\"${tx.note.replace("\"", "\"\"")}\""
            "${formatDateTime(tx.createdAtMillis)},$safeName,${tx.type.name},${tx.category},$amount,$safeNote"
        }
        return (listOf(header) + rows).joinToString("\n")
    }
}
