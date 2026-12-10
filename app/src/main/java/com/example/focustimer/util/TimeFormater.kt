package com.example.focustimer.util

import java.util.Locale

fun Int.formatAsTimer(): String {
    val minutes = this / 60
    val seconds = this % 60
    return String.format(Locale.ENGLISH, "%02d:%02d", minutes, seconds)
}