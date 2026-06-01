package com.deltron.app.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deltron.app.audio.SoundManager
import com.deltron.app.data.model.Habit
import com.deltron.app.data.model.UserProfile
import com.deltron.app.ui.theme.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    soundManager: SoundManager,
    onOnboardingComplete: (UserProfile, List<Habit>) -> Unit
) {
    var step by remember { mutableStateOf(1) }
    val totalSteps = 4

    // Parameter Inputs
    var name by remember { mutableStateOf("Aura Seeker") }
    var selectedAge by remember { mutableStateOf("18-24") }
    var selectedGender by remember { mutableStateOf("Male") }
    var selectedQol by remember { mutableStateOf("lowest") }

    val selectedFocus = remember { mutableStateListOf("Discipline", "Mental") }
    val selectedFriction = remember { mutableStateListOf("Procrastination", "LowEnergy") }
    val selectedAddictions = remember { mutableStateListOf("Smoking") }
    var selectedChallenge by remember { mutableStateOf("steady") }
    var antiIdentity by remember { mutableStateOf("") }

    val signaturePoints = remember { mutableStateListOf<Offset>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp)
    ) {
        // Step header progress bar
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "AI CHARACTER GENESIS",
                color = CyberAmethyst,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Compose progress line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(BgCardBorder, RoundedCornerShape(2.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(step.toFloat() / totalSteps)
                        .fillMaxHeight()
                        .background(
                            Brush.linearGradient(listOf(NeonBlue, CyberAmethyst)),
                            RoundedCornerShape(2.dp)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Step Pager card
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(BgCard)
                .border(1.dp, BgCardBorder, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            when (step) {
                1 -> DemographicsStep(
                    name = name,
                    onNameChange = { name = it },
                    selectedAge = selectedAge,
                    onAgeChange = { selectedAge = it },
                    selectedGender = selectedGender,
                    onGenderChange = { selectedGender = it },
                    selectedQol = selectedQol,
                    onQolChange = { selectedQol = it },
                    soundManager = soundManager
                )
                2 -> FocusStep(
                    selectedFocus = selectedFocus,
                    selectedFriction = selectedFriction,
                    soundManager = soundManager
                )
                3 -> AddictionStep(
                    selectedAddictions = selectedAddictions,
                    selectedChallenge = selectedChallenge,
                    onChallengeChange = { selectedChallenge = it },
                    antiIdentity = antiIdentity,
                    onAntiIdentityChange = { antiIdentity = it },
                    soundManager = soundManager
                )
                4 -> VowStep(
                    name = name,
                    selectedAddictions = selectedAddictions,
                    signaturePoints = signaturePoints,
                    soundManager = soundManager
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (step > 1) {
                Button(
                    onClick = {
                        soundManager.playTapSound()
                        step--
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    border = ButtonDefaults.outlinedButtonBorder,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Text(text = "Back", color = TextSecondary)
                }
            }

            Button(
                onClick = {
                    if (step < totalSteps) {
                        soundManager.playTapSound()
                        step++
                    } else {
                        // Submit checks signature exists
                        if (signaturePoints.size < 3) {
                            soundManager.playFailSound()
                            return@Button
                        }
                        
                        // Calculation metrics
                        val finalProfile = UserProfile(
                            name = name,
                            age = selectedAge,
                            gender = selectedGender,
                            qol = selectedQol,
                            focusQuadrantsJson = Json.encodeToString(selectedFocus.toList()),
                            frictionPointsJson = Json.encodeToString(selectedFriction.toList()),
                            addictionsJson = Json.encodeToString(selectedAddictions.toList()),
                            challengeThreshold = selectedChallenge,
                            antiIdentity = antiIdentity,
                            vowSignatureCoordinatesJson = Json.encodeToString(signaturePoints.map { "${it.x},${it.y}" }),
                            storageMode = "local"
                        )

                        val calculatedHabits = mutableListOf<Habit>()
                        selectedAddictions.forEach { addiction ->
                            calculatedHabits.add(
                                Habit(
                                    id = addiction,
                                    name = "$addiction Abstinence",
                                    desc = "Eradicate active dependency on $addiction.",
                                    type = "binary",
                                    category = "bad",
                                    streak = 0,
                                    historyJson = Json.encodeToString(Array(90) { "undone" }.toList()),
                                    currentProgress = 0.0,
                                    targetLimit = 0.0,
                                    pointsPenalty = 20
                                )
                            )
                        }

                        calculatedHabits.add(
                            Habit(
                                id = "Hydration",
                                name = "Hydrate Level routine",
                                desc = "Maintains biological hydration metrics. Press and hold to level volume.",
                                type = "metric",
                                category = "good",
                                streak = 0,
                                historyJson = Json.encodeToString(Array(90) { "undone" }.toList()),
                                currentProgress = 0.0,
                                targetLimit = if (selectedChallenge == "max") 5.0 else 3.5,
                                unit = "L"
                            )
                        )

                        soundManager.playSuccessSound()
                        onOnboardingComplete(finalProfile, calculatedHabits)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .background(
                        Brush.linearGradient(listOf(NeonBlue, CyberAmethyst)),
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Text(
                    text = if (step == totalSteps) "Cement Vow" else "Continue",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DemographicsStep(
    name: String,
    onNameChange: (String) -> Unit,
    selectedAge: String,
    onAgeChange: (String) -> Unit,
    selectedGender: String,
    onGenderChange: (String) -> Unit,
    selectedQol: String,
    onQolChange: (String) -> Unit,
    soundManager: SoundManager
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(text = "Neural Parameters", style = Typography.titleMedium, color = Color.White)
        Text(
            text = "Establish baseline physiological parameters to map custom habits.",
            color = TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        Text(text = "VESSEL NAME", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color(0x0DFFFFFF),
                unfocusedContainerColor = Color(0x08FFFFFF),
                focusedBorderColor = CyberAmethyst,
                unfocusedBorderColor = BgCardBorder
            ),
            shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "AGE BRACKET", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("18-24", "25-34", "35+", "13-17").forEach { age ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedAge == age) Color(0x1400F0FF) else Color(0x05FFFFFF))
                        .border(
                            1.dp,
                            if (selectedAge == age) NeonBlue else BgCardBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            soundManager.playTapSound()
                            onAgeChange(age)
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = age,
                        color = if (selectedAge == age) NeonBlue else Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "BIOLOGICAL GENDER", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Male", "Female", "Non-Binary").forEach { gender ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedGender == gender) Color(0x1400F0FF) else Color(0x05FFFFFF))
                        .border(
                            1.dp,
                            if (selectedGender == gender) NeonBlue else BgCardBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            soundManager.playTapSound()
                            onGenderChange(gender)
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = gender,
                        color = if (selectedGender == gender) NeonBlue else Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "QUALITY OF LIFE RANKING", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "lowest" to "Lowest / Need Help",
                "struggling" to "Struggling",
                "stable" to "Stable Growth",
                "satisfied" to "Fully Satisfied"
            ).forEach { (valKey, label) ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedQol == valKey) Color(0x1400F0FF) else Color(0x05FFFFFF))
                        .border(
                            1.dp,
                            if (selectedQol == valKey) NeonBlue else BgCardBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            soundManager.playTapSound()
                            onQolChange(valKey)
                        }
                        .padding(16.dp)
                ) {
                    Text(
                        text = label,
                        color = if (selectedQol == valKey) NeonBlue else Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FocusStep(
    selectedFocus: MutableList<String>,
    selectedFriction: MutableList<String>,
    soundManager: SoundManager
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(text = "Target Quadrants", style = Typography.titleMedium, color = Color.White)
        Text(
            text = "Identify behavior areas to modify. Select your focus zones and active friction areas.",
            color = TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        Text(text = "FOCUS QUADRANTS (MULTI-SELECT)", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Discipline", "Mental", "Fitness", "Career", "Social").forEach { area ->
                val isSelected = selectedFocus.contains(area)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) Color(0x14BD00FF) else Color(0x02FFFFFF))
                        .border(
                            1.dp,
                            if (isSelected) CyberAmethyst else BgCardBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            soundManager.playTapSound()
                            if (isSelected) selectedFocus.remove(area) else selectedFocus.add(area)
                        }
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .border(1.dp, TextDim, RoundedCornerShape(4.dp))
                                .background(if (isSelected) CyberAmethyst else Color.Transparent, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Text(text = "✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = area, color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "PRIMARY FRICTION POINTS", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Procrastination" to "Procrastination",
                "LowEnergy" to "Low Energy",
                "SleepSchedule" to "Disorganized Sleep",
                "Distraction" to "Device Distractions"
            ).forEach { (key, label) ->
                val isSelected = selectedFriction.contains(key)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) Color(0x14BD00FF) else Color(0x02FFFFFF))
                        .border(
                            1.dp,
                            if (isSelected) CyberAmethyst else BgCardBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            soundManager.playTapSound()
                            if (isSelected) selectedFriction.remove(key) else selectedFriction.add(key)
                        }
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .border(1.dp, TextDim, RoundedCornerShape(4.dp))
                                .background(if (isSelected) CyberAmethyst else Color.Transparent, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Text(text = "✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = label, color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddictionStep(
    selectedAddictions: MutableList<String>,
    selectedChallenge: String,
    onChallengeChange: (String) -> Unit,
    antiIdentity: String,
    onAntiIdentityChange: (String) -> Unit,
    soundManager: SoundManager
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(text = "The Shadow Self", style = Typography.titleMedium, color = Color.White)
        Text(
            text = "Identify bad habits or addictions to eradicate. Formulate your Anti-Identity blueprint.",
            color = TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        Text(text = "ACTIVE ADDICTIONS", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Smoking" to "Smoking / Vaping",
                "Alcohol" to "Alcohol",
                "VideoGames" to "Video Games",
                "JunkFood" to "Junk Food"
            ).forEach { (key, label) ->
                val isSelected = selectedAddictions.contains(key)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) Color(0x14BD00FF) else Color(0x02FFFFFF))
                        .border(
                            1.dp,
                            if (isSelected) CyberAmethyst else BgCardBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            soundManager.playTapSound()
                            if (isSelected) selectedAddictions.remove(key) else selectedAddictions.add(key)
                        }
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .border(1.dp, TextDim, RoundedCornerShape(4.dp))
                                .background(if (isSelected) CyberAmethyst else Color.Transparent, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Text(text = "✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = label, color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "CHALLENGE THRESHOLD", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("gentle" to "Gentle Steps", "steady" to "Steady Growth", "max" to "Maximum Challenge").forEach { (key, label) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedChallenge == key) Color(0x1400F0FF) else Color(0x05FFFFFF))
                        .border(
                            1.dp,
                            if (selectedChallenge == key) NeonBlue else BgCardBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            soundManager.playTapSound()
                            onChallengeChange(key)
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selectedChallenge == key) NeonBlue else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "MANDATORY: ANTI-IDENTITY MAPPING", color = CrimsonRelapse, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .border(1.dp, CrimsonRelapse, RoundedCornerShape(12.dp))
                .background(Color(0x0DFF0055))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = "Explicitly write out the exact persona you refuse to become. Negative projection is used as behavior fuels.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                OutlinedTextField(
                    value = antiIdentity,
                    onValueChange = onAntiIdentityChange,
                    placeholder = { Text(text = "I refuse to become a lethargic, weak-willed slave...", color = TextDim, fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .padding(top = 10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    ),
                    textStyle = TextStyle(fontSize = 14.sp)
                )
            }
        }
    }
}

@Composable
private fun VowStep(
    name: String,
    selectedAddictions: List<String>,
    signaturePoints: MutableList<Offset>,
    soundManager: SoundManager
) {
    val addictionsStr = if (selectedAddictions.isNotEmpty()) selectedAddictions.joinToString(", ") else "physical vices"

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(text = "Cement The Vow", style = Typography.titleMedium, color = Color.White)
        Text(
            text = "The 90-day behavioral cycle binds today. Review your contract and seal it with your digital signature.",
            color = TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        // Contract box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF050507))
                .border(1.dp, BgCardBorder, RoundedCornerShape(12.dp))
                .padding(14.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Column {
                Text(
                    text = "COGNITIVE BEHAVIOR CONTRACT",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "I, ${name.toUpperCase()}, hereby swear a solemn vow to wage absolute war against my Shadow Self, explicitly my addiction to ${addictionsStr}. For the next 90 days, I commit to rebuilding my Wisdom, Strength, Discipline, Confidence, and Focus. If I relapse, I will bear the heavy penalty of NEGATIVE AURA. I acknowledge that true behavioral transformation is built on compounding choices. This commitment binds my future self.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dynamic Label Status
        val isSigned = signaturePoints.size >= 3
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSigned) Color(0x0D00E676) else Color(0x0Dbd00ff))
                .border(1.dp, if (isSigned) EmeraldSuccess else CyberAmethyst, RoundedCornerShape(8.dp))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isSigned) "✓ Vow Signature Validated & Secured" else "Draw signature in the box to enable dashboard progression",
                color = if (isSigned) EmeraldSuccess else CyberAmethyst,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Signature Canvas Pad
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF050507))
                .border(1.dp, BgCardBorder, RoundedCornerShape(12.dp))
        ) {
            // Touch canvas signature listener
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                signaturePoints.add(offset)
                                soundManager.playTickSound()
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                signaturePoints.add(change.position)
                                if (signaturePoints.size % 8 == 0) {
                                    soundManager.playTickSound()
                                }
                            }
                        )
                    }
            ) {
                if (signaturePoints.size >= 2) {
                    for (i in 0 until signaturePoints.size - 1) {
                        drawLine(
                            color = NeonBlue,
                            start = signaturePoints[i],
                            end = signaturePoints[i + 1],
                            strokeWidth = 6f
                        )
                    }
                }
            }

            // Clear button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xCC000000))
                    .border(1.dp, TextDim, RoundedCornerShape(6.dp))
                    .clickable {
                        soundManager.playTapSound()
                        signaturePoints.clear()
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(text = "Clear Canvas", color = TextSecondary, fontSize = 11.sp)
            }
        }
    }
}
