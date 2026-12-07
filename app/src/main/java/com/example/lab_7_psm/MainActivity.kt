package com.example.lab_7_psm

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                CityInputScreen(modifier = Modifier.padding(innerPadding))
            }
        }
    }
}

@Composable
fun CityInputScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var city by rememberSaveable {
        mutableStateOf(prefs.getString(KEY_LAST_CITY, "").orEmpty())
    }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var isLaunching by remember { mutableStateOf(false) }

    val weatherLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isLaunching = false
        val returnedError = result.data?.getStringExtra(EXTRA_ERROR)
        if (!returnedError.isNullOrBlank()) {
            errorMessage = returnedError
        }
    }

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
            onValueChange = {
                city = it
                errorMessage = null
            },
            label = { Text("Miasto") },
            singleLine = true,
            isError = errorMessage != null,
            supportingText = {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val trimmed = city.trim()
                if (trimmed.isNotEmpty() && !isLaunching) {
                    isLaunching = true
                    errorMessage = null
                    val intent = Intent(context, WeatherActivity::class.java).apply {
                        putExtra(EXTRA_CITY, trimmed)
                    }
                    weatherLauncher.launch(intent)
                }
            },
            enabled = city.isNotBlank() && !isLaunching,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sprawdź pogodę")
        }
    }
}