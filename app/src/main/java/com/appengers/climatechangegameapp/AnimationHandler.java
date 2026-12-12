package com.appengers.climatechangegameapp;

import com.appengers.climatechangegameapp.gameplay.GameObject;

import java.util.HashMap;

/**
 *
 * The {@code AnimationHandler} class stores all {@link AnimationClip}s for a {@link GameObject} and
 * handles the playing and stopping of an animation clip.
 *
 * @author Sadra
 */

public class AnimationHandler {

    private final HashMap<String, AnimationClip> animationClips = new HashMap<>();
    private AnimationClip currentAnimationClip;

    private int currentFrameIndex = 0;

    private boolean playing = false;
    private boolean looped = false;
    private Sprite currentAnimationFrame;

    private float elapsedTime = 0;

    private float playbackSpeed = 1f;

    public AnimationHandler(){}

    public void update(float deltatime)
    {
        if (!playing || currentAnimationClip == null){
            return;
        }

        elapsedTime += deltatime * playbackSpeed;

        // use a while loop incase the game freezes
        while (elapsedTime >= currentAnimationClip.getFrameDuration()){
            elapsedTime -= currentAnimationClip.getFrameDuration();
            currentFrameIndex++;

            if (currentFrameIndex >= currentAnimationClip.getFrameCount()){
                currentFrameIndex = 0;
                if (!looped){
                    stopClip();
                    return;
                }
            }
            currentAnimationFrame = currentAnimationClip.getFrame(currentFrameIndex);
        }

    }

    public void addAnimationClip(String id, AnimationClip animationClip){
        animationClips.put(id, animationClip);
    }

    public void removeAnimationClip(String id){
        animationClips.remove(id);
    }

    public void playClip(String id, boolean looped)
    {

        AnimationClip clip = animationClips.get(id);

        if (clip == null){
            throw new IllegalArgumentException("Clip: " + id + " is not found");
        }

        if(playing && clip == currentAnimationClip && this.looped == looped){
            return;
        }

        stopClip();

        this.looped = looped;
        currentAnimationClip = clip;
        currentAnimationFrame = currentAnimationClip.getFrame(currentFrameIndex);

        playing = true;
    }

    public void stopClip(){
        currentFrameIndex = 0;
        elapsedTime = 0;
        currentAnimationClip = null;
        currentAnimationFrame = null;
        playing = false;
    }

    public Sprite getCurrentAnimationFrame() {
        return currentAnimationFrame;
    }

    public boolean isPlaying() {
        return playing;
    }

    public void setPlaybackSpeed(float playbackSpeed){
        this.playbackSpeed = playbackSpeed;
    }

    public float getPlaybackSpeed(){
        return playbackSpeed;
    }
}
