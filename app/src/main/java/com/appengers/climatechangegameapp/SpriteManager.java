package com.appengers.climatechangegameapp;

import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import com.appengers.climatechangegameapp.gameplay.GameObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;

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

    public static synchronized Sprite getSprite(String assetPath){
        return new Sprite(get(assetPath));
    }

    public static synchronized Sprite[] getAnimationClip(String path){
        ArrayList<Sprite> animationClipSprites = new ArrayList<>();
        try {
            String[] files = assetManager.list(path);

            if (files == null || files.length == 0){
                throw new IllegalArgumentException("Animation folder is empty: " + path);
            }

            // sort array so that the first sprite comes first
            Arrays.sort(files);

            for (String file : files){
                // using locale.root to prevent language problems
                String name = file.toLowerCase(Locale.ROOT);

                // ignore files that are not images
                if (name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg") ||
                        name.endsWith(".webp")){

                    animationClipSprites.add(new Sprite(path + "/" + file));
                }
            }

            return animationClipSprites.toArray(new Sprite[0]);

        } catch (IOException e){
            System.out.println("Failed to open animation clip folder");
        }


        return null;
    }

    public static synchronized void clear() {
        sprites.clear();
        assetSprites.clear();
    }


}
