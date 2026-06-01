package com.deltron.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "user_profiles")
@Serializable
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    var name: String = "Aura Seeker",
    var age: String = "18-24",
    var gender: String = "Male",
    var qol: String = "lowest",
    var focusQuadrantsJson: String = "[]", // Serialized List<String>
    var frictionPointsJson: String = "[]",  // Serialized List<String>
    var addictionsJson: String = "[]",      // Serialized List<String>
    var challengeThreshold: String = "steady",
    var antiIdentity: String = "",
    var vowSignatureCoordinatesJson: String = "[]", // Serialized drawing points
    var storageMode: String = "local", // "local" or "cloud"
    val email: String = "aura.seeker@firebase.net"
)
