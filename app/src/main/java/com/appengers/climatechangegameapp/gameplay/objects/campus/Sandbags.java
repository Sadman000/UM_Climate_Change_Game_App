package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class Sandbags extends SizedSceneObject {
    public Sandbags(Direction dir, float x, float y) {
        super("images/sprites/scenery/sandbags/sandbags_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public Sandbags(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{58, 32, 54, 14, 2, 17};
            default: throw new IllegalArgumentException("No sandbags sprite for " + dir);
        }
    }
}
