package com.example.heroapp.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.heroapp.util.HeroImageUrlResolver
import timber.log.Timber

@Composable
fun HeroAvatar(
    heroId: String,
    heroName: String,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    allowHardware: Boolean = true,
    onBitmapLoaded: ((Bitmap) -> Unit)? = null
) {
    val context = LocalContext.current
    val resolvedUrl = remember(heroId, heroName, imageUrl) {
        HeroImageUrlResolver.resolve(id = heroId, name = heroName, rawUrl = imageUrl)
    }
    val fallbackPainter = rememberVectorPainter(Icons.Default.Person)

    val request = remember(context, heroId, resolvedUrl, allowHardware) {
        ImageRequest.Builder(context)
            .data(resolvedUrl)
            .memoryCacheKey("hero_$heroId")
            .diskCacheKey("hero_$heroId")
            .crossfade(true)
            .allowHardware(allowHardware)
            .build()
    }

    AsyncImage(
        model = request,
        contentDescription = heroName,
        contentScale = contentScale,
        error = fallbackPainter,
        fallback = fallbackPainter,
        onSuccess = { state ->
            if (onBitmapLoaded != null) {
                runCatching { state.result.drawable.toBitmap() }
                    .onSuccess(onBitmapLoaded)
            }
        },
        onError = { state ->
            Timber.w(state.result.throwable, "Failed to load portrait for %s (%s)", heroName, resolvedUrl)
        },
        modifier = modifier.background(placeholderColor)
    )
}
