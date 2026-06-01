package com.deltron.app.ui.folders

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deltron.app.audio.SoundManager
import com.deltron.app.data.model.Habit
import com.deltron.app.ui.theme.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProgressFoldersScreen(
    habits: List<Habit>,
    soundManager: SoundManager,
    onUpdateHabit: (Habit) -> Unit
) {
    var activeFolder by remember { mutableStateOf<String?>(null) }
    var selectedDotIndex by remember { mutableStateOf<Int?>(null) }
    var selectedDotHabit by remember { mutableStateOf<Habit?>(null) }

    val folders = listOf(
        FolderData("health", "Health Refactoring", "🌱"),
        FolderData("mind", "Cognitive Cleanse", "🧘"),
        FolderData("discipline", "Willpower Forge", "⚔️")
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "BEHAVIORAL GALLERIES",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Grid Folders list
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(folders) { folder ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(BgCard)
                            .border(1.dp, BgCardBorder, RoundedCornerShape(20.dp))
                            .combinedClickable(
                                onDoubleClick = {
                                    soundManager.playSuccessSound()
                                    activeFolder = folder.name
                                },
                                onClick = {
                                    soundManager.playTapSound()
                                }
                            )
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = folder.icon, fontSize = 36.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = folder.name,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Double-tap to open",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // SPLIT-SCREEN DUAL-TRACK OVERLAY
        AnimatedVisibility(
            visible = activeFolder != null,
            enter = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(400)),
            exit = slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(400))
        ) {
            val badHabit = habits.find { it.category == "bad" }
            val goodHabit = habits.find { it.category == "good" }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                // Header navigation bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BgCard)
                        .border(1.dp, BgCardBorder)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "← Back",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            soundManager.playTapSound()
                            activeFolder = null
                        }
                    )
                    Spacer(modifier = Modifier.width(20.dp))
                    Text(
                        text = activeFolder ?: "Behavior Matrix",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Split Body (top bad track vs bottom good track weights)
                Column(modifier = Modifier.weight(1f)) {
                    // TOP PANEL: BAD TRACK RELAPSE GRID
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Color(0x06FF0055))
                            .border(1.dp, BgCardBorder)
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0x1AFF0055), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "ACTIVE ADDICTION",
                                    color = CrimsonRelapse,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = badHabit?.name ?: "Abstinence Tracking",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Red dots signify relapses. Tap previous cell to edit logs.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                        )

                        // 90 cells grids
                        DotMatrixGrid(
                            habit = badHabit,
                            onDotClick = { idx ->
                                selectedDotHabit = badHabit
                                selectedDotIndex = idx
                            }
                        )
                    }

                    // BOTTOM PANEL: GOOD TRACK CHECKINS GRID
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Color(0x0500E676))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0x1400E676), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "REPLACEMENT ROUTINE",
                                    color = EmeraldSuccess,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = goodHabit?.name ?: "Replacement Habit",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Green dots signify successful checks. Tap cell to override.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                        )

                        // 90 cells grids
                        DotMatrixGrid(
                            habit = goodHabit,
                            onDotClick = { idx ->
                                selectedDotHabit = goodHabit
                                selectedDotIndex = idx
                            }
                        )
                    }
                }
            }
        }

        // RETROACTIVE DIALOG OVERRIDES
        if (selectedDotIndex != null && selectedDotHabit != null) {
            val idx = selectedDotIndex!!
            val habit = selectedDotHabit!!
            val historyList = Json.decodeFromString<List<String>>(habit.historyJson)
            val currentStatus = historyList.getOrNull(idx) ?: "undone"

            RetroEditDialog(
                dayIndex = idx,
                currentStatus = currentStatus,
                isBadHabit = habit.category == "bad",
                onSave = { status ->
                    val newList = historyList.toMutableList()
                    newList[idx] = status
                    habit.historyJson = Json.encodeToString(newList)
                    onUpdateHabit(habit)
                    
                    selectedDotIndex = null
                    selectedDotHabit = null
                    soundManager.playSuccessSound()
                },
                onDismiss = {
                    selectedDotIndex = null
                    selectedDotHabit = null
                    soundManager.playTapSound()
                }
            )
        }
    }
}

@Composable
private fun DotMatrixGrid(
    habit: Habit?,
    onDotClick: (Int) -> Unit
) {
    if (habit == null) return
    val historyList = Json.decodeFromString<List<String>>(habit.historyJson)

    // Render a 15x6 grid = 90 days matrix
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (row in 0 until 6) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (col in 0 until 15) {
                    val idx = row * 15 + col
                    val status = historyList.getOrNull(idx) ?: "undone"
                    val dotColor = when (status) {
                        "good-done" -> EmeraldSuccess
                        "bad-relapsed" -> CrimsonRelapse
                        "skipped" -> AmberWarning
                        else -> Color(0xFF1F1F23) // Undone
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(3.dp))
                            .background(dotColor)
                            .border(
                                0.5.dp,
                                if (idx == 89) NeonBlue else Color.Transparent,
                                RoundedCornerShape(3.dp)
                            )
                            .clickable { onDotClick(idx) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RetroEditDialog(
    dayIndex: Int,
    currentStatus: String,
    isBadHabit: Boolean,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedStatus by remember { mutableStateOf(currentStatus) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Retroactive Matrix Sync",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column {
                Text(
                    text = "Sync compliance Day ${dayIndex + 1} parameters",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Render selection list
                listOf(
                    "good-done" to if (isBadHabit) "Good (Not done)" else "Completed (Good)",
                    "bad-relapsed" to if (isBadHabit) "Relapsed (Done)" else "Relapsed (Bad)",
                    "skipped" to "Skipped goal",
                    "undone" to "Reset (No Log)"
                ).forEach { (status, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedStatus = status }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = label, color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedStatus) }) {
                Text("Commit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

data class FolderData(val id: String, val name: String, val icon: String)
