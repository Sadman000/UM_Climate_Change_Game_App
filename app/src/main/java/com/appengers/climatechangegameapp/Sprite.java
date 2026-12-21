package com.appengers.climatechangegameapp;

import android.graphics.Bitmap;

import androidx.core.graphics.BitmapKt;

/**
 *
 * The {@code Sprite} class is used to store an image, using {@link Bitmap} internally and is the data structure
 * used to display images.
 *
 * @author Sadra
 */
public class Sprite {
    private Bitmap bitmap;
    private int width;
    private int height;


    /**
     *
     * @param path - filepath of the image in the assets folder (don't write "assets/")
     */
    public Sprite(String path){
        bitmap = SpriteManager.get(path);
        width = bitmap.getWidth();
        height = bitmap.getHeight();
    }

    public Sprite(Bitmap bitmap){
        this.bitmap = bitmap;
        width = bitmap.getWidth();
        height = bitmap.getHeight();
    }

    public Bitmap getBitmap() {
        return bitmap;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
