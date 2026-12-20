package com.example.travelplanner.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal object OrbitControls {
    val gradient = Brush.horizontalGradient(listOf(Color(0xFFFC4B08), Color(0xFFFFA360)))
    val onGradient = Color(0xFF2A1005)
    val shape = RoundedCornerShape(14.dp)
    val compactShape = RoundedCornerShape(12.dp)
    val touchSize = 48.dp
}
