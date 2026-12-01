package com.appengers.climatechangegameapp.gameplay;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import com.appengers.climatechangegameapp.Scene;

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
    protected Bitmap sprite;

    protected Collider collider;
    protected boolean isVisible = true;

    public GameObject(){}

    public void init(){

    }

    public void update(float deltaTime){

    }

    public void draw(Canvas canvas, Paint paint)
    {
        if (isVisible) {
            RectF destination = new RectF(x, y, x + width, y + height);
            canvas.drawBitmap(sprite, null, destination, paint);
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

    public Bitmap getSprite() {
        return sprite;
    }

    public boolean isVisible() {
        return isVisible;
    }

    public void setVisible(boolean visible) {
        isVisible = visible;
    }
}
