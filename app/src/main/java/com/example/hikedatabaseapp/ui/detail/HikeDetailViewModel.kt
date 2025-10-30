package com.example.hikedatabaseapp.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.hikedatabaseapp.dat.Hike
import com.example.hikedatabaseapp.dat.HikeDao
import com.example.hikedatabaseapp.dat.HikeDatabase
import kotlinx.coroutines.launch

class HikeDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val hikeDao: HikeDao =
        HikeDatabase.getDatabase(application).hikeDao()

    private val _hike = MutableLiveData<Hike?>()
    val hike: LiveData<Hike?> = _hike

    fun loadHike(hikeId: Long) {
        viewModelScope.launch {
            _hike.postValue(hikeDao.getHikeById(hikeId))
        }
    }
}