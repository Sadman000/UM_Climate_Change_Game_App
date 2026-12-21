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

    protected ColliderGroup colliderGroup;
    protected boolean isVisible = true;
    protected int renderLayer = 0;

    protected float opacity = 1f;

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
            int originalAlpha = paint.getAlpha();
            paint.setAlpha((int) opacity * 255); // set transparency of gameobject
            // scale the sprite image to the size of the scene according to its aspect ratio and
            // will crop later
            float scaleX = width / bitmap.getWidth();
            float scaleY = height / bitmap.getHeight();

            boolean crop = spriteHandler.getCropSprite();

            float scale = crop ? Math.max(scaleX, scaleY) : Math.min(scaleX, scaleY);

            float scaledWidth = bitmap.getWidth() * scale;
            float scaledHeight = bitmap.getHeight() * scale;

            RectF destination = new RectF(x, y, x + scaledWidth, y + scaledHeight);

            if (crop) {
                canvas.save();
                canvas.clipRect(x, y, x + width, y + height);
                canvas.drawBitmap(bitmap, null, destination, paint);
                canvas.restore();
            } else {
                canvas.drawBitmap(bitmap, null, destination, paint);
            }

            paint.setAlpha(originalAlpha);
        }

        // collider outlines are drawn even if the gameobject is hidden
        if (colliderGroup != null){
            for (Collider collider : colliderGroup.getColliders()){
                if (collider.getDrawOutline()){
                    RectF d = new RectF(collider.getX(), collider.getY(),
                            collider.getX() + collider.getWidth(), collider.getY() + collider.getHeight());
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(3f);
                    canvas.drawRect(d, paint);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setStrokeWidth(0f);
                }
            }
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

    public ColliderGroup getColliderGroup() {
        return colliderGroup;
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

    public Collider addCollider(){
        return addCollider(width, height, 0, 0, false, false);
    }

    public Collider addCollider(boolean isStatic, boolean isTrigger){
        return addCollider(width, height, 0, 0, isStatic, isTrigger);
    }

    public Collider addCollider(float width, float height, float offsetX,
                            float offsetY, boolean isStatic, boolean isTrigger){

        if (colliderGroup == null){
            colliderGroup = new ColliderGroup(this);
        }

        return colliderGroup.addCollider(this, width, height, offsetX, offsetY, isStatic, isTrigger);
    }

    public void removeColliders(){
        colliderGroup.removeColliders();
        colliderGroup = null;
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

    public AnimationHandler getAnimationHandler() {
        return animationHandler;
    }

    public SpriteHandler getSpriteHandler() {
        return spriteHandler;
    }

    public int getRenderLayer() {
        return renderLayer;
    }

    public void setRenderLayer(int renderLayer) {
        this.renderLayer = renderLayer;
    }

    /**
     * Get GameObject's current opacity
     * @return Opacity value between 0 and 1 where 0 is fully transparent and 1 is fully opaque
     */
    public float getOpacity() {
        return opacity;
    }

    /**
     * Set the opacity of the GameObject
     * @param opacity Value between 0 and 1 where 0 is fully transparent and 1 is fully opaque
     */
    public void setOpacity(float opacity) {
        if (opacity < 0){
            opacity = 0;
        }
        if (opacity > 1){
            opacity = 1;
        }
        this.opacity = opacity;
    }
}
