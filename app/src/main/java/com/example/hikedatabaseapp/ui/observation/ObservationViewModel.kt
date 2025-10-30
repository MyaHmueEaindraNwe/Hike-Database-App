package com.example.hikedatabaseapp.ui.observation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.hikedatabaseapp.dat.HikeDao
import com.example.hikedatabaseapp.dat.HikeDatabase
import com.example.hikedatabaseapp.dat.Observation
import kotlinx.coroutines.launch

class ObservationViewModel(application: Application) : AndroidViewModel(application) {

    private val hikeDao: HikeDao
    private val _saveSuccess = MutableLiveData<Boolean>()
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _observation = MutableLiveData<Observation?>()
    val observation: LiveData<Observation?> = _observation

    init {
        val database = HikeDatabase.getDatabase(application)
        hikeDao = database.hikeDao()
    }

    fun saveObservation(observation: Observation) {
        viewModelScope.launch {
            try {
                hikeDao.insertObservation(observation)
                _saveSuccess.postValue(true)
            } catch (e: Exception) {
                _errorMessage.postValue("Error saving observation: ${e.message}")
            }
        }
    }

    fun updateObservation(observation: Observation) {
        viewModelScope.launch {
            try {
                hikeDao.updateObservation(observation)
                _saveSuccess.postValue(true)
            } catch (e: Exception) {
                _errorMessage.postValue("Error updating observation: ${e.message}")
            }
        }
    }

    fun deleteObservation(observation: Observation) {
        viewModelScope.launch {
            try {
                hikeDao.deleteObservation(observation)
                _saveSuccess.postValue(true)
            } catch (e: Exception) {
                _errorMessage.postValue("Error deleting observation: ${e.message}")
            }
        }
    }

    fun loadObservation(observationId: Long) {
        viewModelScope.launch {
            _observation.postValue(hikeDao.getObservationById(observationId))
        }
    }
}