package com.example.data.local

import androidx.room.*
import com.example.domain.model.LocationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    @Query("SELECT * FROM locations ORDER BY isDefault DESC, isFavorite DESC, createdAt DESC")
    fun getAllLocations(): Flow<List<LocationEntity>>

    @Query("SELECT * FROM locations WHERE id = :id")
    suspend fun getLocationById(id: Long): LocationEntity?
    
    @Query("SELECT * FROM locations WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultLocation(): LocationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: LocationEntity): Long

    @Update
    suspend fun updateLocation(location: LocationEntity)

    @Delete
    suspend fun deleteLocation(location: LocationEntity)
    
    @Query("UPDATE locations SET isDefault = 0")
    suspend fun clearDefaultLocations()
    
    @Transaction
    suspend fun setDefaultLocation(id: Long) {
        clearDefaultLocations()
        val loc = getLocationById(id)
        if (loc != null) {
            updateLocation(loc.copy(isDefault = true))
        }
    }
}
