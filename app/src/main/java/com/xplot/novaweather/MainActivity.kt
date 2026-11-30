package com.xplot.novaweather

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Background = Color(0xFF080808)
private val Surface = Color(0xFF171717)
private val Surface2 = Color(0xFF222222)
private val White = Color(0xFFF4F4F0)
private val Muted = Color(0xFF929292)
private val Red = Color(0xFFE53935)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Background,
                    surface = Surface,
                    primary = Red,
                    onBackground = White,
                    onSurface = White
                )
            ) {
                NovaWeatherScreen(applicationContext)
            }
        }
    }
}

@Composable
fun NovaWeatherScreen(context: Context) {
    val prefs = remember { context.getSharedPreferences("nova_weather", Context.MODE_PRIVATE) }
    var cities by remember {
        mutableStateOf(prefs.getStringSet("cities", setOf("Москва"))?.toList() ?: listOf("Москва"))
    }
    var selectedCity by remember { mutableStateOf(cities.firstOrNull() ?: "Москва") }
    var cityInput by remember { mutableStateOf("") }
    var weather by remember { mutableStateOf<WeatherData?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var cityLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun persistCities(updated: List<String>) {
        cities = updated
        prefs.edit().putStringSet("cities", updated.toSet()).apply()
    }

    suspend fun loadWeather(city: String) {
        loading = true
        error = ""
        try {
            weather = WeatherService.getWeather(city)
            selectedCity = weather!!.city
        } catch (e: Exception) {
            error = e.message ?: "Не удалось получить прогноз"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(Unit) { loadWeather(selectedCity) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 36.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("NOVA", color = White, fontSize = 31.sp, fontWeight = FontWeight.Black, letterSpacing = 5.sp)
                Text("WEATHER / 01", color = Muted, fontSize = 10.sp, letterSpacing = 3.sp)
            }
            Box(
                modifier = Modifier.size(42.dp).background(Surface2, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("N", color = White, fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
        }

        Spacer(Modifier.height(30.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ВАШИ ГОРОДА", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp, modifier = Modifier.weight(1f))
            Text("${cities.size} / 8", color = Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            cities.forEach { cityName ->
                Row(
                    modifier = Modifier
                        .background(if (cityName == selectedCity) White else Surface, RoundedCornerShape(8.dp))
                        .padding(start = 13.dp, end = 7.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { selectedCity = cityName; scope.launch { loadWeather(cityName) } },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            cityName,
                            color = if (cityName == selectedCity) Background else White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.width(3.dp))
                    TextButton(
                        onClick = {
                            if (cities.size > 1) {
                                val updated = cities.filterNot { it == cityName }
                                persistCities(updated)
                                if (selectedCity == cityName) {
                                    selectedCity = updated.first()
                                    scope.launch { loadWeather(selectedCity) }
                                }
                            } else {
                                error = "Нельзя удалить последний город"
                            }
                        },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(22.dp)
                    ) {
                        Text("×", color = if (cityName == selectedCity) Background else Muted, fontSize = 18.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = cityInput,
                onValueChange = { cityInput = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Добавить город", color = Muted) },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = White,
                    unfocusedTextColor = White,
                    focusedBorderColor = Red,
                    unfocusedBorderColor = Surface2,
                    cursorColor = Red
                )
            )
            Button(
                onClick = {
                    val query = cityInput.trim()
                    if (query.isNotBlank() && !cityLoading) {
                        scope.launch {
                            cityLoading = true
                            error = ""
                            try {
                                if (cities.size >= 8) throw Exception("Можно добавить максимум 8 городов")
                                val result = WeatherService.getWeather(query)
                                val name = result.city
                                if (cities.any { it.equals(name, ignoreCase = true) }) {
                                    selectedCity = cities.first { it.equals(name, ignoreCase = true) }
                                } else {
                                    persistCities(cities + name)
                                    selectedCity = name
                                }
                                weather = result
                                cityInput = ""
                            } catch (e: Exception) {
                                error = e.message ?: "Не удалось добавить город"
                            } finally {
                                cityLoading = false
                            }
                        }
                    }
                },
                enabled = cityInput.isNotBlank() && !cityLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Red, contentColor = White),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 17.dp)
            ) {
                Text(if (cityLoading) "…" else "+", fontSize = 21.sp)
            }
        }

        Spacer(Modifier.height(28.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("СЕЙЧАС", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp, modifier = Modifier.weight(1f))
            Text(if (weather?.isDay == true) "DAY" else "NIGHT", color = Red, fontSize = 11.sp, letterSpacing = 2.sp)
        }
        Spacer(Modifier.height(10.dp))

        val data = weather
        if (data != null) {
            Column(
                modifier = Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(12.dp)).padding(20.dp)
            ) {
                Text(data.city.uppercase(Locale.getDefault()), color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${data.temperature.toInt()}°", color = White, fontSize = 82.sp, fontWeight = FontWeight.Light, modifier = Modifier.weight(1f))
                    Text(weatherIcon(data.weatherCode, data.isDay), fontSize = 48.sp)
                }
                Text(weatherDescription(data.weatherCode).uppercase(Locale.getDefault()), color = White, fontSize = 13.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Text("ОЩУЩАЕТСЯ КАК ${data.feelsLike.toInt()}°", color = Muted, fontSize = 11.sp, letterSpacing = 1.sp)
                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color = Surface2)
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SmallStat("ВЛАЖНОСТЬ", "${data.humidity}%")
                    SmallStat("ВЕТЕР", "${data.windSpeed.toInt()} КМ/Ч")
                    SmallStat("ДАВЛЕНИЕ", "${data.pressure.toInt()}")
                }
            }

            Spacer(Modifier.height(30.dp))
            SectionTitle("ПОЧАСОВОЙ ПРОГНОЗ", "СЕЙЧАС →")
            Spacer(Modifier.height(13.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                data.hourly.forEachIndexed { index, hour ->
                    Column(
                        modifier = Modifier
                            .background(if (index == 0) Red else Surface, RoundedCornerShape(9.dp))
                            .padding(horizontal = 13.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(if (index == 0) "СЕЙЧАС" else hour.time.substringAfter("T"), color = if (index == 0) White else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(13.dp))
                        Text(weatherIcon(hour.weatherCode, true), fontSize = 22.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("${hour.temperature.toInt()}°", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("${hour.precipitationProbability}%", color = if (index == 0) White else Red, fontSize = 10.sp)
                    }
                }
            }

            Spacer(Modifier.height(30.dp))
            SectionTitle("СЛЕДУЮЩИЕ 7 ДНЕЙ", "НЕДЕЛЯ")
            Spacer(Modifier.height(12.dp))
            Column(Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(10.dp)).padding(horizontal = 15.dp, vertical = 5.dp)) {
                data.daily.forEachIndexed { index, day ->
                    val date = try {
                        LocalDate.parse(day.date).format(DateTimeFormatter.ofPattern("EEE", Locale("ru"))).replaceFirstChar { it.uppercase() }
                    } catch (_: Exception) { day.date }
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (index == 0) "СЕГОДНЯ" else date.uppercase(), color = White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text(weatherIcon(day.weatherCode, true), fontSize = 20.sp)
                        Spacer(Modifier.width(20.dp))
                        Text("${day.minTemperature.toInt()}°", color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.width(12.dp))
                        Text("${day.maxTemperature.toInt()}°", color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    if (index != data.daily.lastIndex) HorizontalDivider(color = Surface2)
                }
            }
            Spacer(Modifier.height(26.dp))
            Text("ДАННЫЕ: OPEN-METEO", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if (loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth(), color = Red)
            Spacer(Modifier.height(10.dp))
            Text("ЗАГРУЖАЕМ ПОГОДУ…", color = Muted, fontSize = 11.sp)
        }
        if (error.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(error, color = Red, fontSize = 12.sp)
        }
        Spacer(Modifier.height(25.dp))
        Text("NOTHING TO HIDE. JUST THE WEATHER.", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun SmallStat(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        Text(value, color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        Text(subtitle, color = Red, fontSize = 10.sp, letterSpacing = 1.sp)
    }
}

fun weatherIcon(code: Int, isDay: Boolean): String = when (code) {
    0 -> if (isDay) "☀" else "☾"
    1, 2 -> if (isDay) "◐" else "☁"
    3 -> "☁"
    45, 48 -> "≋"
    51, 53, 55, 56, 57 -> "☂"
    61, 63, 65, 66, 67 -> "☂"
    71, 73, 75, 77 -> "❄"
    80, 81, 82 -> "☂"
    85, 86 -> "❄"
    95, 96, 99 -> "ϟ"
    else -> "◌"
}

fun weatherDescription(code: Int): String = when (code) {
    0 -> "Ясно"
    1 -> "Преимущественно ясно"
    2 -> "Переменная облачность"
    3 -> "Пасмурно"
    45, 48 -> "Туман"
    51, 53, 55 -> "Морось"
    56, 57 -> "Ледяная морось"
    61, 63, 65 -> "Дождь"
    66, 67 -> "Ледяной дождь"
    71, 73, 75, 77 -> "Снег"
    80, 81, 82 -> "Ливень"
    85, 86 -> "Снегопад"
    95, 96, 99 -> "Гроза"
    else -> "Неизвестно"
}
