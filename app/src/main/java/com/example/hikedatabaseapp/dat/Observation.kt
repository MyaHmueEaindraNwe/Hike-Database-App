package com.example.hikedatabaseapp.dat

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "observations")
data class Observation(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val hikeId: Long,
    val observation: String,
    val timeOfObservation: String, // Format: "dd/MM/yyyy HH:mm"
    val additionalComments: String = ""
)