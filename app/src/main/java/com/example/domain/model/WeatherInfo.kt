package com.example.domain.model

data class WeatherInfo(
    val locationId: Long,
    val temperature: Double,
    val apparentTemperature: Double,
    val relativeHumidity: Int,
    val windSpeed: Double,
    val precipitation: Double,
    val weatherCode: Int,
    val fetchedAt: Long,
    val hourlyForecast: List<HourlyWeather> = emptyList()
)

data class HourlyWeather(
    val time: Long,
    val temperature: Double,
    val apparentTemperature: Double,
    val relativeHumidity: Int,
    val windSpeed: Double,
    val precipitationProbability: Int,
    val weatherCode: Int
)
