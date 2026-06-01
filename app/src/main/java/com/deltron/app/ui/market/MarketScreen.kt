package com.deltron.app.ui.market

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deltron.app.audio.SoundManager
import com.deltron.app.ui.theme.*

@Composable
fun MarketScreen(
    soundManager: SoundManager,
    points: Int,
    gems: Int,
    streakTokens: Int,
    claimedMilestone: Boolean,
    badHabitStreak: Int,
    onBuyStreakToken: () -> Unit,
    onClaimMilestone: () -> Unit,
    onBuyGems: (Int) -> Unit
) {
    var showBuyDialog by remember { mutableStateOf<GemTier?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "MARKET",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── Balance header ───────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BalancePill(icon = "⚡", label = "AP", value = "$points", color = LimeGreen, modifier = Modifier.weight(1f))
            BalancePill(icon = "💎", label = "GEMS", value = "$gems", color = Purple, modifier = Modifier.weight(1f))
            BalancePill(icon = "🛡", label = "TOKENS", value = "$streakTokens", color = Amber, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Streak Protection ────────────────────────────────────────────────
        SectionTitle("STREAK PROTECTION")
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BgSurface)
                .border(1.dp, BgCardBorder, RoundedCornerShape(16.dp))
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "🛡️ Streak Shield", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Protect one streak from a relapse. Burns automatically.", color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Cost: 50 AP  ·  Owned: $streakTokens", color = Amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (points >= 50) LimeGreenDim else BgCardElevated)
                        .border(1.dp, if (points >= 50) LimeGreen.copy(alpha = 0.5f) else BgCardBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            if (points >= 50) {
                                soundManager.playSuccessSound()
                                onBuyStreakToken()
                            } else {
                                soundManager.playFailSound()
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Buy",
                        color = if (points >= 50) LimeGreen else TextDim,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Milestone Rewards ────────────────────────────────────────────────
        SectionTitle("MILESTONE REWARDS")
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BgSurface)
                .border(
                    1.dp,
                    if (badHabitStreak >= 30 && !claimedMilestone) LimeGreen.copy(alpha = 0.5f) else BgCardBorder,
                    RoundedCornerShape(16.dp)
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "💎 30-Day Clean Streak", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Maintain abstinence for 30 days to claim +10 Gems.", color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    // Progress towards 30
                    val progress = (badHabitStreak / 30f).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(BgCardElevated)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .fillMaxHeight()
                                .background(LimeGreen, RoundedCornerShape(3.dp))
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "$badHabitStreak / 30 days", color = TextDim, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                claimedMilestone -> BgCardElevated
                                badHabitStreak >= 30 -> LimeGreenDim
                                else -> BgCardElevated
                            }
                        )
                        .border(
                            1.dp,
                            when {
                                claimedMilestone -> BgCardBorder
                                badHabitStreak >= 30 -> LimeGreen.copy(alpha = 0.5f)
                                else -> BgCardBorder
                            },
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            if (!claimedMilestone && badHabitStreak >= 30) {
                                soundManager.playSuccessSound()
                                onClaimMilestone()
                            } else {
                                soundManager.playFailSound()
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (claimedMilestone) "✓ Claimed" else "Claim",
                        color = if (claimedMilestone) TextDim else if (badHabitStreak >= 30) LimeGreen else TextDim,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Premium Gem Packs ────────────────────────────────────────────────
        SectionTitle("AURA GEMS — INR STORE")
        Spacer(modifier = Modifier.height(10.dp))

        val tiers = listOf(
            GemTier("Starter Cache",     25,  "19.90"),
            GemTier("Growth Bundle",     120, "99.00"),
            GemTier("Ascendant Pack",    300, "199.00")
        )

        tiers.forEachIndexed { idx, tier ->
            GemTierCard(
                tier      = tier,
                highlight = idx == 1,           // middle tier highlighted (best value)
                onClick   = {
                    soundManager.playTapSound()
                    showBuyDialog = tier
                }
            )
            if (idx < tiers.size - 1) Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(90.dp))
    }

    // ── Purchase confirmation dialog ─────────────────────────────────────────
    showBuyDialog?.let { tier ->
        AlertDialog(
            onDismissRequest = { showBuyDialog = null },
            title  = { Text("Confirm Purchase", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text   = {
                Text(
                    text = "Buy ${tier.gems} AURA GEMS for ₹${tier.price}?\n\nThis simulates a Google Play checkout.",
                    color = TextSecondary,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        soundManager.playSuccessSound()
                        onBuyGems(tier.gems)
                        showBuyDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeGreenDim),
                    shape  = RoundedCornerShape(10.dp)
                ) {
                    Text("Buy ₹${tier.price}", color = LimeGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBuyDialog = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = BgSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = LimeGreen,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
    )
}

@Composable
private fun BalancePill(icon: String, label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(BgSurface)
            .border(1.dp, BgCardBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = color, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(text = label, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        }
    }
}

@Composable
private fun GemTierCard(tier: GemTier, highlight: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (highlight) Color(0xFF1A2A12) else BgSurface)
            .border(
                1.dp,
                if (highlight) LimeGreen.copy(alpha = 0.6f) else BgCardBorder,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "💎", fontSize = 28.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    if (highlight) {
                        Box(
                            modifier = Modifier
                                .background(LimeGreenDim, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(text = "BEST VALUE", color = LimeGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Text(text = tier.name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(text = "+${tier.gems} AURA GEMS", color = if (highlight) LimeGreen else TextSecondary, fontSize = 12.sp)
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (highlight) LimeGreen else BgCardElevated)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "₹${tier.price}",
                    color = if (highlight) BgDeep else TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

data class GemTier(val name: String, val gems: Int, val price: String)
