package com.example.data.repository

import com.example.data.remote.RetrofitInstance
import com.example.domain.model.HourlyWeather
import com.example.domain.model.WeatherInfo
import java.text.SimpleDateFormat
import java.util.*

class WeatherRepository {
    private val api = RetrofitInstance.api
    
    // In-memory cache
    private val cache = mutableMapOf<Long, WeatherInfo>()

    suspend fun getWeather(locationId: Long, lat: Double, lon: Double): WeatherInfo? {
        return try {
            val response = api.getWeather(lat, lon)
            val current = response.current
            val hourly = response.hourly
            
            if (current != null && hourly != null) {
                val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())
                format.timeZone = TimeZone.getTimeZone("Asia/Seoul")
                
                val hourlyList = hourly.time.mapIndexed { index, timeStr ->
                    val time = format.parse(timeStr)?.time ?: 0L
                    HourlyWeather(
                        time = time,
                        temperature = hourly.temperature[index],
                        apparentTemperature = hourly.apparentTemperature[index],
                        relativeHumidity = hourly.relativeHumidity[index],
                        windSpeed = hourly.windSpeed[index],
                        precipitationProbability = hourly.precipitationProbability[index],
                        weatherCode = hourly.weatherCode[index]
                    )
                }.filter { it.time >= System.currentTimeMillis() - 3600_000 } // keep recent and future
                
                val info = WeatherInfo(
                    locationId = locationId,
                    temperature = current.temperature,
                    apparentTemperature = current.apparentTemperature,
                    relativeHumidity = current.relativeHumidity,
                    windSpeed = current.windSpeed,
                    precipitation = current.precipitation,
                    weatherCode = current.weatherCode,
                    fetchedAt = System.currentTimeMillis(),
                    hourlyForecast = hourlyList
                )
                cache[locationId] = info
                info
            } else {
                cache[locationId]
            }
        } catch (e: Exception) {
            e.printStackTrace()
            cache[locationId] // return cached if failed
        }
    }
    
    fun getCachedWeather(locationId: Long): WeatherInfo? {
        return cache[locationId]
    }
}
