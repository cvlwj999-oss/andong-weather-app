package com.example.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.WeatherApplication
import com.example.domain.model.LocationEntity
import com.example.domain.model.WeatherInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as WeatherApplication
    private val locationDao = app.database.locationDao()
    private val weatherRepo = app.weatherRepository

    val locations = locationDao.getAllLocations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedLocation = MutableStateFlow<LocationEntity?>(null)
    val selectedLocation: StateFlow<LocationEntity?> = _selectedLocation.asStateFlow()

    private val _weatherData = MutableStateFlow<WeatherInfo?>(null)
    val weatherData: StateFlow<WeatherInfo?> = _weatherData.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun selectLocation(location: LocationEntity) {
        _selectedLocation.value = location
        fetchWeather(location)
    }

    fun fetchWeather(location: LocationEntity? = _selectedLocation.value) {
        if (location == null) return
        viewModelScope.launch {
            _isLoading.value = true
            val weather = weatherRepo.getWeather(location.id, location.latitude, location.longitude)
            if (weather != null) {
                _weatherData.value = weather
            }
            _isLoading.value = false
        }
    }
}
