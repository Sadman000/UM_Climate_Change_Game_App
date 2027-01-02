package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class DormFan extends SizedSceneObject {
    public DormFan(Direction dir, float x, float y) {
        super("images/sprites/furniture/fan/pedestal_fan_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public DormFan(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
            case UP:
                return new float[]{25, 41, 18, 7, 4, 33};
            case LEFT:
            case RIGHT:
                return new float[]{18, 41, 13, 7, 3, 33};
            default: throw new IllegalArgumentException("No pedestal_fan sprite for " + dir);
        }
    }
}
