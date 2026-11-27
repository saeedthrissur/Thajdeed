package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun AppLogo(
    logoEmoji: String,
    logoUri: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    fallbackIcon: ImageVector = Icons.Default.AccountBalance,
    tintColor: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.25f))
            .background(tintColor.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        if (logoUri.isNotEmpty()) {
            AsyncImage(
                model = logoUri,
                contentDescription = "App Logo",
                modifier = Modifier.fillMaxSize()
            )
        } else if (logoEmoji.isNotEmpty()) {
            Text(
                text = logoEmoji,
                fontSize = (size.value * 0.55f).sp,
                textAlign = TextAlign.Center
            )
        } else {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = "Default App Logo",
                tint = tintColor,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}
