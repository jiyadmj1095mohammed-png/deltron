package com.deltron.app.ui.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deltron.app.audio.SoundManager
import com.deltron.app.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun UndoRadialOverlay(
    soundManager: SoundManager,
    onUndoComplete: () -> Unit,
    onDismiss: () -> Unit
) {
    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        val totalMs = 5000f
        val stepMs = 100f
        while (progress < 1f) {
            delay(stepMs.toLong())
            progress += stepMs / totalMs
            if ((progress * 100).toInt() % 10 == 0) {
                soundManager.playTickSound()
            }
        }
        onUndoComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFA000000))
            .pointerInput(Unit) {
                detectTapGestures { onDismiss() } // Tap to dismiss/abort
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(72.dp)
            ) {
                CircularProgressIndicator(
                    progress = progress,
                    color = CrimsonRelapse,
                    trackColor = BgCardBorder,
                    strokeWidth = 6.dp,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = "${(5 - (progress * 5)).toInt() + 1}s",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Hold / Tap to Abort Logging",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun MetricLevelerDialog(
    soundManager: SoundManager,
    habitName: String,
    initialVal: Double,
    maxVal: Double,
    unit: String,
    onCommit: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var currentValue by remember { mutableStateOf(initialVal) }
    var sliderProgress by remember { mutableStateOf((initialVal / maxVal).toFloat().coerceIn(0f, 1f)) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            .pointerInput(Unit) {
                detectTapGestures { onDismiss() } // Tap outside to dismiss
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(280.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(BgCard)
                .border(1.dp, BgCardBorder, RoundedCornerShape(24.dp))
                .clickable(enabled = false) {} // Prevent event propagation
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = habitName,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Leveler adjustment mode. Slide vertically to update consumption.",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Custom Vertical Slider
            Box(
                modifier = Modifier
                    .height(200.dp)
                    .width(60.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFF0F0F13))
                    .border(1.dp, BgCardBorder, RoundedCornerShape(30.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            // Get vertical progress
                            val rectHeight = 200.dp.toPx()
                            val dragY = change.position.y
                            sliderProgress = (1f - (dragY / rectHeight)).coerceIn(0f, 1f)
                            currentValue = (sliderProgress * maxVal).toDouble()
                            
                            if ((sliderProgress * 100).toInt() % 5 == 0) {
                                soundManager.playTickSound()
                            }
                        }
                    }
            ) {
                // Slider Fill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(sliderProgress)
                        .background(
                            Brush.verticalGradient(listOf(NeonBlue, CyberAmethyst))
                        )
                        .align(Alignment.BottomCenter)
                )

                // Leveler Thumb Indicator line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .align(Alignment.BottomCenter)
                        .offset(y = (-200 * sliderProgress).dp + 5.dp)
                        .background(Color.White)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "${String.format("%.1f", currentValue)} / ${String.format("%.1f", maxVal)} $unit",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    soundManager.playSuccessSound()
                    onCommit(currentValue)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(NeonBlue, CyberAmethyst)),
                        RoundedCornerShape(10.dp)
                    )
            ) {
                Text(text = "Commit parameters", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
