package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.SpriteManager;
import com.appengers.climatechangegameapp.gameplay.GameObject;

/** A reusable sprite prop. Dimensions and collider offsets are in game pixels. */
public class SizedSceneObject extends GameObject {
    private final String assetPath;
    private final float[] box;

    public SizedSceneObject(String assetPath, float x, float y, float width, float height) {
        this(assetPath, x, y, new float[]{width, height});
    }

    public SizedSceneObject(String assetPath, float x, float y, float width, float height,
                            float colliderWidth, float colliderHeight, float offsetX, float offsetY) {
        this(assetPath, x, y, new float[]{width, height, colliderWidth, colliderHeight, offsetX, offsetY});
    }

    protected SizedSceneObject(String assetPath, float x, float y, float[] dimensions) {
        if (dimensions.length != 2 && dimensions.length != 6) throw new IllegalArgumentException("Expected 2 or 6 dimensions");
        this.assetPath = assetPath;
        setPos(x, y);
        width = dimensions[0];
        height = dimensions[1];
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Invalid sprite dimensions");
        box = dimensions.length == 6 ? dimensions.clone() : null;
    }

    @Override
    public void init() {
        spriteHandler.addSprite("default", SpriteManager.getSprite(assetPath));
        spriteHandler.setCurrentSprite("default");
        if (box != null) addCollider(box[2], box[3], box[4], box[5], true, false);
    }
}
