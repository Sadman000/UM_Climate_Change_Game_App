package com.appengers.climatechangegameapp;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.appengers.climatechangegameapp.gameplay.GameObject;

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
    private static HashMap<Integer, Bitmap> sprites = new HashMap<>();

    public static void init(Context context){
        resources = context.getApplicationContext().getResources();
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

    public static synchronized void clear() {
        sprites.clear();
    }


}
