package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class Railing extends SizedSceneObject {
    public Railing(Direction dir, float x, float y) {
        super("images/sprites/scenery/railing/railing_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public Railing(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{64, 30, 64, 6, 0, 23};
            default: throw new IllegalArgumentException("No railing sprite for " + dir);
        }
    }
}
