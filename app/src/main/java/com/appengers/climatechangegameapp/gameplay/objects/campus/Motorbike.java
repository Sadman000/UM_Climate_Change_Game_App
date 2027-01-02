package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class Motorbike extends SizedSceneObject {
    public Motorbike(Direction dir, float x, float y) {
        super("images/sprites/scenery/motorbike/motorbike_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public Motorbike(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{52, 34, 46, 12, 3, 21};
            default: throw new IllegalArgumentException("No motorbike sprite for " + dir);
        }
    }
}
