package com.example.weatherapp

import android.os.Bundle
import android.widget.ImageView
import android.widget.SearchView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var cityTextView: TextView
    private lateinit var temperatureTextView: TextView
    private lateinit var conditionTextView: TextView
    private lateinit var weatherIconImageView: ImageView
    private lateinit var searchView: SearchView

    private val apiKey = "YOUR_API_KEY" // Replace with your OpenWeatherMap API key
    private val baseUrl = "https://api.openweathermap.org/data/2.5/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cityTextView = findViewById(R.id.cityTextView)
        temperatureTextView = findViewById(R.id.temperatureTextView)
        conditionTextView = findViewById(R.id.conditionTextView)
        weatherIconImageView = findViewById(R.id.weatherIconImageView)
        searchView = findViewById(R.id.searchView)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrEmpty()) {
                    fetchWeatherData(query)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return false
            }
        })
    }

    private fun fetchWeatherData(city: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(WeatherApiService::class.java)
        val call = service.getWeatherData(city, apiKey, "metric")

        call.enqueue(object : Callback<WeatherData> {
            override fun onResponse(call: Call<WeatherData>, response: Response<WeatherData>) {
                if (response.isSuccessful) {
                    val weatherData = response.body()
                    if (weatherData != null) {
                        cityTextView.text = weatherData.name
                        temperatureTextView.text = "${weatherData.main.temp}°C"
                        conditionTextView.text = weatherData.weather.firstOrNull()?.main ?: ""

                        val iconUrl = "https://openweathermap.org/img/w/${weatherData.weather.firstOrNull()?.icon}.png"
                        Glide.with(this@MainActivity)
                            .load(iconUrl)
                            .into(weatherIconImageView)
                    }
                }
            }

            override fun onFailure(call: Call<WeatherData>, t: Throwable) {
                // Handle failure
            }
        })
    }
}