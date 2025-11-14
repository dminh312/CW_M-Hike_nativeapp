package com.example.m_hiker.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateHelper {

    private const val DATE_FORMAT = "dd/MM/yyyy"
    private const val DATE_TIME_FORMAT = "dd/MM/yyyy HH:mm:ss"

    fun getCurrentDate(): String {
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        return sdf.format(Date())
    }

    fun getCurrentDateTime(): String {
        val sdf = SimpleDateFormat(DATE_TIME_FORMAT, Locale.getDefault())
        return sdf.format(Date())
    }

    fun isValidDate(dateStr: String): Boolean {
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        sdf.isLenient = false
        return try {
            sdf.parse(dateStr)
            true
        } catch (_: Exception) {
            false
        }
    }
}