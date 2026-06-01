package com.deltron.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.deltron.app.data.database.AppDatabase
import com.deltron.app.data.model.Habit
import com.deltron.app.data.model.UserProfile
import com.deltron.app.data.repository.HabitRepository
import com.deltron.app.ui.analytics.AnalyticsScreen
import com.deltron.app.ui.auth.AuthScreen
import com.deltron.app.ui.dashboard.DashboardScreen
import com.deltron.app.ui.folders.ProgressFoldersScreen
import com.deltron.app.ui.market.MarketScreen
import com.deltron.app.ui.onboarding.OnboardingScreen
import com.deltron.app.ui.settings.SettingsScreen
import com.deltron.app.ui.splash.SplashScreen
import com.deltron.app.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db         = AppDatabase.getDatabase(this)
        val repository = HabitRepository(db.habitDao())
        val sound      = SoundManager()

        setContent {
            DeltronTheme {
                DeltronApp(repository = repository, soundManager = sound)
            }
        }
    }
}

// ─── Route enumeration ───────────────────────────────────────────────────────
private enum class Route { SPLASH, AUTH, ONBOARDING, APP }
private enum class Tab   { HOME, PROGRESS, ANALYTICS, MARKET, SETTINGS }

// ─── Root composable ─────────────────────────────────────────────────────────
@Composable
fun DeltronApp(repository: HabitRepository, soundManager: SoundManager) {
    val scope   = rememberCoroutineScope()
    var route   by remember { mutableStateOf(Route.SPLASH) }
    var tab     by remember { mutableStateOf(Tab.HOME) }

    // App-wide state
    var userProfile     by remember { mutableStateOf<UserProfile?>(null) }
    var habits          by remember { mutableStateOf<List<Habit>>(emptyList()) }
    var points          by remember { mutableStateOf(120) }
    var gems            by remember { mutableStateOf(15) }
    var streakTokens    by remember { mutableStateOf(2) }
    var claimedMilestone by remember { mutableStateOf(false) }
    var syncState       by remember { mutableStateOf("idle") }

    val attributes: Map<String, Int> = mapOf(
        "Wisdom"     to 40, "Confidence" to 35,
        "Strength"   to 30, "Discipline" to 50, "Focus" to 45
    )

    // Observe DB
    LaunchedEffect(Unit) {
        repository.userProfileFlow.collectLatest { p ->
            if (p != null) {
                userProfile = p
                // Skip splash if already onboarded
                if (!p.name.isNullOrBlank() && route == Route.SPLASH) {
                    // profile already exists — route will be set once splash finishes
                }
            }
        }
    }
    LaunchedEffect(Unit) {
        repository.habitsFlow.collectLatest { list -> habits = list }
    }
    LaunchedEffect(Unit) {
        repository.syncState.collectLatest { s ->
            syncState = when (s) {
                is HabitRepository.SyncStatus.Syncing -> "syncing"
                is HabitRepository.SyncStatus.Synced  -> "synced"
                else -> "idle"
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(BgDeep)) {
        when (route) {
            Route.SPLASH -> SplashScreen(
                soundManager    = soundManager,
                onSplashFinished = {
                    route = if (userProfile != null) Route.APP else Route.AUTH
                }
            )

            Route.AUTH -> AuthScreen(
                soundManager = soundManager,
                onAuthSuccess = { route = Route.ONBOARDING }
            )

            Route.ONBOARDING -> OnboardingScreen(
                soundManager = soundManager,
                onOnboardingComplete = { profile, newHabits ->
                    scope.launch {
                        repository.clearAndInitialize(newHabits, profile)
                        userProfile = profile
                        habits      = newHabits
                        route       = Route.APP
                    }
                }
            )

            Route.APP -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // ── Persistent top header ────────────────────────────────
                    TopHeader(
                        userName = userProfile?.name ?: "Seeker",
                        points   = points,
                        gems     = gems
                    )

                    // ── Main content area ────────────────────────────────────
                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = tab,
                            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                            label = "tab_transition"
                        ) { currentTab ->
                            when (currentTab) {
                                Tab.HOME -> DashboardScreen(
                                    userProfile    = userProfile ?: UserProfile(),
                                    habits         = habits,
                                    soundManager   = soundManager,
                                    points         = points,
                                    gems           = gems,
                                    onUpdatePoints = { points = it },
                                    onUpdateGems   = { gems   = it },
                                    onUpdateHabit  = { updated ->
                                        scope.launch { repository.saveHabit(updated) }
                                        habits = habits.map { if (it.id == updated.id) updated else it }
                                    },
                                    onFabClick = { /* future: add habit flow */ }
                                )

                                Tab.PROGRESS -> ProgressFoldersScreen(
                                    habits       = habits,
                                    soundManager = soundManager,
                                    onUpdateHabit = { updated ->
                                        scope.launch { repository.saveHabit(updated) }
                                        habits = habits.map { if (it.id == updated.id) updated else it }
                                    }
                                )

                                Tab.ANALYTICS -> AnalyticsScreen(
                                    userProfile = userProfile,
                                    attributes  = attributes
                                )

                                Tab.MARKET -> MarketScreen(
                                    soundManager     = soundManager,
                                    points           = points,
                                    gems             = gems,
                                    streakTokens     = streakTokens,
                                    claimedMilestone = claimedMilestone,
                                    badHabitStreak   = habits.find { it.category == "bad" }?.streak ?: 0,
                                    onBuyStreakToken  = {
                                        points       -= 50
                                        streakTokens += 1
                                    },
                                    onClaimMilestone = {
                                        claimedMilestone = true
                                        gems += 10
                                    },
                                    onBuyGems = { g -> gems += g }
                                )

                                Tab.SETTINGS -> SettingsScreen(
                                    userProfile  = userProfile,
                                    soundManager = soundManager,
                                    syncState    = syncState,
                                    onSaveProfile = { newName ->
                                        userProfile = userProfile?.copy(name = newName)
                                        scope.launch {
                                            userProfile?.let { repository.saveUserProfile(it) }
                                        }
                                    },
                                    onToggleCloud = { cloud ->
                                        userProfile = userProfile?.copy(storageMode = if (cloud) "cloud" else "local")
                                        scope.launch {
                                            userProfile?.let { repository.saveUserProfile(it) }
                                            if (cloud) repository.triggerFirestoreSync()
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // ── Bottom navigation bar ────────────────────────────────
                    BottomNav(current = tab, onSelect = { soundManager.playTapSound(); tab = it })
                }
            }
        }
    }
}

// ─── Top Header ──────────────────────────────────────────────────────────────
@Composable
private fun TopHeader(userName: String, points: Int, gems: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgSurface)
            .border(width = 0.5.dp, color = BgCardBorder)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text       = "DELTRON",
            color      = LimeGreen,
            fontSize   = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 3.sp
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CurrencyChip(icon = "⚡", value = "$points AP", color = LimeGreen)
            CurrencyChip(icon = "💎", value = "$gems",      color = Purple)
        }
    }
}

@Composable
private fun CurrencyChip(icon: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(BgCard)
            .border(1.dp, BgCardBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = icon, fontSize = 12.sp)
        Text(text = value, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

// ─── Bottom Navigation Bar ───────────────────────────────────────────────────
@Composable
private fun BottomNav(current: Tab, onSelect: (Tab) -> Unit) {
    val items = listOf(
        Triple(Tab.HOME,      "🏠", "Home"),
        Triple(Tab.PROGRESS,  "📁", "Progress"),
        Triple(Tab.ANALYTICS, "📊", "Analytics"),
        Triple(Tab.MARKET,    "💎", "Market"),
        Triple(Tab.SETTINGS,  "⚙️", "Settings")
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgSurface)
            .border(width = 0.5.dp, color = BgCardBorder)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        items.forEach { (tab, icon, label) ->
            val isActive = current == tab
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(tab) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Active indicator dot
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(LimeGreen, RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(text = icon, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text       = label,
                    color      = if (isActive) LimeGreen else TextDim,
                    fontSize   = 10.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
