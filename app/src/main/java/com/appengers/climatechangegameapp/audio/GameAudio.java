package com.appengers.climatechangegameapp.audio;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;

public class GameAudio {

    public static final String MENU_MUSIC = "menu_music";
    public static final String GAME_MUSIC = "game_music";

    private static GameAudio instance;

    private final Context appContext;
    private final SharedPreferences prefs;

    private MediaPlayer musicPlayer;
    private int currentTrack = 0;
    private int soundVolume;
    private int musicVolume;

    private GameAudio(Context context) {
        appContext = context.getApplicationContext();
        prefs = appContext.getSharedPreferences("GameSettings", Context.MODE_PRIVATE);
        soundVolume = prefs.getInt("sound_volume", 80);
        musicVolume = prefs.getInt("music_volume", 70);
    }

    public static synchronized GameAudio get(Context context) {
        if (instance == null) {
            instance = new GameAudio(context);
        }
        return instance;
    }

    public void playMusic(String trackName) {
        int trackId = appContext.getResources().getIdentifier(trackName, "raw", appContext.getPackageName());
        if (trackId == 0) {
            stopMusic();
            return;
        }

        if (trackId == currentTrack && musicPlayer != null) {
            resumeMusic();
            return;
        }

        stopMusic();
        musicPlayer = MediaPlayer.create(appContext, trackId);
        if (musicPlayer == null) {
            return;
        }
        currentTrack = trackId;
        musicPlayer.setLooping(true);
        updatePlayerVolume();
        if (musicVolume > 0) {
            musicPlayer.start();
        }
    }

    public void pauseMusic() {
        if (musicPlayer != null && musicPlayer.isPlaying()) {
            musicPlayer.pause();
        }
    }

    public void resumeMusic() {
        if (musicPlayer != null && !musicPlayer.isPlaying() && musicVolume > 0) {
            musicPlayer.start();
        }
    }

    public void stopMusic() {
        if (musicPlayer != null) {
            musicPlayer.stop();
            musicPlayer.release();
            musicPlayer = null;
        }
        currentTrack = 0;
    }

    public int getMusicVolume() {
        return musicVolume;
    }

    public int getSoundVolume() {
        return soundVolume;
    }

    public void setMusicVolume(int volume) {
        musicVolume = volume;
        prefs.edit().putInt("music_volume", musicVolume).apply();
        updatePlayerVolume();

        if (musicVolume == 0) {
            pauseMusic();
        } else {
            resumeMusic();
        }
    }

    public void setSoundVolume(int volume) {
        soundVolume = volume;
        prefs.edit().putInt("sound_volume", soundVolume).apply();
    }

    private void updatePlayerVolume() {
        if (musicPlayer != null) {
            float vol = musicVolume / 100f;
            musicPlayer.setVolume(vol, vol);
        }
    }

    public void playClick() {
        if (soundVolume == 0) {
            return;
        }
        AudioManager audioManager = (AudioManager) appContext.getSystemService(Context.AUDIO_SERVICE);
        if (audioManager != null) {
            audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK, soundVolume / 100f);
        }
    }
}
