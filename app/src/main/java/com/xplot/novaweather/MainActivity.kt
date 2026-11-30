
package com.xplot.novaweather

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    val hours = listOf(
        "Сейчас" to "18°",
        "23:00" to "17°",
        "00:00" to "16°",
        "01:00" to "15°",
        "02:00" to "15°",
        "03:00" to "14°"
    )

    val days = listOf(
        Triple("Пн", "☀️", "21°"),
        Triple("Вт", "🌤️", "19°"),
        Triple("Ср", "🌧️", "16°"),
        Triple("Чт", "⛅", "18°"),
        Triple("Пт", "☀️", "22°"),
        Triple("Сб", "🌤️", "20°"),
        Triple("Вс", "🌧️", "17°")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 22.dp, bottom = 32.dp)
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
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )
                    Text(
                        "WEATHER",
                        color = Accent,
                        fontSize = 10.sp,
                        letterSpacing = 4.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .background(CardColor, CircleShape)
                        .padding(13.dp)
                ) {
                    Text("⌖", color = Accent, fontSize = 24.sp)
                }
            }

            Spacer(Modifier.height(30.dp))

            // LOCATION
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📍", fontSize = 16.sp)
                Spacer(Modifier.width(7.dp))
                Text(
                    "Ваше местоположение",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                "Понедельник • Демо-режим",
                color = Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 5.dp)
            )

            Spacer(Modifier.height(20.dp))

            // MAIN WEATHER CARD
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
                    .padding(24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "СЕЙЧАС",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.sp,
                            letterSpacing = 2.sp
                        )
                        Text(
                            "DEMO",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 10.sp,
                            letterSpacing = 2.sp
                        )
                    }

                    Spacer(Modifier.height(15.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "18°",
                                color = Color.White,
                                fontSize = 76.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = (-4).sp
                            )
                            Text(
                                "Облачно",
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "Ощущается как 16°",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 7.dp)
                            )
                        }

                        Text(
                            "☁️",
                            fontSize = 83.sp
                        )
                    }

                    Spacer(Modifier.height(22.dp))

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.18f)
                    )

                    Spacer(Modifier.height(15.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Макс. 21°", color = Color.White, fontSize = 13.sp)
                        Text("Мин. 14°", color = Color.White, fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // HOURLY FORECAST
            SectionTitle("Почасовой прогноз", "24 часа")

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                hours.forEachIndexed { index, hour ->
                    HourCard(
                        time = hour.first,
                        temperature = hour.second,
                        icon = if (index < 2) "☁️" else "🌙",
                        active = index == 0
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            // WEEK FORECAST
            SectionTitle("На 7 дней", "Неделя")

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        CardColor,
                        RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 17.dp, vertical = 8.dp)
            ) {
                days.forEachIndexed { index, day ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            day.first,
                            color = Color.White,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(day.second, fontSize = 21.sp)
                        Spacer(Modifier.width(25.dp))
                        Text(
                            day.third,
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (index != days.lastIndex) {
                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.06f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(30.dp))

            // WEATHER DETAILS
            SectionTitle("Показатели", "Подробнее")

            Spacer(Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                MetricCard(
                    modifier = Modifier.weight(1f),
                    icon = "💧",
                    title = "Влажность",
                    value = "72%"
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    icon = "💨",
                    title = "Ветер",
                    value = "12 км/ч"
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    icon = "◉",
                    title = "Давление",
                    value = "1013"
                )
            }

            Spacer(Modifier.height(30.dp))

            // FOOTER
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "NOVA WEATHER  •  EXPLORE THE SKY",
                    color = Muted.copy(alpha = 0.65f),
                    fontSize = 10.sp,
                    letterSpacing = 2.sp
                )
            }
        }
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
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            subtitle,
            color = Accent,
            fontSize = 12.sp
        )
    }
}

@Composable
fun HourCard(
    time: String,
    temperature: String,
    icon: String,
    active: Boolean
) {
    Column(
        modifier = Modifier
            .background(
                if (active) Color(0xFF344A83) else CardColor,
                RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 17.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            time,
            color = if (active) Color.White else Muted,
            fontSize = 11.sp
        )
        Spacer(Modifier.height(14.dp))
        Text(icon, fontSize = 24.sp)
        Spacer(Modifier.height(14.dp))
        Text(
            temperature,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun MetricCard(
    modifier: Modifier = Modifier,
    icon: String,
    title: String,
    value: String
) {
    Column(
        modifier = modifier
            .background(CardColor, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(icon, fontSize = 22.sp)
        Spacer(Modifier.height(13.dp))
        Text(
            title,
            color = Muted,
            fontSize = 10.sp
        )
        Spacer(Modifier.height(5.dp))
        Text(
            value,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
