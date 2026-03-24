package com.example.allatosszenzorapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class AnimalsActivity extends AppCompatActivity {

    public static final String NEW_ANIMAL_KEY = "NEW_ANIMAL";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animals);
    }

    // Ezt hívja meg a "Mentés" gomb
    public void saveAnimal(View view) {
        EditText nameInput = findViewById(R.id.animalNameEditText);
        CheckBox nocturnalCheck = findViewById(R.id.nocturnalCheckBox);

        String animalName = nameInput.getText().toString().trim();

        // Ha nem írt be semmit, ne csináljunk semmit
        if (animalName.isEmpty()) {
            return;
        }

        // Összerakjuk a szöveget, pl: "Tigris (Nappali)" vagy "Bagoly (Éjszakai)"
        String type = nocturnalCheck.isChecked() ? "(Éjszakai)" : "(Nappali)";
        String resultString = "- " + animalName + " " + type;

        // Visszaküldjük a MainActivity-nek
        Intent replyIntent = new Intent();
        replyIntent.putExtra(NEW_ANIMAL_KEY, resultString);
        setResult(RESULT_OK, replyIntent);
        finish();
    }
}