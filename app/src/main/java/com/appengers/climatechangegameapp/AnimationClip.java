package com.appengers.climatechangegameapp;

import java.io.File;

/**
 * The {@code AnimationClip} class stores a series of {@link Sprite}s with a set fps (default 24fps)
 * which can be played via the {@link AnimationHandler} class.
 *
 * @author Sadra
 */
public class AnimationClip {
    private Sprite[] sprites;
    private float fps;

    public AnimationClip(String folderPath){
        this(folderPath, 24);
    }

    /**
     * Creates an {@code AnimationClip}, loading images in a given folder via {@link SpriteManager}
     * and storing them in an array
     * @param folderPath The filepath of the folder inside the assets folder where the images of the
     *                   animation are stored
     * @param fps How many frames of the animation that should play in one second.
     */
    public AnimationClip(String folderPath, int fps){

        sprites = SpriteManager.getAnimationClip(folderPath);
        if (sprites == null || sprites.length == 0){
            throw new IllegalArgumentException("No animation frames found in: " +
                    folderPath + " folder");
        }

        this.fps = fps;
        if (fps <= 0){
            throw new IllegalArgumentException("fps cannot be less than or equal to zero!");
        }
    }

    public Sprite getFrame(int index) {
        return sprites[index];
    }

    public int getFrameCount(){
        return sprites.length;
    }

    public float getFrameDuration(){
        return 1f / fps;
    }

    public float getFps() {
        return fps;
    }
}
