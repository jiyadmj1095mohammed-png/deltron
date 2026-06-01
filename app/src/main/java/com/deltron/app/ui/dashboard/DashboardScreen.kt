package com.deltron.app.ui.dashboard

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deltron.app.audio.SoundManager
import com.deltron.app.data.model.Habit
import com.deltron.app.data.model.UserProfile
import com.deltron.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DashboardScreen(
    userProfile: UserProfile,
    habits: List<Habit>,
    soundManager: SoundManager,
    points: Int,
    gems: Int,
    onUpdatePoints: (Int) -> Unit,
    onUpdateGems: (Int) -> Unit,
    onUpdateHabit: (Habit) -> Unit,
    onFabClick: () -> Unit
) {
    var showWaterDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showCaloriesDialog by remember { mutableStateOf(false) }

    var waterValue by remember { mutableStateOf(2.5f) }
    var waterTarget by remember { mutableStateOf(3.5f) }

    var sleepValue by remember { mutableStateOf(7.2f) }
    var sleepTarget by remember { mutableStateOf(8.0f) }

    var caloriesValue by remember { mutableStateOf(1850) }
    var caloriesTarget by remember { mutableStateOf(2400) }

    // Active Gesture Overlays
    var activeUndoHabit by remember { mutableStateOf<Habit?>(null) }
    var activeLevelerHabit by remember { mutableStateOf<Habit?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp)
        ) {
            // FIXED CORE BIOLOGICAL METRICS
            item {
                Text(
                    text = "BIOLOGICAL METRICS",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // WATER METRIC
                    Card(
                        onClick = {
                            soundManager.playTapSound()
                            showWaterDialog = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BgCard),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BgCardBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "💧", fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${String.format("%.1f", waterValue)} L",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Target: ${String.format("%.1f", waterTarget)}L",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "WATER",
                                color = NeonBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }

                    // SLEEP METRIC
                    Card(
                        onClick = {
                            soundManager.playTapSound()
                            showSleepDialog = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BgCard),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BgCardBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "🌙", fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${String.format("%.1f", sleepValue)} h",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Target: ${String.format("%.1f", sleepTarget)}h",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "SLEEP",
                                color = CyberAmethyst,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }

                    // CALORIES METRIC
                    Card(
                        onClick = {
                            soundManager.playTapSound()
                            showCaloriesDialog = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BgCard),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BgCardBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "🔥", fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "$caloriesValue kcal",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Target: ${caloriesTarget}k",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "CALORIE",
                                color = EmeraldSuccess,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }

            // DYNAMIC ROUTINES
            item {
                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = "DYNAMIC ROUTINES",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (habits.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No routines active. Tap the FAB to inject AI recommendations.",
                            color = TextDim,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(habits) { habit ->
                    HabitListItem(
                        habit = habit,
                        soundManager = soundManager,
                        onDoubleTap = {
                            // Tap completed/relapsed binary routine
                            val historyList = Json.decodeFromString<List<String>>(habit.historyJson).toMutableList()
                            val todayStatus = historyList.lastOrNull()

                            if (todayStatus == "undone") {
                                if (habit.category == "good") {
                                    historyList[historyList.size - 1] = "good-done"
                                    habit.historyJson = Json.encodeToString(historyList)
                                    habit.streak += 1
                                    onUpdatePoints(points + 15)
                                    soundManager.playSuccessSound()
                                } else {
                                    historyList[historyList.size - 1] = "bad-relapsed"
                                    habit.historyJson = Json.encodeToString(historyList)
                                    habit.streak = 0
                                    onUpdatePoints(points - habit.pointsPenalty)
                                    soundManager.playFailSound()
                                }
                                onUpdateHabit(habit)
                            }
                        },
                        onLongPress = {
                            val historyList = Json.decodeFromString<List<String>>(habit.historyJson)
                            val todayStatus = historyList.lastOrNull()
                            
                            if (habit.type == "binary" && todayStatus != "undone") {
                                // Hold completed binary habit for 5s triggers radial progress undo
                                activeUndoHabit = habit
                            } else if (habit.type == "metric") {
                                // Hold metric habit for 3s triggers Leveler vertical slider
                                activeLevelerHabit = habit
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        // FAB to add replacement selector overlay
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 90.dp, end = 24.dp)
        ) {
            FloatingActionButton(
                onClick = onFabClick,
                containerColor = Color.Transparent,
                shape = CircleShape,
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        Brush.linearGradient(listOf(NeonBlue, CyberAmethyst)),
                        CircleShape
                    )
            ) {
                Text(text = "+", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }

        // GESTURE OVERLAYS INTERFACES
        activeUndoHabit?.let { habit ->
            UndoRadialOverlay(
                soundManager = soundManager,
                onUndoComplete = {
                    val historyList = Json.decodeFromString<List<String>>(habit.historyJson).toMutableList()
                    val previousStatus = historyList.lastOrNull()
                    historyList[historyList.size - 1] = "undone"
                    habit.historyJson = Json.encodeToString(historyList)

                    if (previousStatus == "good-done") {
                        habit.streak = (habit.streak - 1).coerceAtLeast(0)
                        onUpdatePoints((points - 15).coerceAtLeast(0))
                    } else if (previousStatus == "bad-relapsed") {
                        onUpdatePoints(points + habit.pointsPenalty)
                        habit.streak = 5 // Restore defaults
                    }
                    onUpdateHabit(habit)
                    activeUndoHabit = null
                },
                onDismiss = {
                    activeUndoHabit = null
                }
            )
        }

        activeLevelerHabit?.let { habit ->
            MetricLevelerDialog(
                soundManager = soundManager,
                habitName = habit.name,
                initialVal = habit.currentProgress,
                maxVal = habit.targetLimit,
                unit = habit.unit,
                onCommit = { committed ->
                    habit.currentProgress = committed
                    val historyList = Json.decodeFromString<List<String>>(habit.historyJson).toMutableList()
                    if (committed >= habit.targetLimit) {
                        historyList[historyList.size - 1] = "good-done"
                        habit.streak += 1
                        onUpdatePoints(points + 10)
                    } else {
                        historyList[historyList.size - 1] = "undone"
                    }
                    habit.historyJson = Json.encodeToString(historyList)
                    onUpdateHabit(habit)

                    if (habit.id == "Hydration") {
                        waterValue = committed.toFloat()
                    }
                    activeLevelerHabit = null
                },
                onDismiss = {
                    activeLevelerHabit = null
                }
            )
        }

        // METRICS EDIT DIALOGS
        if (showWaterDialog) {
            MetricEditDialog(
                title = "Water Parameters",
                currentVal = waterValue,
                targetVal = waterTarget,
                onSave = { current, target ->
                    waterValue = current
                    waterTarget = target
                    showWaterDialog = false
                },
                onDismiss = { showWaterDialog = false }
            )
        }

        if (showSleepDialog) {
            MetricEditDialog(
                title = "Sleep Parameters",
                currentVal = sleepValue,
                targetVal = sleepTarget,
                onSave = { current, target ->
                    sleepValue = current
                    sleepTarget = target
                    showSleepDialog = false
                },
                onDismiss = { showSleepDialog = false }
            )
        }

        if (showCaloriesDialog) {
            MetricEditDialog(
                title = "Calorie Parameters",
                currentVal = caloriesValue.toFloat(),
                targetVal = caloriesTarget.toFloat(),
                onSave = { current, target ->
                    caloriesValue = current.toInt()
                    caloriesTarget = target.toInt()
                    showCaloriesDialog = false
                },
                onDismiss = { showCaloriesDialog = false }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HabitListItem(
    habit: Habit,
    soundManager: SoundManager,
    onDoubleTap: () -> Unit,
    onLongPress: () -> Unit
) {
    val glowColor = if (habit.category == "bad") CrimsonRelapseGlow else if (habit.type == "metric") CyberAmethystGlow else NeonBlueGlow
    val borderCol = if (habit.category == "bad") CrimsonRelapse else if (habit.type == "metric") CyberAmethyst else NeonBlue
    
    val historyList = Json.decodeFromString<List<String>>(habit.historyJson)
    val todayStatus = historyList.lastOrNull() ?: "undone"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BgCard)
            .border(1.dp, borderCol.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .combinedClickable(
                onDoubleClick = {
                    onDoubleTap()
                },
                onLongClick = {
                    soundManager.playTapSound()
                    onLongPress()
                },
                onClick = {}
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Category Emoji / Badge
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFF0F0F13), RoundedCornerShape(12.dp))
                        .border(1.dp, BgCardBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (habit.category == "bad") "💀" else if (habit.type == "metric") "📊" else "🛡️",
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = habit.name,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .background(
                                    if (habit.category == "bad") Color(0x1AFF0055) else Color(0x1400E676),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = habit.category.uppercase(),
                                color = if (habit.category == "bad") CrimsonRelapse else EmeraldSuccess,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "⚡ ${habit.streak}d streak",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Right side status values
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (habit.type == "metric") {
                    Text(
                        text = "${String.format("%.1f", habit.currentProgress)}/${String.format("%.1f", habit.targetLimit)} ${habit.unit}",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }

                // Checkin status badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (todayStatus == "good-done") Color(0x1C00E676)
                            else if (todayStatus == "bad-relapsed") Color(0x1CFF0055)
                            else Color(0x0AFFFFFF)
                        )
                        .border(
                            1.dp,
                            if (todayStatus == "good-done") EmeraldSuccess
                            else if (todayStatus == "bad-relapsed") CrimsonRelapse
                            else BgCardBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (todayStatus == "good-done") "COMPLETE" else if (todayStatus == "bad-relapsed") "RELAPSED" else "PENDING",
                        color = if (todayStatus == "good-done") EmeraldSuccess else if (todayStatus == "bad-relapsed") CrimsonRelapse else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricEditDialog(
    title: String,
    currentVal: Float,
    targetVal: Float,
    onSave: (Float, Float) -> Unit,
    onDismiss: () -> Unit
) {
    var curInput by remember { mutableStateOf(currentVal.toString()) }
    var tgtInput by remember { mutableStateOf(targetVal.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = curInput,
                    onValueChange = { curInput = it },
                    label = { Text("Current Value") }
                )
                OutlinedTextField(
                    value = tgtInput,
                    onValueChange = { tgtInput = it },
                    label = { Text("Target Limit") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cur = curInput.toFloatOrNull() ?: currentVal
                    val tgt = tgtInput.toFloatOrNull() ?: targetVal
                    onSave(cur, tgt)
                }
            ) {
                Text("Inject")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
