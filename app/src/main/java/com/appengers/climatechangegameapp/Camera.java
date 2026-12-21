package com.appengers.climatechangegameapp;

import com.appengers.climatechangegameapp.gameplay.GameObject;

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

    private GameObject target;

    private Scene parentScene;

    private boolean usingCustomViewport;

    Camera(Scene parentScene){
        viewportWidth = SceneManager.getGameViewportWidth();
        viewportHeight = SceneManager.getGameViewportHeight();
        this.parentScene = parentScene;
        usingCustomViewport = false;
    }
    public Camera(int viewportWidth, int viewportHeight, Scene parentScene){
        this.viewportWidth = viewportWidth;
        this.viewportHeight = viewportHeight;
        this.parentScene = parentScene;
        usingCustomViewport = true;
    }

    public void update()
    {
        if (!usingCustomViewport){
            viewportWidth = SceneManager.getGameViewportWidth();
            viewportHeight = SceneManager.getGameViewportHeight();
        }

        if (target != null){
            // centers the camera on the target
            x = target.getX() + target.getWidth()/2 - viewportWidth / 2f;
            y = target.getY() + target.getHeight()/2 - viewportHeight / 2f;
        }

        // prevent the camera from leaving the map
        x = Math.max(0, Math.min(x, parentScene.getSceneWidth() - viewportWidth));
        y = Math.max(0, Math.min(y, parentScene.getSceneHeight() - viewportHeight));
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
        if (width <= 0 || height <= 0){
            throw new IllegalArgumentException("Width and Height cannot be less than or equal to zero!");
        }

        viewportWidth = width;
        viewportHeight = height;
        usingCustomViewport = true;
    }

    public void setTarget(GameObject target) {
        this.target = target;
    }

    /**
     * Manually set the Camera's position
     * @param x X position
     * @param y Y position
     */
    public void setPos(float x, float y){
        this.x = x;
        this.y = y;
    }

    public void resetViewportSize(){
        viewportWidth = SceneManager.getGameViewportWidth();
        viewportHeight = SceneManager.getGameViewportHeight();
        usingCustomViewport = false;
    }

    /**
     * Used for static scenes where the whole scene should be in the viewport and
     * you don't want camera movement
     */
    public void fitToScene(){
        setViewportSize(parentScene.getSceneWidth(), parentScene.getSceneHeight());
        setTarget(null);
        setPos(0, 0);
    }
}
