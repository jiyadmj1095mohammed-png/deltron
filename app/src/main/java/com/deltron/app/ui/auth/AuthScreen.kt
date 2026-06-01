package com.deltron.app.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deltron.app.audio.SoundManager
import com.deltron.app.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    soundManager: SoundManager,
    onAuthSuccess: () -> Unit
) {
    var showCard by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(150); showCard = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep),
        contentAlignment = Alignment.Center
    ) {
        // Subtle lime radial glow in background
        Box(
            modifier = Modifier
                .size(500.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(LimeGreenDim, Color.Transparent),
                        radius = 600f
                    )
                )
        )

        AnimatedVisibility(
            visible = showCard,
            enter   = fadeIn(tween(400)) + scaleIn(initialScale = 0.95f, animationSpec = tween(400))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .padding(24.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(BgSurface)
                    .border(1.dp, BgCardBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 28.dp, vertical = 32.dp)
            ) {
                // Lime badge
                Box(
                    modifier = Modifier
                        .background(LimeGreenDim, RoundedCornerShape(20.dp))
                        .border(1.dp, LimeGreen.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Text(
                        text       = "SYSTEM CORE V1.0",
                        color      = LimeGreen,
                        fontSize   = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text       = "Initiate Protocol",
                    color      = TextPrimary,
                    fontSize   = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text      = "Sync your neural interface to the Firebase grid for cross-device restoration.",
                    color     = TextSecondary,
                    fontSize  = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Google Sign-In button — Life Reset style: lime border + dark fill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LimeGreenDim)
                        .border(1.dp, LimeGreen.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .clickable {
                            soundManager.playSuccessSound()
                            onAuthSuccess()
                        }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        text       = "G",
                        color      = Color(0xFFEA4335),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize   = 18.sp,
                        modifier   = Modifier.padding(end = 12.dp)
                    )
                    Text(
                        text       = "Continue with Google",
                        color      = LimeGreen,
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text     = "By continuing, you agree to DELTRON's 90-day commitment framework.",
                    color    = TextDim,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp
                )
            }
        }
    }
}
