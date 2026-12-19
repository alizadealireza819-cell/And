package com.example.util

fun Int.toPersianDigits(): String = toString().toPersianDigits()

fun String.toPersianDigits(): String {
    val map = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return buildString(length) {
        for (ch in this@toPersianDigits) {
            if (ch in '0'..'9') append(map[ch - '0']) else append(ch)
        }
    }
}

fun formatElapsedTimeFa(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    val mm = mins.toString().padStart(2, '0')
    val ss = secs.toString().padStart(2, '0')
    return "$mm:$ss".toPersianDigits()
}
