
package com.xplot.novaweather

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Bg = Color(0xFF101A38)
private val BgBottom = Color(0xFF101F43)
private val CardColor = Color(0xFF26365C)
private val CardLight = Color(0xFF34466D)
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
                    surface = CardColor,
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
    var cityLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    fun persistCities(updated: List<String>) {
        cities = updated
        prefs.edit().putStringSet("cities", updated.toSet()).apply()
    }

    suspend fun loadWeather(city: String) {
        loading = true
        error = ""

        try {
            val result = WeatherService.getWeather(city)
            weather = result
            selectedCity = result.city
        } catch (e: Exception) {
            error = e.message ?: "Не удалось получить прогноз"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        loadWeather(selectedCity)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF10152D),
                        Bg,
                        BgBottom,
                        Color(0xFF0C1732)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 28.dp, bottom = 35.dp)
        ) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "NOVA",
                        color = White,
                        fontSize = 27.sp,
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
                    modifier = Modifier
                        .size(44.dp)
                        .background(CardColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "N",
                        color = White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // LOCATION
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        weather?.let {
                            if (it.region.isNotBlank()) {
                                "${it.city}, ${it.region}"
                            } else it.city
                        } ?: selectedCity,
                        color = White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Текущая погода",
                        color = Muted,
                        fontSize = 13.sp
                    )
                }

                Text(
                    if (loading) "ОБНОВЛЕНИЕ…" else "● ONLINE",
                    color = if (loading) Muted else Color(0xFF91D6B0),
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )
            }

            Spacer(Modifier.height(22.dp))

            // CITY MANAGER
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "МОИ ГОРОДА",
                    color = Muted,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${cities.size}/8",
                    color = Accent,
                    fontSize = 11.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cities.forEach { city ->
                    Row(
                        modifier = Modifier
                            .background(
                                if (city == selectedCity) Accent else CardColor,
                                RoundedCornerShape(20.dp)
                            )
                            .padding(start = 13.dp, end = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                selectedCity = city
                                scope.launch { loadWeather(city) }
                            },
                            contentPadding = PaddingValues(
                                horizontal = 3.dp,
                                vertical = 5.dp
                            )
                        ) {
                            Text(
                                city,
                                color = if (city == selectedCity) Bg else White,
                                fontSize = 13.sp
                            )
                        }

                        TextButton(
                            onClick = {
                                if (cities.size > 1) {
                                    val updated = cities.filterNot { it == city }
                                    persistCities(updated)

                                    if (selectedCity == city) {
                                        selectedCity = updated.first()
                                        scope.launch {
                                            loadWeather(selectedCity)
                                        }
                                    }
                                } else {
                                    error = "Нельзя удалить последний город"
                                }
                            },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(25.dp)
                        ) {
                            Text(
                                "×",
                                color = if (city == selectedCity) Bg else Muted,
                                fontSize = 17.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = cityInput,
                    onValueChange = { cityInput = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = {
                        Text("Добавить город", color = Muted)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = CardLight,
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
                                    val name = result.city

                                    if (cities.any {
                                            it.equals(name, ignoreCase = true)
                                        }
                                    ) {
                                        selectedCity = cities.first {
                                            it.equals(name, ignoreCase = true)
                                        }
                                    } else {
                                        persistCities(cities + name)
                                        selectedCity = name
                                    }

                                    weather = result
                                    cityInput = ""
                                } catch (e: Exception) {
                                    error = e.message ?: "Ошибка добавления города"
                                } finally {
                                    cityLoading = false
                                }
                            }
                        }
                    },
                    enabled = cityInput.isNotBlank() && !cityLoading,
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Accent,
                        contentColor = Bg
                    ),
                    modifier = Modifier.height(55.dp)
                ) {
                    Text("+", fontSize = 23.sp)
                }
            }

            Spacer(Modifier.height(25.dp))

            val data = weather

            if (data != null) {
                // MAIN WEATHER CARD
                Column(
                    modifier = Modifier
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (data.isDay) "СЕЙЧАС · ДЕНЬ" else "СЕЙЧАС · НОЧЬ",
                            color = Muted,
                            fontSize = 11.sp,
                            letterSpacing = 1.5.sp
                        )

                        Text(
                            weatherDescription(data.weatherCode),
                            color = White,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${data.temperature.toInt()}°",
                            color = White,
                            fontSize = 91.sp,
                            fontWeight = FontWeight.Light,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            weatherIcon(data.weatherCode, data.isDay),
                            fontSize = 58.sp
                        )
                    }

                    Text(
                        "Ощущается как ${data.feelsLike.toInt()}°",
                        color = Muted,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(22.dp))

                    HorizontalDivider(
                        color = White.copy(alpha = 0.16f)
                    )

                    Spacer(Modifier.height(17.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        WeatherStat("ВЛАЖНОСТЬ", "${data.humidity}%", "💧")
                        WeatherStat("ВЕТЕР", "${data.windSpeed.toInt()} км/ч", "🌬")
                        WeatherStat("ДАВЛЕНИЕ", "${data.pressure.toInt()} гПа", "◉")
                    }
                }

                Spacer(Modifier.height(28.dp))

                // HOURLY CHART
                SectionHeader("Температура", "БЛИЖАЙШИЕ ЧАСЫ")

                Spacer(Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardColor.copy(alpha = 0.75f), RoundedCornerShape(23.dp))
                        .padding(16.dp)
                ) {
                    TemperatureChart(data.hourly.take(8))

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        data.hourly.take(12).forEachIndexed { index, hour ->
                            Column(
                                modifier = Modifier
                                    .width(65.dp)
                                    .background(
                                        if (index == 0) Accent.copy(alpha = 0.20f)
                                        else Color.Transparent,
                                        RoundedCornerShape(15.dp)
                                    )
                                    .padding(vertical = 11.dp),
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
                                    fontSize = 22.sp
                                )

                                Spacer(Modifier.height(9.dp))

                                Text(
                                    "${hour.temperature.toInt()}°",
                                    color = White,
                                    fontSize = 17.sp,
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
                }

                Spacer(Modifier.height(28.dp))

                // WEEKLY FORECAST
                SectionHeader("На неделю", "7 ДНЕЙ")

                Spacer(Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardColor.copy(alpha = 0.75f), RoundedCornerShape(23.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    data.daily.forEachIndexed { index, day ->
                        val dayName = try {
                            LocalDate.parse(day.date)
                                .format(
                                    DateTimeFormatter.ofPattern(
                                        "EEEE",
                                        Locale("ru")
                                    )
                                )
                                .replaceFirstChar {
                                    it.titlecase(Locale("ru"))
                                }
                        } catch (_: Exception) {
                            day.date
                        }

                        Row(
               
