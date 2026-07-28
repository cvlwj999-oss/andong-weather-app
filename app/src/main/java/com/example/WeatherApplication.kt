package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.repository.SettingsRepository
import com.example.data.repository.WeatherRepository

class WeatherApplication : Application() {
    lateinit var database: AppDatabase
    lateinit var settingsRepository: SettingsRepository
    val weatherRepository by lazy { WeatherRepository() }

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getDatabase(this)
        settingsRepository = SettingsRepository(this)
    }
}
