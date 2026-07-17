package com.wally.demo.timsdk.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

@Composable
fun LazyItemScope.EmptyPage(modifier: Modifier) {
    Box(
        modifier = modifier
            .fillParentMaxHeight(0.85f)
            .fillParentMaxWidth()
            .animateItem(),
            contentAlignment = Alignment.Center
    ) {
        Text(
            modifier = Modifier,
            text ="Empty",
            fontSize = 68.sp,
            lineHeight = 70.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
        )
    }


}