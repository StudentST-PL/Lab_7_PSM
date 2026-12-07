package com.example.lab_7_psm

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.roundToInt

class WeatherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val city = intent.getStringExtra(EXTRA_CITY).orEmpty()

        setContent {
            // Zostaw swój motyw z projektu, np. Lab_7_PSMTheme { ... }
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                WeatherScreen(
                    city = city,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
fun WeatherScreen(city: String, modifier: Modifier = Modifier) {
    var weather by remember { mutableStateOf<WeatherData?>(null) }

    LaunchedEffect(city) {
        if (city.isBlank()) return@LaunchedEffect

        weather = withContext(Dispatchers.IO) {
            val encodedCity = URLEncoder.encode(city, "UTF-8")
            val lang = Locale.getDefault().language
            val urlString =
                "https://api.openweathermap.org/data/2.5/weather?q=$encodedCity&appid=${BuildConfig.OPENWEATHER_API_KEY}&units=metric&lang=$lang"

            val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
            }

            try {
                val rawJson = connection.inputStream.bufferedReader().use { it.readText() }
                Log.d("WeatherTag", "Surowa odpowiedź: $rawJson")

                val json = JSONObject(rawJson)
                val description = json.getJSONArray("weather")
                    .getJSONObject(0)
                    .getString("description")
                    .replaceFirstChar { it.uppercase() }
                val mainObj = json.getJSONObject("main")
                val windObj = json.getJSONObject("wind")

                WeatherData(
                    cityName = json.optString("name", city),
                    description = description,
                    temp = mainObj.getDouble("temp"),
                    feelsLike = mainObj.getDouble("feels_like"),
                    humidity = mainObj.getInt("humidity"),
                    pressure = mainObj.getInt("pressure"),
                    windSpeed = windObj.getDouble("speed")
                )
            } finally {
                connection.disconnect()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val data = weather
        if (data == null) {
            Text(
                text = "Pobieranie pogody dla: $city...",
                style = MaterialTheme.typography.titleMedium
            )
        } else {
            Text(
                text = data.cityName,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = data.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${data.temp.roundToInt()}°C",
                style = MaterialTheme.typography.displayLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            WeatherDetailRow("Odczuwalna", "${data.feelsLike.roundToInt()}°C")
            WeatherDetailRow("Wilgotność", "${data.humidity}%")
            WeatherDetailRow("Ciśnienie", "${data.pressure} hPa")
            WeatherDetailRow("Wiatr", "${data.windSpeed} m/s")
        }
    }
}

@Composable
fun WeatherDetailRow(label: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(text = value, style = MaterialTheme.typography.titleMedium)
        }
    }
}