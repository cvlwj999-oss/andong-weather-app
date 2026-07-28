package com.example.data.local

import androidx.room.*
import com.example.domain.model.NotificationHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationHistoryDao {
    @Query("SELECT * FROM notification_history ORDER BY notifiedAt DESC")
    fun getAllHistory(): Flow<List<NotificationHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: NotificationHistory)

    @Delete
    suspend fun deleteHistory(history: NotificationHistory)

    @Query("DELETE FROM notification_history")
    suspend fun clearAllHistory()
}
