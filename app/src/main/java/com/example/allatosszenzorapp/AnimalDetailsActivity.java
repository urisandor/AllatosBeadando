package com.example.allatosszenzorapp;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONObject;
import java.util.Iterator;

public class AnimalDetailsActivity extends AppCompatActivity implements SensorEventListener {

    TextView detailNameTextView, detailLightTextView, detailStatusTextView, wikiDescriptionTextView;
    ImageView animalImageView;

    private SensorManager sensorManager;
    private Sensor lightSensor;
    private final float LIGHT_THRESHOLD = 200.0f;

    private String animalName, animalType;
    private RequestQueue requestQueue;

    // IDE ÍRD BE A SAJÁT PIXABAY KULCSODAT:
    private String PIXABAY_API_KEY = "55828501-9f830cb3638cc91bea90f9c67";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animal_details);

        // UI elemek összekötése
        detailNameTextView = findViewById(R.id.detailNameTextView);
        detailLightTextView = findViewById(R.id.detailLightTextView);
        detailStatusTextView = findViewById(R.id.detailStatusTextView);
        wikiDescriptionTextView = findViewById(R.id.wikiDescriptionTextView);
        animalImageView = findViewById(R.id.animalImageView);

        animalName = getIntent().getStringExtra("ANIMAL_NAME");
        animalType = getIntent().getStringExtra("ANIMAL_TYPE");
        detailNameTextView.setText(animalName);

        requestQueue = Volley.newRequestQueue(this);

        // Adatok lekérése a netről
        fetchWikipediaDescription(animalName);
        fetchPixabayImage(animalName);

        // Szenzor indítása
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        }
    }

    private void fetchWikipediaDescription(String name) {
        // A Wikipedia API URL-je, ami lekéri a magyar oldal első pár mondatát
        String url = "https://hu.wikipedia.org/w/api.php?action=query&prop=extracts&exsentences=3&titles=" + name + "&explaintext=1&redirects=1&format=json&origin=*";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject pages = response.getJSONObject("query").getJSONObject("pages");
                        Iterator<String> keys = pages.keys();
                        if (keys.hasNext()) {
                            JSONObject page = pages.getJSONObject(keys.next());
                            String extract = page.getString("extract");
                            wikiDescriptionTextView.setText(extract);
                        }
                    } catch (Exception e) {
                        wikiDescriptionTextView.setText("Nem található leírás ehhez az állathoz a Wikipédián.");
                    }
                }, error -> wikiDescriptionTextView.setText("Hiba a Wikipédia betöltésekor. (Nincs net?)"));
        requestQueue.add(request);
    }

    private void fetchPixabayImage(String name) {
        // Pixabay API URL
        String url = "https://pixabay.com/api/?key=" + PIXABAY_API_KEY + "&q=" + name + "&image_type=photo&lang=hu";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject hit = response.getJSONArray("hits").getJSONObject(0);
                        String imageUrl = hit.getString("webformatURL");
                        // Kép betöltése a Glide segítségével az ImageView-ba
                        Glide.with(this).load(imageUrl).into(animalImageView);
                    } catch (Exception e) {
                        // Ha nincs találat, nem omlik össze, csak üres marad a helye
                    }
                }, error -> {});
        requestQueue.add(request);
    }

    // --- Szenzor metódusok ---
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            float currentLight = event.values[0];
            detailLightTextView.setText("Fényerő mérése: " + currentLight + " lux");
            boolean isDark = currentLight < LIGHT_THRESHOLD;

            if (animalType.equals("Éjszakai")) {
                detailStatusTextView.setText(isDark ? "Sötét van.\nA(z) " + animalName + " vadászik! 🦇" : "Világos van.\nA(z) " + animalName + " mélyen alszik. 💤");
            } else {
                detailStatusTextView.setText(isDark ? "Sötét van.\nA(z) " + animalName + " elment aludni. 💤" : "Világos van.\nA(z) " + animalName + " ébren van és aktív! 🐕");
            }
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
    @Override protected void onResume() { super.onResume(); if (lightSensor != null) sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL); }
    @Override protected void onPause() { super.onPause(); if (sensorManager != null) sensorManager.unregisterListener(this); }
}