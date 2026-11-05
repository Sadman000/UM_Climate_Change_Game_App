package com.appengers.climatechangegameapp;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private GameView gameView;
    private Button pauseButton;
    private JoystickView joystick;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        gameView = findViewById(R.id.gameView);
        pauseButton = findViewById(R.id.pauseButton);
        joystick = findViewById(R.id.joystick);

        pauseButton.setOnClickListener(v -> {
            boolean paused = gameView.togglePause();

            if (paused){
                pauseButton.setText("Resume");
                joystick.reset();
            } else {
                pauseButton.setText("Pause");
            }
        });

        joystick.setOnMoveListener((x, y) -> {
            Input.setDirX(x);
            Input.setDirY(y);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        gameView.onAppResume();
    }

    @Override
    protected void onPause() {
        gameView.onAppPause();
        joystick.reset();
        super.onPause();
    }
}