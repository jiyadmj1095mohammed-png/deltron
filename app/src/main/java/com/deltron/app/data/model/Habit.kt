package com.deltron.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "habits")
@Serializable
data class Habit(
    @PrimaryKey val id: String,
    var name: String,
    var desc: String,
    var type: String, // "binary" or "metric"
    var category: String, // "good" or "bad"
    var streak: Int = 0,
    var historyJson: String = "[]", // Serialized List<String> of 90 days compliance states
    var currentProgress: Double = 0.0,
    var targetLimit: Double = 0.0,
    var unit: String = "",
    var xpRewardJson: String = "{}", // e.g., {"Discipline":2}
    var xpPenaltyJson: String = "{}",
    var pointsPenalty: Int = 15
)
