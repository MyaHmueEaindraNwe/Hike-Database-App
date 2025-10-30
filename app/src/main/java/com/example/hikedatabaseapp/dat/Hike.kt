package com.example.hikedatabaseapp.dat

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hikes")
data class Hike(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val location: String,
    val date: String,
    val parkingAvailable: Boolean,
    val length: Float,
    val difficulty: String,
    val description: String = "",
    val weather: String = "",
    val photoPath: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val elevation: Float = 0f,
    val estimatedTime: Int = 0,
    var isFavorite: Boolean = false,
    val rating: Float = 0f,
    val trailType: String = ""
)