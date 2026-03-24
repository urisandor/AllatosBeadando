package com.example.allatosszenzorapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AnimalListActivity extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    String requiredType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animal_list);

        TextView listTitle = findViewById(R.id.listTitleTextView);
        LinearLayout container = findViewById(R.id.animalButtonsContainer);

        requiredType = getIntent().getStringExtra("TYPE");
        listTitle.setText(requiredType + " állataim");

        sharedPreferences = getSharedPreferences("zoo_pref", MODE_PRIVATE);

        loadAnimals(container);
    }

    // Ezt külön metódusban van, hogy tisztább legyen a kód
    private void loadAnimals(LinearLayout container) {
        container.removeAllViews(); // Kitöröljük a régi nézetet, ha volt
        String savedData = sharedPreferences.getString("SAVED_DATA", "");

        if (savedData.trim().isEmpty()) {
            showEmptyMessage(container);
            return;
        }

        String[] animals = savedData.split("\n");
        int count = 0;

        for (String animalString : animals) {
            if (animalString.contains("(" + requiredType + ")")) {

                String cleanName = animalString.replace("- ", "").replace(" (" + requiredType + ")", "");

                // 1. Létrehozunk egy vízszintes sort
                LinearLayout rowLayout = new LinearLayout(this);
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));
                rowLayout.setPadding(0, 0, 0, 16); // Egy kis hely alulra

                // 2. Létrehozzuk az állat gombját
                Button animalBtn = new Button(this);
                animalBtn.setText(cleanName);
                animalBtn.setTextSize(18f);
                animalBtn.setAllCaps(false);

                // Weight = 1 azt jelenti, hogy kitölti a rendelkezésre álló helyet
                LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f
                );
                animalBtn.setLayoutParams(btnParams);

                // Kattintás: Adatlap megnyitása
                animalBtn.setOnClickListener(v -> {
                    Intent intent = new Intent(this, AnimalDetailsActivity.class);
                    intent.putExtra("ANIMAL_NAME", cleanName);
                    intent.putExtra("ANIMAL_TYPE", requiredType);
                    startActivity(intent);
                });

                // 3. Létrehozzuk a piros X (Törlés) gombot
                Button deleteBtn = new Button(this);
                deleteBtn.setText("X");
                deleteBtn.setTextColor(Color.WHITE);
                deleteBtn.setBackgroundColor(Color.parseColor("#F44336")); // Piros szín

                LinearLayout.LayoutParams delParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.MATCH_PARENT
                );
                delParams.setMargins(16, 0, 0, 0); // Eltoljuk picit az állat névtől
                deleteBtn.setLayoutParams(delParams);

                // X gomb kattintása: Törlés!
                deleteBtn.setOnClickListener(v -> {
                    deleteAnimal(animalString); // Mentésből törlés
                    container.removeView(rowLayout); // Képernyőről törlés

                    // Ha nem maradt több állat, kiírjuk hogy üres
                    if (container.getChildCount() == 0) {
                        showEmptyMessage(container);
                    }
                });

                // Összerakjuk a sort, és hozzáadjuk a fő konténerhez
                rowLayout.addView(animalBtn);
                rowLayout.addView(deleteBtn);
                container.addView(rowLayout);

                count++;
            }
        }

        if (count == 0) {
            showEmptyMessage(container);
        }
    }

    private void deleteAnimal(String animalToRemove) {
        String savedData = sharedPreferences.getString("SAVED_DATA", "");

        // Kicseréljük az adott állatot és a sortörést utána semmire ("")
        String updatedData = savedData.replace(animalToRemove + "\n", "");

        // Ha ez volt a legutolsó a listában, és nem volt utána sortörés
        if (updatedData.equals(savedData)) {
            updatedData = savedData.replace(animalToRemove, "");
        }

        // Elmentjük a lefrissített, rövidebb listát
        sharedPreferences.edit().putString("SAVED_DATA", updatedData).apply();
        Toast.makeText(this, "Állat törölve!", Toast.LENGTH_SHORT).show();
    }

    private void showEmptyMessage(LinearLayout container) {
        TextView emptyText = new TextView(this);
        emptyText.setText("Nincs ilyen kategóriájú állat rögzítve.");
        emptyText.setTextSize(18f);
        container.addView(emptyText);
    }
}