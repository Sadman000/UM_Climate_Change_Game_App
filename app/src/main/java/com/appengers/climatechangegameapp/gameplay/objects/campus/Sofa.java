package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class Sofa extends SizedSceneObject {
    public Sofa(Direction dir, float x, float y) {
        super("images/sprites/scenery/sofa/sofa_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public Sofa(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{76, 42, 72, 18, 2, 22};
            default: throw new IllegalArgumentException("No sofa sprite for " + dir);
        }
    }
}
