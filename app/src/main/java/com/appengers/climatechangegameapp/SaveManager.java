package com.appengers.climatechangegameapp;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Saves and loads game progress (current scene and player position) on the device.
 *
 * @author Mujahid
 */
public class SaveManager {

    private static final String PREFS = "GameSave";
    private static final String KEY_HAS_SAVE = "has_save";
    private static final String KEY_SCENE = "scene";
    private static final String KEY_PLAYER_X = "player_x";
    private static final String KEY_PLAYER_Y = "player_y";
    private static final String KEY_SAVED_AT = "saved_at";

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean hasSave(Context context) {
        return prefs(context).getBoolean(KEY_HAS_SAVE, false);
    }

    public static void save(Context context) {
        String scene = SceneManager.getCurrentSceneName();
        if (scene == null) {
            return;
        }
        prefs(context).edit()
                .putBoolean(KEY_HAS_SAVE, true)
                .putString(KEY_SCENE, scene)
                .putFloat(KEY_PLAYER_X, PersistentData.playerX)
                .putFloat(KEY_PLAYER_Y, PersistentData.playerY)
                .putLong(KEY_SAVED_AT, System.currentTimeMillis())
                .apply();
    }

    public static SaveData load(Context context) {
        SharedPreferences p = prefs(context);
        if (!p.getBoolean(KEY_HAS_SAVE, false)) {
            return null;
        }
        return new SaveData(
                p.getString(KEY_SCENE, null),
                p.getFloat(KEY_PLAYER_X, 0),
                p.getFloat(KEY_PLAYER_Y, 0),
                p.getLong(KEY_SAVED_AT, 0));
    }

    public static void clear(Context context) {
        prefs(context).edit().clear().apply();
    }

    public static class SaveData {
        public final String scene;
        public final float playerX;
        public final float playerY;
        public final long savedAt;

        SaveData(String scene, float playerX, float playerY, long savedAt) {
            this.scene = scene;
            this.playerX = playerX;
            this.playerY = playerY;
            this.savedAt = savedAt;
        }
    }
}
