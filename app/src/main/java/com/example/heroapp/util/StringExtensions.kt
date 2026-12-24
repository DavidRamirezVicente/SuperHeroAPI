package com.example.heroapp.util

import java.util.Locale

fun String.capitalizeFirst(): String {
    if (isEmpty()) return this
    return replaceFirstChar { ch ->
        if (ch.isLowerCase()) ch.titlecase(Locale.ROOT) else ch.toString()
    }
}

fun String?.displayOrUnknown(fallback: String = "Unknown"): String {
    val trimmed = this?.trim().orEmpty()
    return if (trimmed.isEmpty() || trimmed.equals("null", ignoreCase = true) || trimmed == "-") {
        fallback
    } else {
        trimmed
    }
}
