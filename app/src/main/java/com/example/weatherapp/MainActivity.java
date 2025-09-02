package com.example.weatherapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    TextInputEditText cityInput, countryInput;
    Button btnSave, btnDisplay;
    ProgressBar progressBar;
    String API_KEY = "put your api key";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        cityInput = findViewById(R.id.textInputCity);
        countryInput = findViewById(R.id.textInputCountry);
        btnSave = findViewById(R.id.button3);
        btnDisplay = findViewById(R.id.button4);
        progressBar = findViewById(R.id.progressBar);

        SharedPreferences prefs = getSharedPreferences("WeatherPrefs", MODE_PRIVATE);

        // SAVE button
        btnSave.setOnClickListener(v -> {
            String city = cityInput.getText().toString().trim();
            String country = countryInput.getText().toString().trim();

            if (city.isEmpty() || country.isEmpty()) {
                Toast.makeText(this, "Please enter both city and country", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!city.matches("[a-zA-Z\\s]+") || !country.matches("[a-zA-Z\\s]+")) {
                Toast.makeText(this, "Please enter valid city and country names", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("city", city);
            editor.putString("country", country);
            editor.apply();

            Toast.makeText(this, "City and country saved", Toast.LENGTH_SHORT).show();
        });

        // DISPLAY WEATHER button
        btnDisplay.setOnClickListener(v -> {
            String city = prefs.getString("city", "");
            String country = prefs.getString("country", "");
            if (city.isEmpty() || country.isEmpty()) {
                Toast.makeText(this, "Please save city and country first", Toast.LENGTH_SHORT).show();
                return;
            }
            fetchWeather(city, country);
        });
    }

    private void fetchWeather(String city, String country) {
        progressBar.setVisibility(View.VISIBLE);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            try {
                URL url = new URL("https://api.openweathermap.org/data/2.5/weather?q="
                        + city + ","
                        + country + "&appid="
                        + API_KEY + "&units=metric");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                int responseCode = connection.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    handler.post(() -> {
                        Toast.makeText(this, "Error fetching weather", Toast.LENGTH_SHORT).show();
                        progressBar.setVisibility(View.GONE);
                    });
                    return;
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();

                JSONObject jsonObject = new JSONObject(result.toString());
                JSONObject main = jsonObject.getJSONObject("main");
                JSONArray weatherArray = jsonObject.getJSONArray("weather");
                JSONObject weather = weatherArray.getJSONObject(0);

                String description = weather.getString("description");
                double temp = main.getDouble("temp");

                handler.post(() -> {
                    // Clear inputs
                    cityInput.setText("");
                    countryInput.setText("");

                    // Pass data to WeatherPage
                    Intent intent = new Intent(MainActivity.this, WeatherPage.class);
                    intent.putExtra("city", city);
                    intent.putExtra("country", country);
                    intent.putExtra("weather", description);
                    intent.putExtra("temp", temp);
                    startActivity(intent);

                    progressBar.setVisibility(View.GONE);
                });
            } catch (Exception e) {
                e.printStackTrace();
                String errorMessage = "Error fetching weather";
                if (e instanceof java.net.UnknownHostException) {
                    errorMessage = "No internet connection";
                } else if (e instanceof org.json.JSONException) {
                    errorMessage = "Invalid city or country";
                }
                final String finalMessage = errorMessage;
                handler.post(() -> {
                    Toast.makeText(this, finalMessage, Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                });
            } finally {
                executor.shutdown();
            }
        });
    }
}
