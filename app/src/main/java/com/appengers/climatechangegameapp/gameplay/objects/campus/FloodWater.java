package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.AnimationClip;
import com.appengers.climatechangegameapp.SpriteManager;
import com.appengers.climatechangegameapp.gameplay.GameObject;

/** Looping visual layer. Flood collision restrictions live in the scene's barriers. */
public class FloodWater extends GameObject {
    private final String folder;

    public FloodWater(String floodName, float x, float y, float width, float height) {
        folder = "animations/flood/" + floodName;
        setPos(x, y);
        this.width = width;
        this.height = height;
        setRenderLayer(-100);
    }

    @Override
    public void init() {
        spriteHandler.addSprite("water0", SpriteManager.getSprite(folder + "/water0.png"));
        spriteHandler.setCurrentSprite("water0");
        setAnimationHandler();
        animationHandler.addAnimationClip("flood", new AnimationClip(folder, 4));
        animationHandler.playClip("flood", true);
    }
}
