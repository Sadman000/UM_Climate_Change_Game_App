package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class Armchair extends SizedSceneObject {
    public Armchair(Direction dir, float x, float y) {
        super("images/sprites/scenery/armchair/armchair_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public Armchair(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{40, 42, 36, 18, 2, 22};
            default: throw new IllegalArgumentException("No armchair sprite for " + dir);
        }
    }
}
