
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Bg = Color(0xFF101A38)
private val Card = Color(0xFF26365C)
private val White = Color(0xFFF5F6FF)
private val Muted = Color(0xFFAAB6D2)
private val Accent = Color(0xFF91B7FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Bg,
                    surface = Card,
                    primary = Accent,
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
    val prefs = remember {
        context.getSharedPreferences("nova_weather", Context.MODE_PRIVATE)
    }

    var cities by remember {
        mutableStateOf(
            prefs.getStringSet("cities", setOf("Токмак"))
                ?.toList() ?: listOf("Токмак")
        )
    }

    var selectedCity by remember {
        mutableStateOf(cities.firstOrNull() ?: "Токмак")
    }

    var cityInput by remember { mutableStateOf("") }
    var weather by remember { mutableStateOf<WeatherData?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var cityLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    fun saveCities(list: List<String>) {
        cities = list
        prefs.edit().putStringSet("cities", list.toSet()).apply()
    }

    suspend fun loadWeather(city: String) {
        loading = true
        error = ""
        try {
            val result = WeatherService.getWeather(city)
            weather = result
            selectedCity = result.city
        } catch (e: Exception) {
            error = e.message ?: "Не удалось загрузить погоду"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        loadWeather(selectedCity)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF10152D),
                        Bg,
                        Color(0xFF0C1732)
                    )
                )
            )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 28.dp, bottom = 35.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "NOVA",
                        color = White,
                        fontSize = 29.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp
                    )
                    Text(
                        "WEATHER",
                        color = Muted,
                        fontSize = 10.sp,
                        letterSpacing = 3.sp
                    )
                }

                Box(
                    Modifier
                        .size(45.dp)
                        .background(Card, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("N", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(28.dp))

            Text(
                weather?.let {
                    listOf(it.city, it.region)
                        .filter { part -> part.isNotBlank() }
                        .joinToString(", ")
                } ?: selectedCity,
                color = White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Text("Текущая погода", color = Muted, fontSize = 13.sp)

            Spacer(Modifier.height(22.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "МОИ ГОРОДА",
                    color = Muted,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    modifier = Modifier.weight(1f)
                )
                Text("${cities.size}/8", color = Accent, fontSize = 12.sp)
            }

            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cities.forEach { city ->
                    Row(
                        Modifier
                            .background(
                                if (city == selectedCity) Accent else Card,
                                RoundedCornerShape(20.dp)
                            )
                            .padding(start = 10.dp, end = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                scope.launch { loadWeather(city) }
                            }
                        ) {
                            Text(
                                city,
                                color = if (city == selectedCity) Bg else White
                            )
                        }

                        TextButton(
                            onClick = {
                                if (cities.size > 1) {
                                    val updated = cities.filterNot { it == city }
                                    saveCities(updated)
                                    if (selectedCity == city) {
                                        scope.launch { loadWeather(updated.first()) }
                                    }
                                } else {
                                    error = "Нельзя удалить последний город"
                                }
                            },
                            modifier = Modifier.size(28.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                "×",
                                color = if (city == selectedCity) Bg else Muted,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = cityInput,
                    onValueChange = { cityInput = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("Добавить город") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = Card,
                        cursorColor = Accent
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
                                    if (cities.size >= 8) {
                                        throw Exception("Максимум 8 городов")
                                    }

                                    val result = WeatherService.getWeather(query)
                                    val existing = cities.firstOrNull {
                                        it.equals(result.city, ignoreCase = true)
                                    }

                                    if (existing == null) {
                                        saveCities(cities + result.city)
                                    }

                                    weather = result
                                    selectedCity = existing ?: result.city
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Accent,
                        contentColor = Bg
                    ),
                    shape = RoundedCornerShape(15.dp),
                    modifier = Modifier.height(55.dp)
                ) {
                    Text("+", fontSize = 23.sp)
                }
            }

            Spacer(Modifier.height(25.dp))

            val data = weather

            if (data != null) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF40547F),
                                    Color(0xFF263B67),
                                    Color(0xFF1B2B50)
                                )
                            ),
                            RoundedCornerShape(28.dp)
                        )
                        .padding(22.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            if (data.isDay) "СЕЙЧАС · ДЕНЬ" else "СЕЙЧАС · НОЧЬ",
                            color = Muted,
                            fontSize = 11.sp
                        )
                        Text(
                            weatherDescription(data.weatherCode),
                            color = White,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.height(15.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${data.temperature.toInt()}°",
                            color = White,
                            fontSize = 88.sp,
                            fontWeight = FontWeight.Light,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            weatherIcon(data.weatherCode, data.isDay),
                            fontSize = 55.sp
                        )
                    }

                    Text(
                        "Ощущается как ${data.feelsLike.toInt()}°",
                        color = Muted,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(22.dp))
                    HorizontalDivider(color = White.copy(alpha = 0.18f))
                    Spacer(Modifier.height(17.dp))

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        WeatherStat("ВЛАЖНОСТЬ", "${data.humidity}%")
                        WeatherStat("ВЕТЕР", "${data.windSpeed.toInt()} км/ч")
                        WeatherStat("ДАВЛЕНИЕ", "${data.pressure.toInt()} гПа")
                    }
                }

                Spacer(Modifier.height(28.dp))

                SectionHeader("Почасовой прогноз", "БЛИЖАЙШИЕ ЧАСЫ")

                Spacer(Modifier.height(12.dp))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    data.hourly.take(24).forEachIndexed { index, hour ->
                        Column(
                            Modifier
                                .width(68.dp)
                                .background(
                                    if (index == 0) Accent.copy(alpha = 0.2f) else Card,
                                    RoundedCornerShape(17.dp)
                                )
                                .padding(vertical = 13.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                if (index == 0) "Сейчас"
                                else hour.time.substringAfter("T").take(5),
                                color = if (index == 0) White else Muted,
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                weatherIcon(hour.weatherCode, true),
                                fontSize = 23.sp
                            )
                            Spacer(Modifier.height(9.dp))
                            Text(
                                "${hour.temperature.toInt()}°",
                                color = White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${hour.precipitationProbability}%",
                                color = Accent,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

                SectionHeader("Прогноз на неделю", "7 ДНЕЙ")

                Spacer(Modifier.height(12.dp))

                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Card, RoundedCornerShape(22.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    data.daily.forEachIndexed { index, day ->
                        val dayName = try {
                            LocalDate.parse(day.date).format(
                                DateTimeFormatter.ofPattern("EEEE", Locale("ru"))
                            ).replaceFirstChar { it.titlecase(Locale("ru")) }
                        } catch (_: Exception) {
                            day.date
                        }

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (index == 0) "Сегодня" else dayName,
                                color = White,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(weatherIcon(day.weatherCode, true), fontSize = 21.sp)
                            Spacer(Modifier.width(20.dp))
                            Text(
                                "${day.minTemperature.toInt()}°",
                                color = Muted,
                                fontSize = 14.sp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "${day.maxTemperature.toInt()}°",
                                color = White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (index != data.daily.lastIndex) {
                            HorizontalDivider(color = White.copy(alpha = 0.08f))
                        }
                    }
                }

                Spacer(Modifier.height(25.dp))
                Text(
                    "ДАННЫЕ: OPEN-METEO",
                    color = Muted,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else if (loading) {
                CircularProgressIndicator(color = Accent)
                Spacer(Modifier.height(12.dp))
                Text("Загружаем погоду…", color = Muted)
            }

            if (error.isNotBlank()) {
                Spacer(Modifier.height(15.dp))
                Text(error, color = Color(0xFFFF8A8A), fontSize = 13.sp)
            }

            Spacer(Modifier.height(25.dp))
            Text(
                "NOVA WEATHER",
                color = Muted,
                fontSize = 10.sp,
                letterSpacing = 3.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun WeatherStat(title: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, color = Muted, fontSize = 9.sp)
        Text(value, color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Accent, fontSize = 10.sp)
    }
}

fun weatherIcon(code: Int, isDay: Boolean): String = when (code) {
    0 -> if (isDay) "☀️" else "🌙"
    1, 2 -> "🌤"
    3 -> "☁️"
    45, 48 -> "🌫"
    51, 53, 55, 56, 57 -> "🌦"
    61, 63, 65, 66, 67 -> "🌧"
    71, 73, 75, 77 -> "❄️"
    80, 81, 82 -> "🌧"
    85, 86 -> "🌨"
    95, 96, 99 -> "⛈"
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
