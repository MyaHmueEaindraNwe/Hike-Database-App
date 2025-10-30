package com.example.hikedatabaseapp.dat

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface HikeDao {
    @Insert
    suspend fun insertHike(hike: Hike): Long

    @Update
    suspend fun updateHike(hike: Hike)

    @Delete
    suspend fun deleteHike(hike: Hike)

    @Query("SELECT * FROM hikes ORDER BY date DESC")
    fun getAllHikes(): LiveData<List<Hike>>

    @Query("SELECT * FROM hikes WHERE id = :id")
    suspend fun getHikeById(id: Long): Hike?

    @Query("SELECT * FROM hikes WHERE isFavorite = 1 ORDER BY date DESC")
    fun getFavoriteHikes(): LiveData<List<Hike>>

    @Query("SELECT * FROM hikes WHERE difficulty = :difficulty ORDER BY date DESC")
    fun getHikesByDifficulty(difficulty: String): LiveData<List<Hike>>

    @Query("SELECT * FROM hikes WHERE weather = :weather ORDER BY date DESC")
    fun getHikesByWeather(weather: String): LiveData<List<Hike>>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insert(hike: Hike)

    @Query("DELETE FROM hikes")
    suspend fun deleteAllHikes()

    // Observation methods
    @Insert
    suspend fun insertObservation(observation: Observation): Long

    @Update
    suspend fun updateObservation(observation: Observation)

    @Delete
    suspend fun deleteObservation(observation: Observation)

    @Query("SELECT * FROM observations WHERE hikeId = :hikeId ORDER BY timeOfObservation DESC")
    fun getObservationsForHike(hikeId: Long): LiveData<List<Observation>>

    @Query("SELECT * FROM observations WHERE id = :id")
    suspend fun getObservationById(id: Long): Observation?

}