package com.appengers.climatechangegameapp;

import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.appengers.climatechangegameapp.gameplay.GameObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

/**
 * The SpriteManager allows for any class to access the resources folder regardless of whether
 * it has the Context or not. This is useful for many {@link GameObject} classes and {@link Scene}s
 * that require a {@link Bitmap} image.
 *
 * @author Sadra
 */
public class SpriteManager {
    private static Resources resources;
    private static AssetManager assetManager;
    private static HashMap<Integer, Bitmap> sprites = new HashMap<>();
    private static HashMap<String, Bitmap> assetSprites = new HashMap<>();

    public static void init(Context context){
        resources = context.getApplicationContext().getResources();
        assetManager = context.getApplicationContext().getAssets();
    }

    // synchronized prevents race conditions
    public static synchronized Bitmap get(int resourceId)
    {
        // try and load the sprite. If it fails, load the sprite from Resources and place it into the
        // hashmap for later use

        Bitmap sprite = sprites.get(resourceId);

        if (sprite == null){
            if (resources == null){
                throw new IllegalStateException("Sprite Manager not initialized");
            }

            sprite = BitmapFactory.decodeResource(resources, resourceId);

            if (sprite == null){
                throw new IllegalStateException("Couldn't load Sprite: " + resourceId);
            }

            sprites.put(resourceId, sprite);
        }

        return sprite;
    }

    public static synchronized Bitmap get(String assetPath)
    {
        Bitmap sprite = assetSprites.get(assetPath);

        if (sprite == null){
            if (assetManager == null) {
                throw new IllegalStateException("Sprite Manager not Initialized!");
            }

            try(InputStream inputStream = assetManager.open(assetPath))
            {
                sprite = BitmapFactory.decodeStream(inputStream);

                if (sprite == null) {
                    throw new IllegalStateException("Couldn't decode Sprite: " + assetPath);
                }
                assetSprites.put(assetPath, sprite);
            } catch (IOException e) {
                throw new IllegalStateException(
                        "Couldn't load Sprite: " + assetPath, e
                );
            }
        }

        return sprite;
    }

    public static synchronized void clear() {
        sprites.clear();
        assetSprites.clear();
    }


}
