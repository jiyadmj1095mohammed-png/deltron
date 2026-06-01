package com.deltron.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deltron.app.audio.SoundManager
import com.deltron.app.data.model.UserProfile
import com.deltron.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userProfile: UserProfile?,
    soundManager: SoundManager,
    syncState: String,           // "idle" | "syncing" | "synced"
    onSaveProfile: (name: String) -> Unit,
    onToggleCloud: (Boolean) -> Unit
) {
    var nameInput   by remember { mutableStateOf(userProfile?.name ?: "Aura Seeker") }
    var isCloud     by remember { mutableStateOf(userProfile?.storageMode == "cloud") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "SETTINGS",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // ── Profile card ─────────────────────────────────────────────────────
        SettingsCard(title = "PROFILE") {
            // Display name
            Text(text = "Display Name", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor   = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor  = LimeGreen,
                    unfocusedBorderColor = BgCardBorder,
                    focusedContainerColor  = BgCardElevated,
                    unfocusedContainerColor = BgCardElevated
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Email — hardlocked read-only
            Text(text = "Email (read-only)", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(BgCard)
                    .border(1.dp, BgCardBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Text(text = userProfile?.email ?: "aura.seeker@firebase.net", color = TextDim, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    soundManager.playSuccessSound()
                    onSaveProfile(nameInput)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LimeGreenDim, RoundedCornerShape(8.dp))
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Save Profile", color = LimeGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Storage Topology card ─────────────────────────────────────────────
        SettingsCard(title = "DATABASE TOPOLOGY") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isCloud) "Cloud Sync Active" else "Local Storage Mode",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isCloud) "Data synced via Firebase Firestore" else "Offline Room SQLite engine",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = isCloud,
                    onCheckedChange = {
                        isCloud = it
                        soundManager.playTapSound()
                        onToggleCloud(it)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor  = BgDeep,
                        checkedTrackColor  = LimeGreen,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = BgCardElevated
                    )
                )
            }

            if (isCloud) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Sync status indicator dot
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                color = when (syncState) {
                                    "syncing" -> Amber
                                    "synced"  -> LimeGreen
                                    else      -> TextDim
                                },
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                    Text(
                        text = when (syncState) {
                            "syncing" -> "Syncing to Firebase Firestore..."
                            "synced"  -> "✓ Firebase backup intact"
                            else      -> "Idle"
                        },
                        color = when (syncState) {
                            "syncing" -> Amber
                            "synced"  -> LimeGreen
                            else      -> TextDim
                        },
                        fontSize   = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── App Info card ─────────────────────────────────────────────────────
        SettingsCard(title = "APP INFO") {
            InfoRow(label = "App", value = "DELTRON")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(label = "Version", value = "1.0.0")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(label = "Cycle", value = "90-Day Behavioral Reset")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(label = "Engine", value = "Jetpack Compose + Room")
        }

        Spacer(modifier = Modifier.height(90.dp))
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(BgSurface)
            .border(1.dp, BgCardBorder, RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Column {
            Text(
                text = title,
                color = LimeGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextSecondary, fontSize = 13.sp)
        Text(text = value, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
