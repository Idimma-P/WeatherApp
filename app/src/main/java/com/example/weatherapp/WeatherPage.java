package com.example.weatherapp;

import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class WeatherPage extends AppCompatActivity {

    TextView tvCity, tvWeather, tvTemp;
    Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_weather_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvCity = findViewById(R.id.textView2);
        tvWeather = findViewById(R.id.textView3);
        tvTemp = findViewById(R.id.textView4);
        btnBack = findViewById(R.id.button);

        // Get current search from Intent
        String city = getIntent().getStringExtra("city");
        String country = getIntent().getStringExtra("country");
        String weather = getIntent().getStringExtra("weather");
        double temp = getIntent().getDoubleExtra("temp", 0);

        // Add emoji based on weather
        String emoji = getWeatherEmoji(weather);
        tvCity.setText(city + ", " + country);
        tvWeather.setText("Weather: " + weather + " " + emoji);
        tvTemp.setText(String.format("Temperature: %.1f°C", temp));

        // Animate views sliding in one after another
        animateSlideIn(tvCity, 0);
        animateSlideIn(tvWeather, 500);
        animateSlideIn(tvTemp, 1000);

        btnBack.setOnClickListener(v -> finish());
    }

    private void animateSlideIn(TextView view, int delay) {
        Animation animation = new TranslateAnimation(-1000, 0, 0, 0);
        animation.setDuration(600);
        animation.setStartOffset(delay);
        view.startAnimation(animation);
    }

    private String getWeatherEmoji(String weather) {
        if (weather == null) return "";
        weather = weather.toLowerCase();
        if (weather.contains("clear")) return "☀️";
        else if (weather.contains("cloud")) return "☁️";
        else if (weather.contains("rain")) return "🌧️";
        else if (weather.contains("thunderstorm")) return "⛈️";
        else if (weather.contains("snow")) return "❄️";
        else if (weather.contains("mist") || weather.contains("fog") || weather.contains("haze"))
            return "🌫️";
        else if (weather.contains("wind")) return "💨";
        else return "🌍"; // default emoji
    }
}
