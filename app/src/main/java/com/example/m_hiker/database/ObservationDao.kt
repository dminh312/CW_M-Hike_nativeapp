package com.example.m_hiker.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.m_hiker.model.Observation

@Dao
interface ObservationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(observation: Observation): Long

    @Update
    suspend fun update(observation: Observation)

    @Delete
    suspend fun delete(observation: Observation)

    @Query("SELECT * FROM observations WHERE hikeId = :hikeId ORDER BY time DESC")
    suspend fun getObservationsForHike(hikeId: Long): List<Observation>

    @Query("SELECT * FROM observations WHERE id = :observationId")
    suspend fun getObservationById(observationId: Long): Observation?
}