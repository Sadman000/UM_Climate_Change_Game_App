package com.appengers.climatechangegameapp;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.SwitchCompat;

import com.appengers.climatechangegameapp.audio.GameAudio;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueManager;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueView;

public class GameActivity extends AppCompatActivity {

    public static final String EXTRA_LOAD_SAVE = "load_save";

    private GameView gameView;
    private ImageButton pauseButton;
    private JoystickView joystick;

    private DialogueView dialogueView;

    private GameAudio audio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        gameView = findViewById(R.id.gameView);

        audio = GameAudio.get(this);

        pauseButton = findViewById(R.id.pauseButton);
        joystick = findViewById(R.id.joystick);

        pauseButton.setSoundEffectsEnabled(false);
        addClickEffect(pauseButton);

        dialogueView = findViewById(R.id.dialogueView);
        DialogueManager.attach(dialogueView);

        pauseButton.setOnClickListener(v -> {
            playClickSound();
            boolean paused = gameView.togglePause();

            if (paused){
                joystick.reset();
                showPauseDialog();
            }
        });

        joystick.setOnMoveListener((x, y) -> {
            Input.setDirX(x);
            Input.setDirY(y);
        });

        gameView.init(this, getIntent().getBooleanExtra(EXTRA_LOAD_SAVE, false));

    }

    private void showPauseDialog() {
        Dialog pauseDialog = new Dialog(this);
        pauseDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        pauseDialog.setContentView(R.layout.dialog_pause);
        pauseDialog.setCancelable(false);

        if (pauseDialog.getWindow() != null) {
            pauseDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        ImageButton btnResume = pauseDialog.findViewById(R.id.btn_resume_game);
        ImageButton btnOptions = pauseDialog.findViewById(R.id.btn_pause_options);
        ImageButton btnMainMenu = pauseDialog.findViewById(R.id.btn_return_main_menu);

        if (btnResume != null) {
            btnResume.setSoundEffectsEnabled(false);
            addClickEffect(btnResume);
            btnResume.setOnClickListener(v -> {
                playClickSound();
                pauseDialog.dismiss();
                gameView.togglePause();
            });
        }

        if (btnOptions != null) {
            btnOptions.setSoundEffectsEnabled(false);
            addClickEffect(btnOptions);
            btnOptions.setOnClickListener(v -> {
                playClickSound();
                showOptionsDialog();
            });
        }

        if (btnMainMenu != null) {
            btnMainMenu.setSoundEffectsEnabled(false);
            addClickEffect(btnMainMenu);
            btnMainMenu.setOnClickListener(v -> {
                playClickSound();
                pauseDialog.dismiss();
                finish();
            });
        }

        pauseDialog.show();
    }

    private void showOptionsDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_options);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        ImageButton btnClose = dialog.findViewById(R.id.btn_close_options);
        SeekBar seekSound = dialog.findViewById(R.id.seekbar_sound);
        SeekBar seekMusic = dialog.findViewById(R.id.seekbar_music);
        AppCompatButton btnHelp = dialog.findViewById(R.id.btn_help);

        if (seekSound != null) {
            seekSound.setProgress(audio.getSoundVolume());
            seekSound.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        audio.setSoundVolume(progress);
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {
                    playClickSound();
                }
            });
        }

        if (seekMusic != null) {
            seekMusic.setProgress(audio.getMusicVolume());
            seekMusic.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        audio.setMusicVolume(progress);
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }

        if (btnClose != null) {
            btnClose.setSoundEffectsEnabled(false);
            addClickEffect(btnClose);
            btnClose.setOnClickListener(v -> {
                playClickSound();
                dialog.dismiss();
            });
        }

        if (btnHelp != null) {
            btnHelp.setSoundEffectsEnabled(false);
            addClickEffect(btnHelp);
            btnHelp.setOnClickListener(v -> {
                playClickSound();
                Toast.makeText(this, "How to Play coming soon!", Toast.LENGTH_SHORT).show();
            });
        }

        dialog.show();
    }

    private void playClickSound() {
        audio.playClick();
    }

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
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameView.onAppResume();
        audio.playMusic(GameAudio.GAME_MUSIC);
    }

    @Override
    protected void onPause() {
        gameView.onAppPause();
        SaveManager.save(this);
        joystick.reset();
        audio.pauseMusic();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        DialogueManager.detach(dialogueView);
        super.onDestroy();
    }
}