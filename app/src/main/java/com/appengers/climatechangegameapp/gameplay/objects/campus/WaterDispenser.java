package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class WaterDispenser extends SizedSceneObject {
    public WaterDispenser(Direction dir, float x, float y) {
        super("images/sprites/scenery/water_dispenser/water_dispenser_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public WaterDispenser(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{22, 52, 18, 12, 2, 39};
            default: throw new IllegalArgumentException("No water_dispenser sprite for " + dir);
        }
    }
}
