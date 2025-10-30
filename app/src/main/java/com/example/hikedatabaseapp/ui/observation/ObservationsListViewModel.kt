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

class ObservationsListViewModel(application: Application) : AndroidViewModel(application) {

    private val hikeDao: HikeDao
    private val _observations = MutableLiveData<List<Observation>>()
    val observations: LiveData<List<Observation>> = _observations

    private val _deleteSuccess = MutableLiveData<Boolean>()
    val deleteSuccess: LiveData<Boolean> = _deleteSuccess

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    init {
        val database = HikeDatabase.getDatabase(application)
        hikeDao = database.hikeDao()
    }

    fun loadObservations(hikeId: Long) {
        viewModelScope.launch {
            hikeDao.getObservationsForHike(hikeId).observeForever { observations ->
                _observations.postValue(observations)
            }
        }
    }

    fun deleteObservation(observation: Observation) {
        viewModelScope.launch {
            try {
                hikeDao.deleteObservation(observation)
                _deleteSuccess.postValue(true)
            } catch (e: Exception) {
                _errorMessage.postValue("Error deleting observation: ${e.message}")
            }
        }
    }
}