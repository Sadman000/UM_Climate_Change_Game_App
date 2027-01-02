package com.appengers.climatechangegameapp;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.Toast;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.SwitchCompat;

import com.appengers.climatechangegameapp.audio.GameAudio;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueManager;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueView;

import android.content.SharedPreferences;
import android.util.TypedValue;
import androidx.constraintlayout.widget.ConstraintLayout;

public class GameActivity extends AppCompatActivity {

    private static GameActivity instance;
    public static final String EXTRA_LOAD_SAVE = "load_save";

    private GameView gameView;
    private ImageButton pauseButton;
    private ImageButton interactButton;
    private JoystickView joystick;

    private DialogueView dialogueView;

    private GameAudio audio;
    private SharedPreferences prefs;

    private Dialog pauseDialog;
    private Dialog optionsDialog;
    private boolean pauseOnReturn = false;
    private OnBackInvokedCallback backCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        instance = this;

        gameView = findViewById(R.id.gameView);

        audio = GameAudio.get(this);

        pauseButton = findViewById(R.id.pauseButton);
        joystick = findViewById(R.id.joystick);

        // Add prefs and apply the saved layout
        prefs = getSharedPreferences(MainMenuActivity.PREFS_NAME, MODE_PRIVATE);
        interactButton = findViewById(R.id.interactButton);
        applyControlLayout(prefs.getBoolean(MainMenuActivity.KEY_SWAP_CONTROLS, false));


        pauseButton.setSoundEffectsEnabled(false);
        addClickEffect(pauseButton);

        dialogueView = findViewById(R.id.dialogueView);
        DialogueManager.attach(dialogueView);
        // a held joystick shouldn't stay active underneath a dialogue
        dialogueView.setOnDialogueStateChangedListener(running -> {
            if (running) {
                joystick.reset();
            }
        });
        UI.attach(findViewById(R.id.gameUI));

        interactButton = findViewById(R.id.interactButton);

        dialogueView.setOnDialogueStateChangedListener(isRunning -> {
            if (isRunning) {
                joystick.reset();
                joystick.setVisibility(View.GONE);
                interactButton.setVisibility(View.GONE);
            } else {
                joystick.setVisibility(View.VISIBLE);
                interactButton.setVisibility(View.VISIBLE);
            }
        });

        UI.attach(findViewById(R.id.gameUI));

        pauseButton.setOnClickListener(v -> {
            playClickSound();
            pauseGame();
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                pauseGame();
            }
        });
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            backCallback = this::pauseGame;
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_OVERLAY, backCallback);
        }

        ImageButton interactButton = findViewById(R.id.interactButton);
        interactButton.setSoundEffectsEnabled(false);
        addClickEffect(interactButton);
        interactButton.setOnClickListener(v -> {
            playClickSound();
            Input.setIsInteractKeyPressed(true);
        });


        joystick.setOnMoveListener((x, y) -> {
            Input.setDirX(x);
            Input.setDirY(y);
        });

        boolean recreated = savedInstanceState != null;
        gameView.init(this, recreated || getIntent().getBooleanExtra(EXTRA_LOAD_SAVE, false));
        pauseOnReturn = recreated;


    }

    private void applyControlLayout(boolean swapControls) {
        ConstraintLayout.LayoutParams joyParams =
                (ConstraintLayout.LayoutParams) joystick.getLayoutParams();
        ConstraintLayout.LayoutParams interactParams =
                (ConstraintLayout.LayoutParams) interactButton.getLayoutParams();

        int joyMargin = dpToPx(24);
        int interactMargin = dpToPx(28);

        if (swapControls) {
            joyParams.startToStart = ConstraintLayout.LayoutParams.UNSET;
            joyParams.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
            joyParams.setMarginStart(0);
            joyParams.setMarginEnd(joyMargin);

            interactParams.endToEnd = ConstraintLayout.LayoutParams.UNSET;
            interactParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
            interactParams.setMarginEnd(0);
            interactParams.setMarginStart(interactMargin);
        } else {
            joyParams.endToEnd = ConstraintLayout.LayoutParams.UNSET;
            joyParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
            joyParams.setMarginEnd(0);
            joyParams.setMarginStart(joyMargin);

            interactParams.startToStart = ConstraintLayout.LayoutParams.UNSET;
            interactParams.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
            interactParams.setMarginStart(0);
            interactParams.setMarginEnd(interactMargin);
        }

        joystick.setLayoutParams(joyParams);
        interactButton.setLayoutParams(interactParams);
        joystick.reset();
    }

    private int dpToPx(int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics()));
    }

    private void pauseGame() {
        if (gameView.isUserPaused()) {
            return;
        }
        gameView.togglePause();
        joystick.reset();
        Input.setIsInteractKeyPressed(false);
        showPauseDialog();

    }

    private void goToMainMenu() {
        Intent intent = new Intent(this, MainMenuActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void showPauseDialog() {
        if (pauseDialog != null && pauseDialog.isShowing()) {
            return;
        }
        pauseDialog = new Dialog(this);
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
                goToMainMenu();
            });
        }

        pauseDialog.show();
    }

    private void showOptionsDialog() {
        Dialog dialog = new Dialog(this);
        optionsDialog = dialog;
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_options);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        ImageButton btnClose = dialog.findViewById(R.id.btn_close_options);
        SeekBar seekSound = dialog.findViewById(R.id.seekbar_sound);
        SeekBar seekMusic = dialog.findViewById(R.id.seekbar_music);

        // Wire up the toggle switch
        SwitchCompat switchSwapControls = dialog.findViewById(R.id.switch_swap_controls);
        if (switchSwapControls != null) {
            switchSwapControls.setSoundEffectsEnabled(false);
            switchSwapControls.setChecked(prefs.getBoolean(MainMenuActivity.KEY_SWAP_CONTROLS, false));
            switchSwapControls.setOnCheckedChangeListener((buttonView, isChecked) -> {
                prefs.edit().putBoolean(MainMenuActivity.KEY_SWAP_CONTROLS, isChecked).apply();
                applyControlLayout(isChecked);
                playClickSound();
            });
        }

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
                showHowToPlayDialog();
            });
        }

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
        if (pauseOnReturn) {
            pauseOnReturn = false;
            pauseGame();
        }
        gameView.onAppResume();
        audio.playMusic(GameAudio.GAME_MUSIC);
    }

    @Override
    protected void onPause() {
        pauseOnReturn = !isFinishing() && !gameView.isUserPaused();
        gameView.onAppPause();
        SaveManager.save(this);
        joystick.reset();
        Input.setIsInteractKeyPressed(false);
        audio.pauseMusic();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (instance == this) instance = null;
        if (backCallback != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(backCallback);
        }
        if (pauseDialog != null) pauseDialog.dismiss();
        if (optionsDialog != null) optionsDialog.dismiss();
        DialogueManager.detach(dialogueView);
        UI.detach(findViewById(R.id.gameUI));
        super.onDestroy();
    }

    public static void showEndOfStoryPopup() {
        GameActivity activity = instance;
        if (activity == null || activity.isFinishing()) {
            return;
        }
        activity.runOnUiThread(() -> {
            if (!activity.gameView.isUserPaused()) {
                activity.gameView.togglePause();
            }
            activity.joystick.reset();
            Input.setIsInteractKeyPressed(false);

            Dialog endDialog = new Dialog(activity);
            endDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            endDialog.setContentView(R.layout.dialog_end_of_story);
            endDialog.setCancelable(false);

            if (endDialog.getWindow() != null) {
                endDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            AppCompatButton btnExplore = endDialog.findViewById(R.id.btn_end_keep_exploring);
            AppCompatButton btnMainMenu = endDialog.findViewById(R.id.btn_end_main_menu);

            if (btnExplore != null) {
                btnExplore.setSoundEffectsEnabled(false);
                activity.addClickEffect(btnExplore);
                btnExplore.setOnClickListener(v -> {
                    activity.playClickSound();
                    endDialog.dismiss();
                    if (activity.gameView.isUserPaused()) {
                        activity.gameView.togglePause();
                    }
                });
            }

            if (btnMainMenu != null) {
                btnMainMenu.setSoundEffectsEnabled(false);
                activity.addClickEffect(btnMainMenu);
                btnMainMenu.setOnClickListener(v -> {
                    activity.playClickSound();
                    endDialog.dismiss();
                    SaveManager.clear(activity);
                    activity.goToMainMenu();
                });
            }

            endDialog.show();
        });
    }
}