package com.example.lab_7_psm

const val EXTRA_CITY = "EXTRA_CITY"

data class WeatherData(
    val cityName: String,
    val description: String,
    val temp: Double,
    val feelsLike: Double,
    val humidity: Int,
    val pressure: Int,
    val windSpeed: Double
)