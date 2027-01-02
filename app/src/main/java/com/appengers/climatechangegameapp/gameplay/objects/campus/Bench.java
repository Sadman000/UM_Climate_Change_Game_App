package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class Bench extends SizedSceneObject {
    public Bench(Direction dir, float x, float y) {
        super("images/sprites/scenery/bench/bench_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public Bench(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{56, 28, 52, 12, 2, 15};
            default: throw new IllegalArgumentException("No bench sprite for " + dir);
        }
    }
}
