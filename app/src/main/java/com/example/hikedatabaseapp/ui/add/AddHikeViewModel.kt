package com.example.hikedatabaseapp.ui.add


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.hikedatabaseapp.dat.Hike
import com.example.hikedatabaseapp.dat.HikeDao
import com.example.hikedatabaseapp.dat.HikeDatabase


import kotlinx.coroutines.launch

class AddHikeViewModel(application: Application) : AndroidViewModel(application) {

    private val hikeDao: HikeDao
    private val _saveSuccess = MutableLiveData<Boolean>()
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _hike = MutableLiveData<Hike?>()
    val hike: LiveData<Hike?> = _hike

    init {
        val database = HikeDatabase.getDatabase(application)
        hikeDao = database.hikeDao()
    }

    fun saveHike(hike: Hike) {
        viewModelScope.launch {
            try {
                hikeDao.insertHike(hike)
                _saveSuccess.postValue(true)
            } catch (e: Exception) {
                _errorMessage.postValue("Error saving hike: ${e.message}")
            }
        }
    }

    fun updateHike(hike: Hike) {
        viewModelScope.launch {
            try {
                hikeDao.updateHike(hike)
                _saveSuccess.postValue(true)
            } catch (e: Exception) {
                _errorMessage.postValue("Error updating hike: ${e.message}")
            }
        }
    }

    fun loadHike(hikeId: Long) {
        viewModelScope.launch {
            _hike.postValue(hikeDao.getHikeById(hikeId))
        }
    }
}