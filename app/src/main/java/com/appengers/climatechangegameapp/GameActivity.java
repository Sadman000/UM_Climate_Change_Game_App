package com.appengers.climatechangegameapp;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.appengers.climatechangegameapp.dialoguehandling.DialogueManager;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueView;

public class GameActivity extends AppCompatActivity {

    private GameView gameView;
    private Button pauseButton;
    private JoystickView joystick;

    private DialogueView dialogueView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        gameView = findViewById(R.id.gameView);
        pauseButton = findViewById(R.id.pauseButton);
        joystick = findViewById(R.id.joystick);

        dialogueView = findViewById(R.id.dialogueView);
        DialogueManager.attach(dialogueView);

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

        gameView.init(this);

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

    @Override
    protected void onDestroy() {
        DialogueManager.detach(dialogueView);
        super.onDestroy();
    }
}