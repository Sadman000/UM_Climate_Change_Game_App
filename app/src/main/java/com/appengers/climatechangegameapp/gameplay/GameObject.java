package com.appengers.climatechangegameapp.gameplay;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import com.appengers.climatechangegameapp.AnimationHandler;
import com.appengers.climatechangegameapp.AnimationManager;
import com.appengers.climatechangegameapp.CollisionManager;
import com.appengers.climatechangegameapp.Scene;
import com.appengers.climatechangegameapp.Sprite;
import com.appengers.climatechangegameapp.SpriteHandler;

/**
 * The GameObject class is the base class for all objects that appear in a {@link Scene}. It must be
 * inherited.
 *
 * @author Sadra
 */
public abstract class GameObject {
    protected float x;
    protected float y;
    protected float width;
    protected float height;
    protected SpriteHandler spriteHandler = new SpriteHandler();
    protected AnimationHandler animationHandler;

    protected Collider collider;
    protected boolean isVisible = true;

    public GameObject(){}

    public void init(){

    }

    public void update(float deltaTime){

    }

    public void draw(Canvas canvas, Paint paint)
    {
        Bitmap bitmap;
        if (isVisible) {
            // if an animation is playing, draw the sprite from the animation. Otherwise,
            // draw the current sprite
            if (animationHandler != null && animationHandler.isPlaying()){
                bitmap = animationHandler.getCurrentAnimationFrame().getBitmap();
            } else {
                bitmap = spriteHandler.getCurrentSprite().getBitmap();
            }
            RectF destination = new RectF(x, y, x + width, y + height);
            canvas.drawBitmap(bitmap, null, destination, paint);

        }

        // collider outlines are drawn even if the gameobject is hidden
        if (collider != null && collider.getDrawOutline()){
            RectF d = new RectF(collider.getX(), collider.getY(),
                    collider.getX() + collider.getWidth(), collider.getY() + collider.getHeight());
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3f);
            canvas.drawRect(d, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setStrokeWidth(0f);
        }
    }

    public float getX(){
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public Collider getCollider() {
        return collider;
    }

    public Sprite getSprite() {
        if (animationHandler != null && animationHandler.isPlaying()){
            return animationHandler.getCurrentAnimationFrame();
        } else{
            return spriteHandler.getCurrentSprite();
        }
    }

    public boolean isVisible() {
        return isVisible;
    }

    public void setVisible(boolean visible) {
        isVisible = visible;
    }

    public void setX(float x) {
        this.x = x;
    }

    public void setY(float y) {
        this.y = y;
    }

    public void setPos(float x, float y){
        this.x = x;
        this.y = y;
    }

    public void setCollider(){
        setCollider(width, height, 0, 0, false, false);
    }

    public void setCollider(boolean isStatic, boolean isTrigger){
        setCollider(width, height, 0, 0, isStatic, isTrigger);
    }

    public void setCollider(float width, float height, float offsetX,
                            float offsetY, boolean isStatic, boolean isTrigger){

        // remove any old collider
        removeCollider();
        // create new collider
        collider = new Collider(this, width, height, offsetX, offsetY, isStatic, isTrigger);
    }

    public void removeCollider(){
        CollisionManager.removeCollider(collider);
        collider = null;
    }

    public boolean setAnimationHandler() {
        if (animationHandler == null){
            this.animationHandler = new AnimationHandler();
        }
        return AnimationManager.addAnimationHandler(animationHandler);
    }

    public boolean removeAnimationHandler(){
        if (animationHandler == null){
            return false;
        } else {
            AnimationManager.removeAnimationHandler(animationHandler);
            animationHandler = null;
            return true;
        }
    }
}
