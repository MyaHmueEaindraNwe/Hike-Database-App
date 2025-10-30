package com.example.hikedatabaseapp.ui.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.hikedatabaseapp.dat.Hike
import com.example.hikedatabaseapp.dat.HikeDao
import com.example.hikedatabaseapp.dat.HikeDatabase
import kotlinx.coroutines.launch

class SearchHikesViewModel(application: Application) : AndroidViewModel(application) {

    private val hikeDao: HikeDao
    private val _searchResults = MutableLiveData<List<Hike>>()
    val searchResults: LiveData<List<Hike>> = _searchResults

    init {
        val database = HikeDatabase.getDatabase(application)
        hikeDao = database.hikeDao()
    }

    fun searchHikesByName(searchQuery: String) {
        viewModelScope.launch {
            if (searchQuery.isBlank()) {
                _searchResults.postValue(emptyList())
            } else {
                hikeDao.searchHikesByName(searchQuery).observeForever { hikes ->
                    _searchResults.postValue(hikes)
                }
            }
        }
    }

    fun searchHikesAdvanced(
        name: String?,
        location: String?,
        minLength: Float?,
        maxLength: Float?,
        date: String?
    ) {
        viewModelScope.launch {
            hikeDao.searchHikesAdvanced(name, location, minLength, maxLength, date)
                .observeForever { hikes ->
                    _searchResults.postValue(hikes)
                }
        }
    }
}