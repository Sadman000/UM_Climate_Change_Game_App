package com.appengers.climatechangegameapp.gameplay;

/**
 * The collider class will handle all collisions in the game. The Collider class will only handle box
 * collisions for now
 */
public class Collider {
    private GameObject parent; // the parent gameobject that owns the collider
    // starting X position of the collider relative to the parent's X position
    private float offsetX;
    // starting Y position of the collider relative to the parent's Y position
    private float offsetY;
    private float width;
    private float height;

    public Collider(GameObject parent){
        this.parent = parent;
        width = parent.getWidth();
        height = parent.getHeight();
    }

    public Collider(GameObject parent, float width, float height, float offsetX, float offsetY){
        this.parent = parent;
        this.width = width;
        this.height = height;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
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
        float x = parent.getX() + offsetX;
        float y = parent.getY() + offsetY;

        float cx = c.getParent().getX() + c.getOffsetX();
        float cy = c.getParent().getY() + c.getOffsetY();

        if (x + width >= cx && cx + c.getWidth() >= x){
            if (y + height >= cy && cy + c.getHeight() >= y){
                return true;
            }
        }
        return false;

    }

    public GameObject getParent() {
        return parent;
    }

    public float getOffsetX() {
        return offsetX;
    }

    public float getOffsetY() {
        return offsetY;
    }

    public float getX(){
        return parent.getX() + offsetX;
    }

    public float getY(){
        return parent.getY() + offsetY;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }
}
