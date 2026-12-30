package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TikTokColors

@Composable
fun VideoThumbnail(
    uri: String,
    contentDescription: String,
    getCachedThumbnail: (String) -> Bitmap?,
    loadThumbnail: suspend (String) -> Bitmap?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    darkBackdrop: Boolean = true,
) {
    // Immediate sync cache lookup avoids blank flicker while swiping/scrolling
    val cached = remember(uri) { getCachedThumbnail(uri) }
    val bitmap by produceState(initialValue = cached, key1 = uri) {
        if (value == null) {
            value = loadThumbnail(uri)
        }
    }

    val backdropColor = if (darkBackdrop) TikTokColors.Canvas else TikTokColors.Surface

    Box(
        modifier = modifier.background(backdropColor),
        contentAlignment = Alignment.Center,
    ) {
        val currentBitmap = bitmap
        if (currentBitmap != null && !currentBitmap.isRecycled) {
            Image(
                bitmap = currentBitmap.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.Videocam,
                contentDescription = null,
                tint = TikTokColors.TextDisabled,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}
