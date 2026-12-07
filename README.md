# Laboratorium 7 – Protokół HTTP (Aplikacja pogodowa)

Aplikacja pogodowa na Androida napisana w Kotlinie i Jetpack Compose, pobierająca bieżącą pogodę z serwisu OpenWeather.

## Co zostało zrobione

* **Zadanie 1 (Zapytanie HTTP GET):**
  * Przekazywanie nazwy miasta między `MainActivity` a `WeatherActivity` przez jawny `Intent`.
  * Szyfrowane zapytanie `https://` wykonywane w tle na `Dispatchers.IO` przy użyciu `HttpURLConnection` z limitami czasu.
  * Kodowanie polskich znaków i spacji w adresie URL przez `URLEncoder`.
  * Przechowywanie klucza API w `local.properties` (poza repozytorium Git) i udostępnianie go przez `BuildConfig`.
  * Parsowanie odpowiedzi JSON (`JSONObject`) i wyświetlanie temperatury, opisu pogody, temperatury odczuwalnej, wilgotności, ciśnienia oraz prędkości wiatru.

* **Zadanie 2 (Obsługa błędów i stanów):**
  * Zarządzanie stanem ekranu (`Loading`, `Success`, `Error`) oraz utrzymanie stanu podczas obrotu ekranu dzięki `ViewModel`.
  * Osobna obsługa błędów: nieistniejącego miasta (HTTP 404), braku połączenia lub przekroczenia czasu (`IOException`), błędnego klucza (HTTP 401) oraz błędnego formatu JSON.
  * Powrót z komunikatem błędu na pierwszy ekran przez `rememberLauncherForActivityResult` i wyświetlenie go pod polem tekstowym.

* **Zadanie 3 (Zapamiętanie miasta):**
  * Zapisywanie ostatniego miasta w `SharedPreferences` metodą `apply()` dopiero po otrzymaniu poprawnej odpowiedzi z serwera (`HTTP 200`), dzięki czemu błędne wpisy nie nadpisują poprawnych danych.
