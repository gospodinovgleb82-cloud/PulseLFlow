package com.example.pulseflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.pulseflow.ui.theme.ElectroLime
import com.example.pulseflow.ui.theme.NeonPurple

@Composable
fun TrackCover(
    coverUrl: String,
    title: String,
    genre: String,
    size: Dp = 56.dp,
    cornerRadius: Dp = 12.dp
) {
    val genreColor = when (genre) {
        "Phonk" -> ElectroLime
        "Rap", "Hip-Hop" -> NeonPurple
        else -> Color(0xFF03A9F4)
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.radialGradient(
                    colors = listOf(genreColor.copy(alpha = 0.6f), Color.Black)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (coverUrl.isNotEmpty()) {
            AsyncImage(
                model = coverUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(cornerRadius))
            )
        } else {
            // Заглушка если нет обложки — первая буква названия
            Text(
                text = title.firstOrNull()?.toString() ?: "?",
                color = Color.White,
                fontSize = (size.value * 0.4f).sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}