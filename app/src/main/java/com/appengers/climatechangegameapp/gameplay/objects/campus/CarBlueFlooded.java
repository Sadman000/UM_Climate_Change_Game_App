package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class CarBlueFlooded extends SizedSceneObject {
    public CarBlueFlooded(Direction dir, float x, float y) {
        super("images/sprites/scenery/car_blue_flooded/car_blue_flooded_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public CarBlueFlooded(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
            case UP:
                return new float[]{52, 38, 48, 12, 2, 24};
            case LEFT:
            case RIGHT:
                return new float[]{102, 32, 98, 12, 2, 18};
            default: throw new IllegalArgumentException("No car_blue_flooded sprite for " + dir);
        }
    }
}
