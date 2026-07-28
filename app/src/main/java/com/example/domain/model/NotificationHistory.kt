package com.example.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notification_history")
data class NotificationHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val locationId: Long,
    val locationName: String,
    val apparentTemperature: Double,
    val temperature: Double,
    val humidity: Int,
    val windSpeed: Double,
    val riskLevel: Int, // 0: Normal, 1: Caution, 2: Warning, 3: Dangerous, 4: Very Dangerous
    val message: String,
    val notifiedAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
