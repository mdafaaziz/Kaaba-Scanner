package com.example.myapplication.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtil {
    private val sdfFull = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID"))
    private val sdfDate = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID"))

    fun formatFull(date: Date): String = sdfFull.format(date)
    fun formatDate(date: Date): String = sdfDate.format(date)
}
