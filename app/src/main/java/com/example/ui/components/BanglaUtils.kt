package com.example.ui.components

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BanglaUtils {
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBanglaDigits(numberStr: String): String {
        return numberStr.map { char ->
            if (char in '0'..'9') {
                banglaDigits[char - '0']
            } else {
                char
            }
        }.joinToString("")
    }

    fun toBanglaDigits(number: Number): String {
        return toBanglaDigits(number.toString())
    }

    fun formatCurrency(amount: Double): String {
        val formatted = String.format(Locale.US, "%.2f", amount)
        return "৳ " + toBanglaDigits(formatted)
    }

    fun formatDate(timestamp: Long): String {
        val date = Date(timestamp)
        val sdf = SimpleDateFormat("dd MMMM, yyyy", Locale("bn", "BD"))
        return sdf.format(date)
    }

    fun formatMonthYear(timestamp: Long): String {
        val date = Date(timestamp)
        val sdf = SimpleDateFormat("MMMM yyyy", Locale("bn", "BD"))
        return sdf.format(date)
    }
}

// Extension properties for easy Composable rendering
fun Number.toBangla(): String = BanglaUtils.toBanglaDigits(this)
fun Double.toBanglaCurrency(): String = BanglaUtils.formatCurrency(this)
fun Long.toBanglaDate(): String = BanglaUtils.formatDate(this)
