package com.appengers.climatechangegameapp;

import android.graphics.Bitmap;

import com.appengers.climatechangegameapp.gameplay.GameObject;

import java.util.HashMap;

/**
 * The {@code SpriteHandler} handles storing all {@link Sprite}s that a {@link GameObject}
 * will use, with each {@link Sprite} having a String ID that is used to set the currentSprite stored via a
 * {@link HashMap} {@code HashMap<String, Sprite>}
 *
 * @author Sadra
 */
public class SpriteHandler {

    private HashMap<String, Sprite> sprites = new HashMap<>();
    private Sprite currentSprite;
    private boolean cropSprite = false;

    public SpriteHandler(){
        // default sprite so no crashes happen if the user forgets to create a new sprite
        currentSprite = new Sprite(SpriteManager.get("default_sprite_32.png"));
    }

    public void addSprite(String id, Sprite sprite){
        sprites.put(id, sprite);
    }

    public void removeSprite(String id){
        sprites.remove(id);
    }

    public void replaceSprite(String id, Sprite sprite){
        replaceSprite(id, id, sprite);
    }

    public void replaceSprite(String oldId, String newID, Sprite sprite){
        if (get(oldId) == currentSprite){
            currentSprite = sprite;
        }
        sprites.remove(oldId);
        sprites.put(newID, sprite);

    }

    public Sprite get(String id)
    {
        return sprites.get(id);
    }

    public Sprite getCurrentSprite() {
        return currentSprite;
    }

    public void setCurrentSprite(String id){
        currentSprite = get(id);
    }

    public String[] listSpriteNames()
    {
        return sprites.keySet().toArray(new String[0]);
    }

    public SpriteHandler getSpriteHandler(){
        return this;
    }

    public void setCropSprite(boolean cropSprite) {
        this.cropSprite = cropSprite;
    }
    public boolean getCropSprite(){
        return cropSprite;
    }
}
