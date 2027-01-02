package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class BrokenUmbrella extends SizedSceneObject {
    public BrokenUmbrella(Direction dir, float x, float y) {
        super("images/sprites/scenery/broken_umbrella/broken_umbrella_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public BrokenUmbrella(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{40, 30};
            default: throw new IllegalArgumentException("No broken_umbrella sprite for " + dir);
        }
    }
}
