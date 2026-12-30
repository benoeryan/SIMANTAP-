package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowTier {
    COMPACT,
    MEDIUM,
    EXPANDED
}

fun resolveWindowTier(maxWidth: Dp): WindowTier = when {
    maxWidth < 600.dp -> WindowTier.COMPACT
    maxWidth < 840.dp -> WindowTier.MEDIUM
    else -> WindowTier.EXPANDED
}

@Composable
fun AdaptiveCenteredPane(
    maxWidth: Dp = 1120.dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxWidth)
        ) {
            content()
        }
    }
}
