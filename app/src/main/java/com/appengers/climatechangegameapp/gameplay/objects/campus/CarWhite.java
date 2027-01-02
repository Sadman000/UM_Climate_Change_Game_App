package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class CarWhite extends SizedSceneObject {
    public CarWhite(Direction dir, float x, float y) {
        super("images/sprites/scenery/car_white/car_white_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public CarWhite(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
            case UP:
                return new float[]{52, 50, 48, 20, 2, 28};
            case LEFT:
            case RIGHT:
                return new float[]{102, 42, 98, 16, 2, 24};
            default: throw new IllegalArgumentException("No car_white sprite for " + dir);
        }
    }
}
