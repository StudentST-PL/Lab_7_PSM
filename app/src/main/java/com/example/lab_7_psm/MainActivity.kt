package com.example.lab_7_psm
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Zostaw swój motyw z projektu, np. Lab_7_PSMTheme { ... }
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                CityInputScreen(modifier = Modifier.padding(innerPadding))
            }
        }
    }
}

@Composable
fun CityInputScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var city by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Aktualna pogoda",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("Miasto") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val intent = Intent(context, WeatherActivity::class.java).apply {
                    putExtra(EXTRA_CITY, city.trim())
                }
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sprawdź pogodę")
        }
    }
}