package com.example.lab_7_psm

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.roundToInt

class WeatherViewModel : ViewModel() {
    var uiState by mutableStateOf<WeatherUiState>(WeatherUiState.Loading)
        private set

    private var started = false

    fun loadWeather(city: String) {
        if (started) return
        started = true

        if (city.isBlank()) {
            uiState = WeatherUiState.Error("Nie podano nazwy miasta.")
            return
        }

        viewModelScope.launch {
            uiState = WeatherUiState.Loading
            uiState = fetchWeatherFromApi(city)
        }
    }

    private suspend fun fetchWeatherFromApi(city: String): WeatherUiState = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val encodedCity = URLEncoder.encode(city, "UTF-8")
            val lang = Locale.getDefault().language
            val urlString =
                "https://api.openweathermap.org/data/2.5/weather?q=$encodedCity&appid=${BuildConfig.OPENWEATHER_API_KEY}&units=metric&lang=$lang"

            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
            }

            val code = connection.responseCode
            Log.d("WeatherTag", "Kod odpowiedzi HTTP: $code")

            when (code) {
                HttpURLConnection.HTTP_OK -> {
                    val rawJson = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("WeatherTag", "Surowa odpowiedź: $rawJson")

                    val json = JSONObject(rawJson)
                    val description = json.getJSONArray("weather")
                        .getJSONObject(0)
                        .getString("description")
                        .replaceFirstChar { it.uppercase() }
                    val mainObj = json.getJSONObject("main")
                    val windObj = json.getJSONObject("wind")

                    WeatherUiState.Success(
                        WeatherData(
                            cityName = json.optString("name", city),
                            description = description,
                            temp = mainObj.getDouble("temp"),
                            feelsLike = mainObj.getDouble("feels_like"),
                            humidity = mainObj.getInt("humidity"),
                            pressure = mainObj.getInt("pressure"),
                            windSpeed = windObj.getDouble("speed")
                        )
                    )
                }

                HttpURLConnection.HTTP_NOT_FOUND -> {
                    WeatherUiState.Error("Nie znaleziono takiego miasta. Proszę sprawdzić pisownię.")
                }

                HttpURLConnection.HTTP_UNAUTHORIZED -> {
                    WeatherUiState.Error("Błąd autoryzacji (HTTP 401) – nieprawidłowy lub nieaktywny klucz API.")
                }

                else -> {
                    WeatherUiState.Error("Błąd serwera (HTTP $code).")
                }
            }
        } catch (e: JSONException) {
            Log.e("WeatherTag", "Błąd parsowania JSON", e)
            WeatherUiState.Error("Otrzymano nieoczekiwaną odpowiedź z serwera.")
        } catch (e: IOException) {
            Log.e("WeatherTag", "Błąd sieci", e)
            WeatherUiState.Error("Brak połączenia z siecią lub przekroczono czas oczekiwania.")
        } finally {
            connection?.disconnect()
        }
    }
}

class WeatherActivity : ComponentActivity() {
    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val city = intent.getStringExtra(EXTRA_CITY).orEmpty()
        viewModel.loadWeather(city)

        setContent {
            val state = viewModel.uiState

            LaunchedEffect(state) {
                when (state) {
                    is WeatherUiState.Success -> {
                        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                            .edit()
                            .putString(KEY_LAST_CITY, state.data.cityName)
                            .apply()
                    }

                    is WeatherUiState.Error -> {
                        val resultIntent = Intent().apply {
                            putExtra(EXTRA_ERROR, state.message)
                        }
                        setResult(Activity.RESULT_CANCELED, resultIntent)
                        finish()
                    }

                    is WeatherUiState.Loading -> Unit
                }
            }

            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                WeatherScreen(
                    city = city,
                    state = state,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
fun WeatherScreen(
    city: String,
    state: WeatherUiState,
    modifier: Modifier = Modifier
) {
    when (state) {
        is WeatherUiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Pobieranie pogody dla: $city...",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        is WeatherUiState.Success -> {
            val data = state.data
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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

        is WeatherUiState.Error -> Unit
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