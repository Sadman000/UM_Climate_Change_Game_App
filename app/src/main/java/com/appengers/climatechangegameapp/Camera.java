package com.appengers.climatechangegameapp;

/**
 * The Camera class follows the player around and shows only a snippet of the entire scene, so that
 * scrolling is possible
 *
 * @author Sadra
 */
public class Camera {

    private float x;
    private float y;
    private int viewportWidth;
    private int viewportHeight;

    public Camera(int viewportWidth, int viewportHeight){
        this.viewportWidth = viewportWidth;
        this.viewportHeight = viewportHeight;
    }

    public void follow(float targetX, float targetY, int sceneWidth, int sceneHeight){

        // centers the camera on the target
        x = targetX - viewportWidth / 2f;
        y = targetY - viewportHeight / 2f;

        // prevent the camera from leaving the map
        x = Math.max(0, Math.min(x, sceneWidth - viewportWidth));
        y = Math.max(0, Math.min(y, sceneHeight - viewportHeight));
    }

    public float getX(){
        return x;
    }
    public float getY(){
        return y;
    }

    public float getViewportWidth() {
        return viewportWidth;
    }

    public float getViewportHeight() {
        return viewportHeight;
    }

    public void setViewportSize(int width, int height)
    {
        viewportWidth = width;
        viewportHeight = height;
    }
}
