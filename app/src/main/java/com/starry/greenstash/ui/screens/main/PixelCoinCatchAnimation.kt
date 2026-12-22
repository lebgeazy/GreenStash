package com.starry.greenstash.ui.screens.main

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starry.greenstash.R
import com.starry.greenstash.ui.theme.greenstashFont
import kotlin.math.sin

@Composable
fun PixelCoinCatchAnimation() {
    val transition = rememberInfiniteTransition(label = "coin catch")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250),
            repeatMode = RepeatMode.Restart
        ),
        label = "coin flight"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8E8)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Canvas(modifier = Modifier.size(width = 280.dp, height = 280.dp)) {
                val cell = size.width / 24f
                fun pixel(x: Int, y: Int, color: Color, width: Int = 1, height: Int = 1) {
                    drawRect(
                        color = color,
                        topLeft = Offset(x * cell, y * cell),
                        size = Size(width * cell, height * cell)
                    )
                }

                val skin = Color(0xFF70452F)
                val shirt = Color(0xFF20233C)
                val hair = Color(0xFF17120F)
                val gold = Color(0xFFF4C542)
                val coinX = (3f + progress * 15f).toInt()
                val coinY = (10f - sin(progress * Math.PI).toFloat() * 6f - progress * 3f).toInt()

                pixel(4, 20, Color(0xFFD8B768), 16, 1)
                pixel(12, 4, hair, 4, 1)
                pixel(11, 5, hair, 1, 1)
                pixel(12, 5, skin, 4, 1)
                pixel(12, 6, skin, 4, 1)
                pixel(13, 7, skin, 2, 1)
                pixel(11, 8, shirt, 6, 5)
                pixel(10, 9, shirt, 1, 2)
                pixel(9, 10, skin, 2, 1)
                pixel(16, 8, shirt, 1, 1)
                pixel(17, 7, skin, 2, 1)
                pixel(18, 7, skin, 2, 1)
                pixel(11, 13, shirt, 2, 3)
                pixel(14, 13, shirt, 2, 3)
                pixel(10, 16, skin, 2, 1)
                pixel(15, 16, skin, 2, 1)
                pixel(9, 17, shirt, 3, 1)
                pixel(15, 17, shirt, 3, 1)
                pixel(9, 18, shirt, 3, 1)
                pixel(15, 18, shirt, 3, 1)

                pixel(coinX, coinY, gold, 3, 3)
                pixel(coinX + 1, coinY, Color(0xFFFFE38A), 1, 3)
                pixel(coinX + 1, coinY, Color(0xFF704900), 1, 3)
                pixel(coinX, coinY + 1, Color(0xFF704900), 1, 1)
                pixel(coinX + 2, coinY + 1, Color(0xFF704900), 1, 1)
            }
            Text(
                text = stringResource(R.string.app_name),
                color = Color(0xFF402B00),
                fontFamily = greenstashFont,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.pixel_intro_tagline),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = greenstashFont,
                fontSize = 14.sp
            )
        }
    }
}
