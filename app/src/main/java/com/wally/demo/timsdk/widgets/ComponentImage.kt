package com.wally.demo.timsdk.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.DefaultAlpha
import androidx.compose.ui.layout.ContentScale
import coil3.compose.SubcomposeAsyncImage

@Composable
fun ComponentImage(
    modifier: Modifier = Modifier,
    model: Any?,
    alignment: Alignment = Alignment.Center,
    contentScale: ContentScale = ContentScale.Crop,
    alpha: Float = DefaultAlpha,
    colorFilter: ColorFilter? = null,
    contentDescription: String? = null,
    backgroundColor: Color = Color(color = 0x66888888)
) {
    SubcomposeAsyncImage(
        modifier = modifier,
        model = model,
        alignment = alignment,
        contentScale = contentScale,
        alpha = alpha,
        colorFilter = colorFilter,
        contentDescription = contentDescription,
        loading = {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = backgroundColor)
            )
        },
        error = {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = backgroundColor)
            )
        }
    )
}