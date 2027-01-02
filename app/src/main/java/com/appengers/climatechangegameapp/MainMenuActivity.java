package com.appengers.climatechangegameapp;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.SwitchCompat;

import com.appengers.climatechangegameapp.audio.GameAudio;

public class MainMenuActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "GameSettings";
    public static final String KEY_SWAP_CONTROLS = "swap_controls";

    private GameAudio audio;
    private SharedPreferences prefs;
    private boolean launchingGame = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);

        audio = GameAudio.get(this);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        ImageButton playButton = findViewById(R.id.play_button);
        ImageButton continueButton = findViewById(R.id.continue_button);
        ImageButton optionsButton = findViewById(R.id.options_button);
        ImageButton exitButton = findViewById(R.id.exit_button);

        playButton.setSoundEffectsEnabled(false);
        continueButton.setSoundEffectsEnabled(false);
        optionsButton.setSoundEffectsEnabled(false);
        exitButton.setSoundEffectsEnabled(false);

        addClickEffect(playButton);
        addClickEffect(continueButton);
        addClickEffect(optionsButton);
        addClickEffect(exitButton);

        playButton.setOnClickListener(v -> {
            playClickSound();
            if (SaveManager.hasSave(this)) {
                new AlertDialog.Builder(this)
                        .setTitle("Start a new game?")
                        .setMessage("Your saved progress will be lost.")
                        .setPositiveButton("New game", (d, w) -> startNewGame())
                        .setNegativeButton("Cancel", null)
                        .show();
            } else {
                startNewGame();
            }
        });

        continueButton.setOnClickListener(v -> {
            playClickSound();
            if (SaveManager.hasSave(this)) {
                startGame(true);
            } else {
                Toast.makeText(this, "No saved game yet", Toast.LENGTH_SHORT).show();
            }
        });

        optionsButton.setOnClickListener(v -> {
            playClickSound();
            showOptionsDialog();
        });

        exitButton.setOnClickListener(v -> {
            playClickSound();
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        launchingGame = false;
        audio.playMusic(GameAudio.MENU_MUSIC);
    }

    @Override
    protected void onPause() {
        super.onPause();
        audio.pauseMusic();
    }

    @Override
    protected void onDestroy() {
        if (isFinishing()) {
            audio.stopMusic();
        }
        super.onDestroy();
    }

    private void startNewGame() {
        SaveManager.clear(this);
        startGame(false);
    }

    private void startGame(boolean loadSave) {
        if (launchingGame) {
            return;
        }
        launchingGame = true;
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(GameActivity.EXTRA_LOAD_SAVE, loadSave);
        startActivity(intent);
    }

    private void playClickSound() {
        audio.playClick();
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
        SwitchCompat switchSwapControls = dialog.findViewById(R.id.switch_swap_controls);
        AppCompatButton btnHelp = dialog.findViewById(R.id.btn_help);

        btnClose.setSoundEffectsEnabled(false);
        btnHelp.setSoundEffectsEnabled(false);

        seekSound.setProgress(audio.getSoundVolume());
        seekMusic.setProgress(audio.getMusicVolume());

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

        if (switchSwapControls != null) {
            switchSwapControls.setSoundEffectsEnabled(false);
            switchSwapControls.setChecked(prefs.getBoolean(KEY_SWAP_CONTROLS, false));
            switchSwapControls.setOnCheckedChangeListener((buttonView, isChecked) -> {
                prefs.edit().putBoolean(KEY_SWAP_CONTROLS, isChecked).apply();
                playClickSound();
            });
        }

        addClickEffect(btnClose);
        btnClose.setOnClickListener(v -> {
            playClickSound();
            dialog.dismiss();
        });

        addClickEffect(btnHelp);
        btnHelp.setOnClickListener(v -> {
            playClickSound();
            showHowToPlayDialog();
        });

        dialog.show();
    }

    private void showHowToPlayDialog() {
        Dialog helpDialog = new Dialog(this);
        helpDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        helpDialog.setContentView(R.layout.dialog_how_to_play);

        if (helpDialog.getWindow() != null) {
            helpDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        ImageButton btnClose = helpDialog.findViewById(R.id.btn_close_how_to_play);
        if (btnClose != null) {
            btnClose.setSoundEffectsEnabled(false);
            addClickEffect(btnClose);
            btnClose.setOnClickListener(v -> {
                playClickSound();
                helpDialog.dismiss();
            });
        }

        helpDialog.show();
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
}