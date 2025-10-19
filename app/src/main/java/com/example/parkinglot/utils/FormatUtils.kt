package com.example.parkinglot.utils

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

object FormatUtils {
    fun formatCurrency(value: BigDecimal?): String {
        if (value == null) return "0"
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        return formatter.format(value)
    }

}