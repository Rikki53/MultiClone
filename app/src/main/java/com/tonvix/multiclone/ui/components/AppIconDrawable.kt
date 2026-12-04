package com.tonvix.multiclone.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

/** Tampilkan ikon aplikasi (Drawable) di Compose. */
@Composable
fun AppIconDrawable(icon: Drawable?, modifier: Modifier = Modifier, contentDescription: String? = null) {
    val bitmap = remember(icon) { icon?.toBitmap(96, 96)?.asImageBitmap() }
    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = contentDescription, modifier = modifier)
    }
}
