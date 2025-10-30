package com.example.hikedatabaseapp.ui.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.hikedatabaseapp.dat.Hike
import com.example.hikedatabaseapp.dat.HikeDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HikeListViewModel(application: Application) : AndroidViewModel(application) {

    private val hikeDao = HikeDatabase.getDatabase(application).hikeDao()
    val hikes: LiveData<List<Hike>> = hikeDao.getAllHikes()

    fun deleteAllHikes() {
        viewModelScope.launch(Dispatchers.IO) {
            hikeDao.deleteAllHikes()
        }
    }
    fun toggleFavorite(hike: Hike) {
        viewModelScope.launch {
            val updatedHike = hike.copy(isFavorite = !hike.isFavorite)
            hikeDao.updateHike(updatedHike)
        }
    }

    fun deleteHike(hike: Hike) = viewModelScope.launch {
        hikeDao.deleteHike(hike)
    }

    fun updateHike(hike: Hike) = viewModelScope.launch {
        hikeDao.updateHike(hike)
    }
}
