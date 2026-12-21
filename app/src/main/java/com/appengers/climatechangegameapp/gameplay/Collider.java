package com.appengers.climatechangegameapp.gameplay;

import com.appengers.climatechangegameapp.CollisionManager;

/**
 * The collider class will handle all collisions in the game. The Collider class will only handle box
 * collisions for now
 */
public class Collider {
    private GameObject parentGameObject; // gameobject the collider belongs too
    private ColliderGroup parent; // the ColliderGroup the collider belongs too
    // starting X position of the collider relative to the parent's X position
    private float offsetX;
    // starting Y position of the collider relative to the parent's Y position
    private float offsetY;
    private float width;
    private float height;

    // static colliders will not check for collisions against other colliders, as they don't move.
    // other colliders will perform checks against them instead. Default is false
    private boolean isStatic;

    // sometimes you wish for a collider to not physically block another gameobject but to act as a trigger
    // for example walking into a door that brings you to a room or collecting an object. In this case,
    // the collider should be set to a trigger.
    private boolean isTrigger;

    private boolean drawOutline = false;

    public Collider(GameObject parent){
        this(parent, parent.getWidth(), parent.getHeight(), 0, 0, false, false);
    }

    public Collider(GameObject parent, boolean isStatic, boolean isTrigger){
        this(parent, parent.getWidth(), parent.getHeight(), 0, 0, isStatic, isTrigger);
    }

    public Collider(GameObject parent, float width, float height, float offsetX,
                    float offsetY, boolean isStatic, boolean isTrigger){
        this.parentGameObject = parent;
        this.parent = parent.getColliderGroup();
        this.width = width;
        this.height = height;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.isStatic = isStatic;
        this.isTrigger = isTrigger;
        CollisionManager.addCollider(this);
    }


    /**
     * This method is uses to check whether two colliders are actively colliding with one another.
     * For example: {@code gameObjA.getCollider().isCollidingWith(gameObjB.getCollider())}
     *
     * @param c is the collider you are checking collisions with
     * @return {@code true} if there is an active collision and {@code false} otherwise
     */
    public boolean isCollidingWith(Collider c)
    {
        float x = parentGameObject.getX() + offsetX;
        float y = parentGameObject.getY() + offsetY;

        float cx = c.getParentGameObject().getX() + c.getOffsetX();
        float cy = c.getParentGameObject().getY() + c.getOffsetY();

        if (x + width >= cx && cx + c.getWidth() >= x){
            if (y + height >= cy && cy + c.getHeight() >= y){
                return true;
            }
        }
        return false;

    }

    public GameObject getParentGameObject() {
        return parentGameObject;
    }

    public ColliderGroup getParent() {
        return parent;
    }

    public float getOffsetX() {
        return offsetX;
    }

    public float getOffsetY() {
        return offsetY;
    }

    public float getX(){
        return parentGameObject.getX() + offsetX;
    }

    public float getY(){
        return parentGameObject.getY() + offsetY;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public boolean isStatic() {
        return isStatic;
    }

    public void setStatic(boolean isStatic) {
        this.isStatic = isStatic;
    }

    public boolean isTrigger() {
        return isTrigger;
    }

    public void setTrigger(boolean trigger) {
        isTrigger = trigger;
    }

    public void setDrawOutline(boolean drawOutline) {
        this.drawOutline = drawOutline;
    }

    public boolean getDrawOutline(){
        return drawOutline;
    }
}
