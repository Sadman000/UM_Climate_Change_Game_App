package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class PlasticChair extends SizedSceneObject {
    public PlasticChair(Direction dir, float x, float y) {
        super("images/sprites/scenery/plastic_chair/plastic_chair_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public PlasticChair(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{24, 34, 20, 13, 2, 20};
            default: throw new IllegalArgumentException("No plastic_chair sprite for " + dir);
        }
    }
}
