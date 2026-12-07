package com.example.lab_7_psm

const val EXTRA_CITY = "EXTRA_CITY"
const val EXTRA_ERROR = "EXTRA_ERROR"

const val PREFS_NAME = "weather_prefs"
const val KEY_LAST_CITY = "last_city"
data class WeatherData(
    val cityName: String,
    val description: String,
    val temp: Double,
    val feelsLike: Double,
    val humidity: Int,
    val pressure: Int,
    val windSpeed: Double
)

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val data: WeatherData) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}