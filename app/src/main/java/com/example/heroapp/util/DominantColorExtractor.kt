package com.example.heroapp.util

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DominantColorExtractor {
    private const val SAMPLE_SIZE_PX = 64

    suspend fun extract(bitmap: Bitmap): Color? = withContext(Dispatchers.Default) {
        if (bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0) return@withContext null

        val softwareBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false) ?: return@withContext null
        } else {
            bitmap
        }

        val scaled = if (softwareBitmap.width > SAMPLE_SIZE_PX || softwareBitmap.height > SAMPLE_SIZE_PX) {
            val scale = SAMPLE_SIZE_PX.toFloat() / maxOf(softwareBitmap.width, softwareBitmap.height)
            Bitmap.createScaledBitmap(
                softwareBitmap,
                (softwareBitmap.width * scale).toInt().coerceAtLeast(1),
                (softwareBitmap.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            softwareBitmap
        }

        try {
            Palette.from(scaled)
                .maximumColorCount(8)
                .generate()
                .dominantSwatch
                ?.rgb
                ?.let(::Color)
        } finally {
            if (scaled !== softwareBitmap) scaled.recycle()
            if (softwareBitmap !== bitmap) softwareBitmap.recycle()
        }
    }
}
