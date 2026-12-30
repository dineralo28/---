package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BanglaNumberUtils {
    private val englishDigits = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBangla(number: Number): String {
        return toBangla(number.toString())
    }

    fun toBangla(str: String): String {
        val sb = StringBuilder()
        for (char in str) {
            val index = englishDigits.indexOf(char)
            if (index != -1) {
                sb.append(banglaDigits[index])
            } else {
                sb.append(char)
            }
        }
        return sb.toString()
    }

    fun toEnglish(str: String): String {
        val sb = StringBuilder()
        for (char in str) {
            val index = banglaDigits.indexOf(char)
            if (index != -1) {
                sb.append(englishDigits[index])
            } else {
                sb.append(char)
            }
        }
        return sb.toString()
    }

    fun getTodayDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun getFormattedBanglaDate(): String {
        val sdf = SimpleDateFormat("dd MMMM, yyyy", Locale.getDefault())
        return toBangla(sdf.format(Date()))
    }
}
