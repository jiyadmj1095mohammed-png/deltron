package com.deltron.app.ui.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deltron.app.data.model.UserProfile
import com.deltron.app.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnalyticsScreen(
    userProfile: UserProfile?,
    attributes: Map<String, Int>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "ANALYTICS",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── Radar Chart Card ────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(BgSurface)
                .border(1.dp, BgCardBorder, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "ATTRIBUTE RADAR",
                    color = LimeGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                val labels = listOf("Wisdom", "Strength", "Discipline", "Focus", "Confidence")
                val values = labels.map { (attributes[it] ?: 30).coerceIn(0, 100) / 100f }

                RadarChart(
                    labels = labels,
                    values = values,
                    modifier = Modifier
                        .size(240.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Attribute progress bars ─────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(BgSurface)
                .border(1.dp, BgCardBorder, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "CHARACTER STATS",
                    color = LimeGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                val attrs = listOf(
                    "Wisdom"     to (attributes["Wisdom"]     ?: 30),
                    "Strength"   to (attributes["Strength"]   ?: 30),
                    "Discipline" to (attributes["Discipline"] ?: 30),
                    "Focus"      to (attributes["Focus"]      ?: 30),
                    "Confidence" to (attributes["Confidence"] ?: 30)
                )

                attrs.forEach { (label, value) ->
                    AttributeBar(label = label, value = value)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Anti-Identity card ──────────────────────────────────────────────
        if (!userProfile?.antiIdentity.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(BgSurface)
                    .border(1.dp, Danger.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(DangerDim, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "ANTI-IDENTITY",
                                color = Danger,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "\"${userProfile!!.antiIdentity}\"",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── 90-day cycle progress ───────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(BgSurface)
                .border(1.dp, BgCardBorder, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "90-DAY CYCLE",
                    color = LimeGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Day 1 of 90",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BgCardElevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(1f / 90f)
                            .fillMaxHeight()
                            .background(LimeGreen, RoundedCornerShape(4.dp))
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "1.1% complete — keep stacking wins.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(90.dp)) // nav bar padding
    }
}

@Composable
private fun AttributeBar(label: String, value: Int) {
    val pct = (value / 100f).coerceIn(0f, 1f)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(text = "$value / 100", color = TextSecondary, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(BgCardElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(pct)
                    .fillMaxHeight()
                    .background(
                        if (pct > 0.7f) LimeGreen
                        else if (pct > 0.4f) Purple
                        else Danger,
                        RoundedCornerShape(3.dp)
                    )
            )
        }
    }
}

@Composable
private fun RadarChart(
    labels: List<String>,
    values: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = size.minDimension / 2f - 24f
        val n = labels.size

        // Draw grid rings (3 levels)
        for (ring in 1..3) {
            val r = maxR * ring / 3f
            val gridPath = Path()
            for (i in 0 until n) {
                val angle = Math.toRadians((360.0 / n) * i - 90.0)
                val x = cx + r * cos(angle).toFloat()
                val y = cy + r * sin(angle).toFloat()
                if (i == 0) gridPath.moveTo(x, y) else gridPath.lineTo(x, y)
            }
            gridPath.close()
            drawPath(gridPath, color = Color(0xFF2B2B2B), style = Stroke(width = 1f))
        }

        // Draw axes
        for (i in 0 until n) {
            val angle = Math.toRadians((360.0 / n) * i - 90.0)
            drawLine(
                color = Color(0xFF3D3D42),
                start = Offset(cx, cy),
                end   = Offset(cx + maxR * cos(angle).toFloat(), cy + maxR * sin(angle).toFloat()),
                strokeWidth = 1f
            )
        }

        // Draw data polygon (filled)
        val dataPath = Path()
        for (i in 0 until n) {
            val angle = Math.toRadians((360.0 / n) * i - 90.0)
            val r = maxR * values[i]
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
        }
        dataPath.close()

        // Fill
        drawPath(dataPath, color = Color(0x55C0FF73)) // lime alpha fill
        // Border stroke
        drawPath(dataPath, color = Color(0xFFC0FF73), style = Stroke(width = 3f))

        // Draw axis dots
        for (i in 0 until n) {
            val angle = Math.toRadians((360.0 / n) * i - 90.0)
            val r = maxR * values[i]
            drawCircle(
                color  = Color(0xFFC0FF73),
                radius = 5f,
                center = Offset(cx + r * cos(angle).toFloat(), cy + r * sin(angle).toFloat())
            )
        }
    }
}
