package com.example.allatosszenzorapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String PREF_FILE = "zoo_pref";
    private static final String SAVED_DATA = "SAVED_DATA";

    SharedPreferences sharedPreferences;
    LinearLayout subMenuLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferences = getSharedPreferences(PREF_FILE, MODE_PRIVATE);

        Button btnAddNewAnimal = findViewById(R.id.btnAddNewAnimal);
        Button btnToggleList = findViewById(R.id.btnToggleList);
        Button btnDiurnal = findViewById(R.id.btnDiurnal);
        Button btnNocturnal = findViewById(R.id.btnNocturnal);
        subMenuLayout = findViewById(R.id.subMenuLayout);

        // Almenü lenyitása / összecsukása
        btnToggleList.setOnClickListener(v -> {
            if (subMenuLayout.getVisibility() == View.GONE) {
                subMenuLayout.setVisibility(View.VISIBLE);
                btnToggleList.setText("Állatok listája ▲");
            } else {
                subMenuLayout.setVisibility(View.GONE);
                btnToggleList.setText("Állatok listája ▼");
            }
        });

        // Új állat hozzáadása
        btnAddNewAnimal.setOnClickListener(v ->
                activityResultLauncher.launch(new Intent(this, AnimalsActivity.class))
        );

        // Nappali lista megnyitása
        btnDiurnal.setOnClickListener(v -> openList("Nappali"));

        // Éjszakai lista megnyitása
        btnNocturnal.setOnClickListener(v -> openList("Éjszakai"));
    }

    private void openList(String type) {
        Intent intent = new Intent(this, AnimalListActivity.class);
        intent.putExtra("TYPE", type);
        startActivity(intent);
    }

    ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult reply) {
                    if (reply.getResultCode() == RESULT_OK && reply.getData() != null) {
                        String newAnimal = reply.getData().getStringExtra(AnimalsActivity.NEW_ANIMAL_KEY);
                        if (newAnimal != null) {
                            String existingData = sharedPreferences.getString(SAVED_DATA, "");
                            String updatedData = existingData + newAnimal + "\n";
                            sharedPreferences.edit().putString(SAVED_DATA, updatedData).apply();
                            Toast.makeText(MainActivity.this, "Állat sikeresen mentve!", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
    );
}