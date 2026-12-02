package com.xplot.novaweather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class WeatherData(
    val city: String,
    val region: String,
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val hourly: List<HourlyWeather>,
    val daily: List<DailyWeather>
)

data class HourlyWeather(
    val time: String,
    val temperature: Double,
    val weatherCode: Int,
    val precipitationProbability: Int
)

data class DailyWeather(
    val date: String,
    val weatherCode: Int,
    val maxTemperature: Double,
    val minTemperature: Double
)

object WeatherService {
    private suspend fun request(url: String): JSONObject =
        withContext(Dispatchers.IO) {
            val connection = URL(url).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.requestMethod = "GET"

                val code = connection.responseCode
                val stream = if (code in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream.bufferedReader().use { it.readText() }

                if (code !in 200..299) {
                    throw Exception("Ошибка погодного сервиса ($code)")
                }

                JSONObject(response)
            } finally {
                connection.disconnect()
            }
        }

    suspend fun getWeather(city: String): WeatherData {
        val encodedCity = URLEncoder.encode(city.trim(), "UTF-8")

        val geoUrl =
            "https://geocoding-api.open-meteo.com/v1/search" +
            "?name=$encodedCity&count=1&language=ru&format=json"

        val geo = request(geoUrl)
        val results = geo.optJSONArray("results")
            ?: throw Exception("Город не найден")

        if (results.length() == 0) {
            throw Exception("Город не найден")
        }

        val place = results.getJSONObject(0)

        val latitude = place.getDouble("latitude")
        val longitude = place.getDouble("longitude")
        val cityName = place.optString("name", city)

        var region = place.optString("admin1", "").trim()

        if (region.isBlank() && cityName.equals("Токмак", true)) {
            region = "Запорожская область"
        }

        if (region.lowercase() in listOf(
                "zaporizhzhia oblast",
                "zaporizka oblast",
                "запорізька область"
            )
        ) {
            region = "Запорожская область"
        }

        val forecastUrl =
            "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$latitude&longitude=$longitude" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m,surface_pressure" +
            "&hourly=temperature_2m,weather_code,precipitation_probability" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min" +
            "&forecast_days=7&timezone=auto"

        val json = request(forecastUrl)
        val current = json.getJSONObject("current")
        val hourlyJson = json.getJSONObject("hourly")
        val dailyJson = json.getJSONObject("daily")

        val currentTime = current.optString("time")
        val hourlyTimes = hourlyJson.getJSONArray("time")
        val hourlyTemps = hourlyJson.getJSONArray("temperature_2m")
        val hourlyCodes = hourlyJson.getJSONArray("weather_code")
        val hourlyRain = hourlyJson.getJSONArray("precipitation_probability")

        var firstHour = 0

        for (i in 0 until hourlyTimes.length()) {
            if (hourlyTimes.getString(i) <= currentTime) {
                firstHour = i
            } else {
                break
            }
        }

        val hourlyList =
            (firstHour until minOf(firstHour + 24, hourlyTimes.length()))
                .map { i ->
                    HourlyWeather(
                        time = hourlyTimes.getString(i),
                        temperature = hourlyTemps.getDouble(i),
                        weatherCode = hourlyCodes.getInt(i),
                        precipitationProbability =
                            if (hourlyRain.isNull(i)) 0
                            else hourlyRain.getInt(i)
                    )
                }

        val dailyTimes = dailyJson.getJSONArray("time")
        val dailyCodes = dailyJson.getJSONArray("weather_code")
        val dailyMax = dailyJson.getJSONArray("temperature_2m_max")
        val dailyMin = dailyJson.getJSONArray("temperature_2m_min")

        val dailyList =
            (0 until minOf(7, dailyTimes.length())).map { i ->
                DailyWeather(
                    date = dailyTimes.getString(i),
                    weatherCode = dailyCodes.getInt(i),
                    maxTemperature = dailyMax.getDouble(i),
                    minTemperature = dailyMin.getDouble(i)
                )
            }

        return WeatherData(
            city = cityName,
            region = region,
            temperature = current.getDouble("temperature_2m"),
            feelsLike = current.getDouble("apparent_temperature"),
            humidity = current.getInt("relative_humidity_2m"),
            windSpeed = current.getDouble("wind_speed_10m"),
            pressure = current.getDouble("surface_pressure"),
            weatherCode = current.getInt("weather_code"),
            isDay = current.getInt("is_day") == 1,
            hourly = hourlyList,
            daily = dailyList
        )
    }
}
