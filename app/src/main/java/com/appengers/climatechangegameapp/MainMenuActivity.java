package com.appengers.climatechangegameapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;

public class MainMenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_menu);

        // 1. Find all four buttons
        ImageButton playButton = findViewById(R.id.play_button);
        ImageButton continueButton = findViewById(R.id.continue_button);
        ImageButton optionsButton = findViewById(R.id.options_button);
        ImageButton exitButton = findViewById(R.id.exit_button);

        // 2. Give them the bouncy click effect
        addClickEffect(playButton);
        addClickEffect(continueButton);
        addClickEffect(optionsButton);
        addClickEffect(exitButton);

        // 3. Set what happens when each button is clicked

        // Goes to the game
        playButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            startActivity(intent);
        });

        continueButton.setOnClickListener(v -> {
            // Load saved game here later
        });

        optionsButton.setOnClickListener(v -> {
            // Open options screen here later
        });

        exitButton.setOnClickListener(v -> {
            finish(); // Closes the app cleanly
        });
    }

    // Helper method that makes any button shrink slightly when pressed
    @SuppressLint("ClickableViewAccessibility")
    private void addClickEffect(View button) {
        button.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(80).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(80).start();
                    break;
            }
            return false; // Keeps the normal OnClickListener working!
        });
    }
}