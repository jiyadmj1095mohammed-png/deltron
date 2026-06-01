package com.deltron.app.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deltron.app.audio.SoundManager
import com.deltron.app.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    soundManager: SoundManager,
    onSplashFinished: () -> Unit
) {
    val logoAlpha  = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val splashAlpha = remember { Animatable(1f) }

    var glitchScaleX  by remember { mutableStateOf(1f) }
    var glitchOffsetX by remember { mutableStateOf(0f) }
    var glitchColor   by remember { mutableStateOf(LimeGreen) }
    var isGlitching   by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f,  animationSpec = tween(1200))
        titleAlpha.animateTo(1f, animationSpec = tween(800))
        delay(300)

        isGlitching = true
        soundManager.playGlitchSound()

        repeat(6) { i ->
            glitchScaleX  = if (i % 2 == 0) 1.12f else 0.88f
            glitchOffsetX = (Math.random() * 20 - 10).toFloat()
            glitchColor   = if (i % 2 == 0) LimeGreen else Purple
            delay(50)
        }

        isGlitching   = false
        glitchScaleX  = 1f
        glitchOffsetX = 0f
        glitchColor   = LimeGreen
        delay(200)

        splashAlpha.animateTo(0f, animationSpec = tween(450))
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .graphicsLayer(alpha = splashAlpha.value),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // ── Hexagonal DELTRON Logo ─────────────────────────────────────
            Canvas(
                modifier = Modifier
                    .size(110.dp)
                    .alpha(logoAlpha.value)
                    .graphicsLayer(
                        scaleX       = glitchScaleX,
                        translationX = glitchOffsetX
                    )
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r  = size.minDimension / 2f

                // Outer hexagon
                val hex = Path().apply {
                    for (i in 0..5) {
                        val angle = Math.toRadians(60.0 * i - 30.0)
                        val x = cx + r * Math.cos(angle).toFloat()
                        val y = cy + r * Math.sin(angle).toFloat()
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }
                drawPath(hex, color = glitchColor, style = Stroke(width = 5f))

                // Inner "D" energy lines
                drawLine(glitchColor, Offset(cx - r * 0.3f, cy - r * 0.5f), Offset(cx + r * 0.3f, cy), strokeWidth = 3f)
                drawLine(glitchColor, Offset(cx - r * 0.3f, cy + r * 0.5f), Offset(cx + r * 0.3f, cy), strokeWidth = 3f)
                drawLine(glitchColor, Offset(cx - r * 0.3f, cy - r * 0.5f), Offset(cx - r * 0.3f, cy + r * 0.5f), strokeWidth = 3f)

                // Core glow dot
                drawCircle(glitchColor, radius = 14f, center = Offset(cx, cy), alpha = if (isGlitching) 0.7f else 0.3f)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── DELTRON wordmark ───────────────────────────────────────────
            Text(
                text       = "DELTRON",
                color      = if (isGlitching) glitchColor else TextPrimary,
                fontSize   = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 6.sp,
                modifier   = Modifier
                    .alpha(titleAlpha.value)
                    .graphicsLayer(translationX = glitchOffsetX * 0.5f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text      = "90-Day Behavioral Reset",
                color     = TextSecondary,
                fontSize  = 13.sp,
                fontWeight = FontWeight.Normal,
                modifier  = Modifier.alpha(titleAlpha.value)
            )
        }
    }
}
