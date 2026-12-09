package com.appengers.climatechangegameapp;

import android.content.Intent;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.SwitchCompat;

public class MainMenuActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private MediaPlayer bgMusicPlayer;
    private int soundVolume = 80;
    private int musicVolume = 70;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_menu);

        // 1. Load saved settings from SharedPreferences
        prefs = getSharedPreferences("GameSettings", MODE_PRIVATE);
        soundVolume = prefs.getInt("sound_volume", 80);
        musicVolume = prefs.getInt("music_volume", 70);

        // 2. Start background music if res/raw/menu_music exists
        setupBackgroundMusic();

        // 3. Find all four buttons
        ImageButton playButton = findViewById(R.id.play_button);
        ImageButton continueButton = findViewById(R.id.continue_button);
        ImageButton optionsButton = findViewById(R.id.options_button);
        ImageButton exitButton = findViewById(R.id.exit_button);

        playButton.setSoundEffectsEnabled(false);
        continueButton.setSoundEffectsEnabled(false);
        optionsButton.setSoundEffectsEnabled(false);
        exitButton.setSoundEffectsEnabled(false);

        // 4. Give them the bouncy click effect
        addClickEffect(playButton);
        addClickEffect(continueButton);
        addClickEffect(optionsButton);
        addClickEffect(exitButton);

        // 5. Set what happens when each button is clicked

        // Goes to the game
        playButton.setOnClickListener(v -> {
            playClickSound();
            Intent intent = new Intent(this, GameActivity.class);
            startActivity(intent);
        });

        continueButton.setOnClickListener(v -> {
            playClickSound();
            // Load saved game here later
        });

        optionsButton.setOnClickListener(v -> {
            playClickSound();
            showOptionsDialog();
        });

        exitButton.setOnClickListener(v -> {
            playClickSound();
            finish(); // Closes the app cleanly
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bgMusicPlayer != null && !bgMusicPlayer.isPlaying() && musicVolume > 0) {
            bgMusicPlayer.start();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (bgMusicPlayer != null && bgMusicPlayer.isPlaying()) {
            bgMusicPlayer.pause();
        }
    }

    @Override
    protected void onDestroy() {
        if (bgMusicPlayer != null) {
            bgMusicPlayer.stop();
            bgMusicPlayer.release();
            bgMusicPlayer = null;
        }
        super.onDestroy();
    }

    private void setupBackgroundMusic() {
        // Safely checks if you added menu_music.mp3 inside res/raw/
        int musicResId = getResources().getIdentifier("menu_music", "raw", getPackageName());
        if (musicResId != 0) {
            bgMusicPlayer = MediaPlayer.create(this, musicResId);
            if (bgMusicPlayer != null) {
                bgMusicPlayer.setLooping(true);
                float vol = musicVolume / 100f;
                bgMusicPlayer.setVolume(vol, vol);
                bgMusicPlayer.start();
            }
        }
    }

    private void playClickSound() {
        if (soundVolume > 0) {
            try {
                // Uses Android's built-in click sound scaled to your Sound slider
                AudioManager audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
                if (audioManager != null) {
                    float vol = soundVolume / 100f;
                    audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK, vol);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void showOptionsDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_options);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        // 1. Find the views FIRST
        ImageButton btnClose = dialog.findViewById(R.id.btn_close_options);
        SeekBar seekSound = dialog.findViewById(R.id.seekbar_sound);
        SeekBar seekMusic = dialog.findViewById(R.id.seekbar_music);
        AppCompatButton btnHelp = dialog.findViewById(R.id.btn_help);

        // Turn off Android's built-in tap sound
        btnClose.setSoundEffectsEnabled(false);
        btnHelp.setSoundEffectsEnabled(false);

        // 2. Load saved positions onto the sliders and switch SECOND
        seekSound.setProgress(soundVolume);
        seekMusic.setProgress(musicVolume);

        // 3. Save Sound slider immediately when dragged
        seekSound.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    soundVolume = progress;
                    prefs.edit().putInt("sound_volume", soundVolume).commit();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                playClickSound();
            }
        });

        // 4. Save Music slider immediately when dragged
        seekMusic.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    musicVolume = progress;
                    prefs.edit().putInt("music_volume", musicVolume).commit();
                    if (bgMusicPlayer != null) {
                        float vol = musicVolume / 100f;
                        bgMusicPlayer.setVolume(vol, vol);
                    }
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // 5. Close and Help buttons
        addClickEffect(btnClose);
        btnClose.setOnClickListener(v -> {
            playClickSound();
            dialog.dismiss();
        });

        addClickEffect(btnHelp);
        btnHelp.setOnClickListener(v -> {
            playClickSound();
            Toast.makeText(this, "How to Play coming soon!", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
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