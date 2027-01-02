package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.SpriteManager;
import com.appengers.climatechangegameapp.gameplay.GameObject;

import java.util.Locale;

/** Base class for directional props, with an optional collider. */
public abstract class SceneObject extends GameObject {

    protected final Direction dir;
    private final String assetFolder;
    private final String spriteName;

    private boolean hasCollider;
    private boolean staticCollider = true;
    private boolean triggerCollider = false;
    private float colliderWidth, colliderHeight, colliderOffsetX, colliderOffsetY;

    protected SceneObject(Direction dir, float x, float y, String assetFolder, String spriteName) {
        this.dir = dir;
        this.assetFolder = assetFolder;
        this.spriteName = spriteName;
        setPos(x, y);
    }

    protected final boolean isSideways() {
        return dir == Direction.LEFT || dir == Direction.RIGHT;
    }

    protected final void configure(float w, float h) {
        width = w;
        height = h;
        hasCollider = false;
    }

    protected final void configure(float w, float h, float cw, float ch, float ox, float oy) {
        configure(w, h);
        configureCollider(cw, ch, ox, oy, true, false);
    }

    protected final void configureCollider(float cw, float ch, float ox, float oy,
                                           boolean isStatic, boolean isTrigger) {
        colliderWidth = cw;
        colliderHeight = ch;
        colliderOffsetX = ox;
        colliderOffsetY = oy;
        staticCollider = isStatic;
        triggerCollider = isTrigger;
        hasCollider = true;
    }

    @Override
    public void init() {
        String key = spriteName + "_" + dir.name().toLowerCase(Locale.ROOT);
        String path = assetFolder + "/" + key + ".png";
        spriteHandler.addSprite(key, SpriteManager.getSprite(path));
        spriteHandler.setCurrentSprite(key);

        if (hasCollider) {
            addCollider(colliderWidth, colliderHeight, colliderOffsetX, colliderOffsetY,
                    staticCollider, triggerCollider);
        }
    }
}
