package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class DormBed extends SizedSceneObject {
    public DormBed(Direction dir, float x, float y) {
        super("images/sprites/furniture/bed/bed_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public DormBed(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
            case UP:
                return new float[]{46, 92, 42, 72, 2, 18};
            case LEFT:
            case RIGHT:
                return new float[]{92, 68, 88, 37, 2, 29};
            default: throw new IllegalArgumentException("No bed sprite for " + dir);
        }
    }
}
