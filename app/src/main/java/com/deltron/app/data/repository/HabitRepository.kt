package com.deltron.app.data.repository

import com.deltron.app.data.database.HabitDao
import com.deltron.app.data.model.Habit
import com.deltron.app.data.model.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class HabitRepository(private val habitDao: HabitDao) {

    val userProfileFlow: Flow<UserProfile?> = habitDao.getUserProfileFlow()
    val habitsFlow: Flow<List<Habit>> = habitDao.getAllHabitsFlow()

    // Firestore Network Sync Simulator Toggles
    private val _syncState = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncState: StateFlow<SyncStatus> = _syncState

    sealed interface SyncStatus {
        object Idle : SyncStatus
        object Syncing : SyncStatus
        object Synced : SyncStatus
        data class Error(val msg: String) : SyncStatus
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        habitDao.saveUserProfile(profile)
        if (profile.storageMode == "cloud") {
            triggerFirestoreSync()
        }
    }

    suspend fun saveHabit(habit: Habit) {
        habitDao.saveHabit(habit)
        val profile = habitDao.getUserProfile()
        if (profile?.storageMode == "cloud") {
            triggerFirestoreSync()
        }
    }

    suspend fun clearAndInitialize(habits: List<Habit>, profile: UserProfile) {
        habitDao.clearAllHabits()
        habitDao.insertHabits(habits)
        habitDao.saveUserProfile(profile)
    }

    suspend fun triggerFirestoreSync() {
        _syncState.value = SyncStatus.Syncing
        try {
            // Simulate network latency (2 seconds)
            delay(2000)
            _syncState.value = SyncStatus.Synced
        } catch (e: Exception) {
            _syncState.value = SyncStatus.Error(e.message ?: "Failed network backup sync.")
        }
    }

    fun resetSyncState() {
        _syncState.value = SyncStatus.Idle
    }
}
