package com.example.pulseflow.util

import androidx.compose.ui.graphics.Color
import com.example.pulseflow.ui.theme.ElectroLime
import com.example.pulseflow.ui.theme.NeonPurple

object ColorUtils {
    fun getGenreColor(genre: String): Color = when (genre) {
        "Phonk" -> ElectroLime
        "Rap", "Hip-Hop" -> NeonPurple
        "R&B" -> Color(0xFFFF6B9D)
        else -> Color(0xFF03A9F4)
    }
}