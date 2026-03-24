package com.example.allatosszenzorapp;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AnimalDetailsActivity extends AppCompatActivity implements SensorEventListener {

    TextView detailNameTextView;
    TextView detailLightTextView;
    TextView detailStatusTextView;

    private SensorManager sensorManager;
    private Sensor lightSensor;


    private final float LIGHT_THRESHOLD = 200.0f;

    private String animalName;
    private String animalType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animal_details);

        detailNameTextView = findViewById(R.id.detailNameTextView);
        detailLightTextView = findViewById(R.id.detailLightTextView);
        detailStatusTextView = findViewById(R.id.detailStatusTextView);

        animalName = getIntent().getStringExtra("ANIMAL_NAME");
        animalType = getIntent().getStringExtra("ANIMAL_TYPE");

        detailNameTextView.setText(animalName);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            float currentLight = event.values[0];
            detailLightTextView.setText("Szenzor értéke: " + currentLight + " lux");

            boolean isDark = currentLight < LIGHT_THRESHOLD;

            if (animalType.equals("Éjszakai")) {
                if (isDark) {
                    detailStatusTextView.setText("Sötét van.\nA(z) " + animalName + " felébredt és vadászik! ");
                } else {
                    detailStatusTextView.setText("Világos van.\nA(z) " + animalName + " mélyen alszik. ");
                }
            } else {
                // Nappali állat
                if (isDark) {
                    detailStatusTextView.setText("Sötét van.\nA(z) " + animalName + " elment aludni. ");
                } else {
                    detailStatusTextView.setText("Világos van.\nA(z) " + animalName + " ébren van és aktív! ");
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }
}