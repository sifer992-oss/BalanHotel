package com.example.balanshotel;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        Button btnEnter = findViewById(R.id.btnEnter);

        // Când se apasă pe "Intră", trecem la MainActivity
        btnEnter.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // Închide acest ecran ca să nu te mai întorci la el cu butonul Back
        });
    }
}