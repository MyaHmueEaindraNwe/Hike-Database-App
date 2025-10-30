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

    @Query("SELECT * FROM hikes WHERE name LIKE '%' || :searchQuery || '%' ORDER BY name ASC")
    fun searchHikesByName(searchQuery: String): LiveData<List<Hike>>

    // Advanced search with multiple criteria
    @Query("SELECT * FROM hikes WHERE " +
            "(:name IS NULL OR name LIKE '%' || :name || '%') AND " +
            "(:location IS NULL OR location LIKE '%' || :location || '%') AND " +
            "(:minLength IS NULL OR length >= :minLength) AND " +
            "(:maxLength IS NULL OR length <= :maxLength) AND " +
            "(:date IS NULL OR date = :date) " +
            "ORDER BY name ASC")
    fun searchHikesAdvanced(
        name: String?,
        location: String?,
        minLength: Float?,
        maxLength: Float?,
        date: String?
    ): LiveData<List<Hike>>

}