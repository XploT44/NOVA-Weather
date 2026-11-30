
package com.xplot.novaweather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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

private val Background = Color(0xFF080D1A)
private val CardColor = Color(0xFF151E32)
private val Accent = Color(0xFF829BFF)
private val Muted = Color(0xFF9BAAC5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Background,
                    surface = CardColor,
                    primary = Accent
                )
            ) {
                NovaWeatherScreen()
            }
        }
    }
}

@Composable
fun NovaWeatherScreen() {
    var city by remember { mutableStateOf("Москва") }
    var weather by remember { mutableStateOf<WeatherData?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    suspend fun loadWeather() {
        loading = true
        error = ""

        try {
            weather = WeatherService.getWeather(city.trim())
            city = weather!!.city
        } catch (e: Exception) {
            error = e.message ?: "Не удалось получить погоду"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        loadWeather()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 25.dp, bottom = 35.dp)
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
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp
                )
                Text(
                    "WEATHER",
                    color = Accent,
                    fontSize = 10.sp,
                    letterSpacing = 5.sp
                )
            }

            Text("🌌", fontSize = 30.sp)
        }

        Spacer(Modifier.height(30.dp))

        // CITY SEARCH
        Text(
            "Найти город",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Введите город") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = Muted
                ),
                shape = RoundedCornerShape(16.dp)
            )

            Button(
                onClick = {
                    if (city.isNotBlank() && !loading) {
                        scope.launch { loadWeather() }
                    }
                },
                enabled = !loading && city.isNotBlank(),
                shape = RoundedCornerShape(15.dp),
                contentPadding = PaddingValues(15.dp)
            ) {
                Text("⌕", fontSize = 23.sp)
            }
        }

        Spacer(Modifier.height(15.dp))

        if (loading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = Accent
            )
            Spacer(Modifier.height(12.dp))
            Text("Получаем прогноз...", color = Muted)
        }

        if (error.isNotEmpty()) {
            Text(
                error,
                color = Color(0xFFFF8585),
                fontSize = 14.sp
            )
        }

        val data = weather

        if (data != null) {
            Spacer(Modifier.height(12.dp))

            // MAIN WEATHER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF273C76),
                                Color(0xFF202C58),
                                Color(0xFF352B69)
                            )
                        ),
                        RoundedCornerShape(30.dp)
                    )
                    .padding(23.dp)
            ) {
                Column {
                    Text(
                        "📍 ${data.city}",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        if (data.isDay) "ДЕНЬ" else "НОЧЬ",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        letterSpacing = 3.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${data.temperature.toInt()}°",
                                color = Color.White,
                                fontSize = 75.sp,
                                fontWeight = FontWeight.Light
                            )
                            Text(
                                weatherDescription(data.weatherCode),
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "Ощущается как ${data.feelsLike.toInt()}°",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp
                            )
                        }

                        Text(
                            weatherIcon(data.weatherCode, data.isDay),
                            fontSize = 66.sp
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.2f)
                    )

                    Spacer(Modifier.height(15.dp))

                    Text(
                        "Влажность ${data.humidity}%   •   " +
                        "Ветер ${data.windSpeed.toInt()} км/ч",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // HOURLY
            SectionTitle("Почасовой прогноз", "24 часа")

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                data.hourly.forEachIndexed { index, hour ->
                    Column(
                        modifier = Modifier
                            .background(
                                if (index == 0) Color(0xFF344A83)
                                else CardColor,
                                RoundedCornerShape(19.dp)
                            )
                            .padding(15.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            hour.time.substringAfter("T"),
                            color = Muted,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            weatherIcon(hour.weatherCode, true),
                            fontSize = 23.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "${hour.temperature.toInt()}°",
                            color = Color.White,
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

            Spacer(Modifier.height(28.dp))

            // WEEK
            SectionTitle("Прогноз на 7 дней", "Неделя")

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        CardColor,
                        RoundedCornerShape(23.dp)
                    )
                    .padding(horizontal = 17.dp, vertical = 7.dp)
            ) {
                data.daily.forEachIndexed { index, day ->
                    val date = try {
                        LocalDate.parse(day.date).format(
                            DateTimeFormatter.ofPattern(
                                "EEE",
                                Locale("ru")
                            )
                        ).replaceFirstChar { it.uppercase() }
                    } catch (e: Exception) {
                        day.date
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (index == 0) "Сегодня" else date,
                            color = Color.White,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            weatherIcon(day.weatherCode, true),
                            fontSize = 21.sp
                        )

                        Spacer(Modifier.width(20.dp))

                        Text(
                            "${day.minTemperature.toInt()}°",
                            color = Muted,
                            fontSize = 14.sp
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            "${day.maxTemperature.toInt()}°",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (index != data.daily.lastIndex) {
                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.06f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // DETAILS
            SectionTitle("Показатели", "Сейчас")

            Spacer(Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                MetricCard(
                    Modifier.weight(1f),
                    "💧",
                    "Влажность",
                    "${data.humidity}%"
                )
                MetricCard(
                    Modifier.weight(1f),
                    "💨",
                    "Ветер",
                    "${data.windSpeed.toInt()} км/ч"
                )
                MetricCard(
                    Modifier.weight(1f),
                    "◉",
                    "Давление",
                    "${data.pressure.toInt()}"
                )
            }

            Spacer(Modifier.height(30.dp))

            Text(
                "Источник: Open-Meteo",
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else if (!loading && error.isEmpty()) {
            Spacer(Modifier.height(35.dp))
            Text(
                "NOVA WEATHER",
                color = Accent,
                fontSize = 14.sp,
                letterSpacing = 3.sp
            )
        }

        Spacer(Modifier.height(25.dp))

        Text(
            "EXPLORE THE SKY",
            color = Muted.copy(alpha = 0.6f),
            fontSize = 10.sp,
            letterSpacing = 3.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(subtitle, color = Accent, fontSize = 12.sp)
    }
}

@Composable
fun MetricCard(
    modifier: Modifier,
    icon: String,
    title: String,
    value: String
) {
    Column(
        modifier = modifier
            .background(CardColor, RoundedCornerShape(19.dp))
            .padding(10.dp)
    ) {
        Text(icon, fontSize = 21.sp)
        Spacer(Modifier.height(12.dp))
        Text(title, color = Muted, fontSize = 10.sp)
        Spacer(Modifier.height(5.dp))
        Text(
            value,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun weatherIcon(code: Int, isDay: Boolean): String {
    return when (code) {
        0 -> if (isDay) "☀️" else "🌙"
        1, 2 -> if (isDay) "🌤️" else "☁️"
        3 -> "☁️"
        45, 48 -> "🌫️"
        51, 53, 55, 56, 57 -> "🌦️"
        61, 63, 65, 66, 67 -> "🌧️"
        71, 73, 75, 77 -> "❄️"
        80, 81, 82 -> "🌧️"
        85, 86 -> "🌨️"
        95, 96, 99 -> "⛈️"
        else -> "🌡️"
    }
}

fun weatherDescription(code: Int): String {
    return when (code) {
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
}
