package com.yubera.app.features.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaSurfaceElevated

@Composable
internal fun ProfileCollectionPoster(
    posterUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (posterUrl.isNullOrBlank()) {
        PosterFallback(modifier)
        return
    }
    val painter = rememberAsyncImagePainter(posterUrl)
    when (painter.state) {
        is AsyncImagePainter.State.Success -> Image(painter, contentDescription, modifier, contentScale = contentScale)
        else -> PosterFallback(modifier)
    }
}

@Composable
private fun PosterFallback(modifier: Modifier) {
    Box(modifier.fillMaxSize().background(YuberaSurfaceElevated), contentAlignment = Alignment.Center) {
        Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = YuberaMuted)
    }
}
