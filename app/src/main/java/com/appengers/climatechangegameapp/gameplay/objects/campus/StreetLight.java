package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class StreetLight extends SizedSceneObject {
    public StreetLight(Direction dir, float x, float y) {
        super("images/sprites/scenery/street_light/street_light_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public StreetLight(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{30, 112, 8, 6, 3, 105};
            default: throw new IllegalArgumentException("No street_light sprite for " + dir);
        }
    }
}
