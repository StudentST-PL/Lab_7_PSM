# Laboratorium 7 i 8 – Protokół HTTP (Aplikacja pogodowa)

Aplikacja pogodowa na Androida napisana w Kotlinie i Jetpack Compose, pobierająca bieżącą pogodę z serwisu OpenWeather.

## Laboratorium 7 – Podstawy komunikacji HTTP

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

## Laboratorium 8 – Biblioteki sieciowe, odświeżanie i stan sieci

* **Zadanie 1 (Retrofit i `kotlinx.serialization`):**
  * Zastąpienie ręcznego `HttpURLConnection` i `JSONObject` deklaratywnym interfejsem `OpenWeatherApi` (`@GET`, `@Query`) oraz klasami danych z adnotacją `@Serializable` i opcją `ignoreUnknownKeys = true`.
  * Rozróżnianie kodów błędów HTTP (404, 401) przez `HttpException` oraz braku sieci przez `IOException`.
  * **Porównanie ilości kodu (do sprawozdania):** W Konspekcie 7 nawiązanie połączenia, odczyt strumienia, sprawdzenie kodów odpowiedzi i ręczne wyciąganie pól z `JSONObject` zajmowało ok. **60 linii** kodu imperatywnego. Po przejściu na Retrofit i `kotlinx.serialization` deklaracja interfejsu wraz z klasami modelu ma ok. **28 linii**, a samo pobranie i zdeserializowanie całej odpowiedzi w `ViewModel` sprowadza się do **1 wywołania** metody zamiast ok. 45 linii ręcznego parsowania.

* **Zadanie 2 (Jednolity stan ekranu w `ViewModel`):**
  * Przeniesienie całego stanu ekranu do jednej klasy `WeatherUiState` udostępnianej jako `StateFlow` i odbieranej w Compose przez `collectAsStateWithLifecycle()`.
  * Brak odwołań do `Activity` i widoków w `ViewModel` (wykorzystanie `AndroidViewModel` z kontekstem aplikacji) oraz brak ponownego zapytania po obrocie ekranu.

* **Zadanie 3 (Odświeżanie ręczne i automatyczne):**
  * Odświeżanie gestem pociągnięcia w dół (`PullToRefreshBox`), ze zdejmowaniem wskaźnika w bloku `finally` (również na ścieżce błędu) oraz zachowaniem dotychczasowych danych na ekranie przy nieudanym odświeżeniu.
  * Automatyczne odświeżanie co 5 minut w pętli korutyny w `viewModelScope`, wstrzymywane po przejściu aplikacji w tło (`Lifecycle.Event.ON_STOP`).

* **Zadanie 4 (Ikona warunków pogodowych):**
  * Pobieranie ikony pogody z sieci (wersje dzienne i nocne) przez `AsyncImage` z biblioteki Coil (`coil-compose` + `coil-network-okhttp`), z opisem dla czytnika ekranu (`contentDescription`), stałym rozmiarem oraz ikonami zastępczymi na czas ładowania i błędu.

* **Zadanie 5 (Reakcja na brak dostępu do internetu):**
  * Monitorowanie potwierdzonego dostępu do internetu (`NET_CAPABILITY_VALIDATED`) za pomocą `ConnectivityManager` i `callbackFlow` z wyrejestrowaniem nasłuchu w `awaitClose`.
  * Blokowanie przycisku wyszukiwania oraz odświeżania bez sieci, wyświetlanie paska informacyjnego i automatyczne odświeżenie pogody po odzyskaniu połączenia.

* **Zadanie 6 (Testy jednostkowe parsowania JSON):**
  * Lokalne testy jednostkowe (`WeatherParsingTest`) korzystające z zapisanej odpowiedzi w `app/src/test/resources/weather_response.json`, działające bez sieci i emulatora, weryfikujące poprawne mapowanie pól oraz ignorowanie nieznanych pól z serwera.
