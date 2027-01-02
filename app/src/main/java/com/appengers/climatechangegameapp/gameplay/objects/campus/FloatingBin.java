package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class FloatingBin extends SizedSceneObject {
    public FloatingBin(Direction dir, float x, float y) {
        super("images/sprites/scenery/floating_bin/floating_bin_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public FloatingBin(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{26, 26};
            default: throw new IllegalArgumentException("No floating_bin sprite for " + dir);
        }
    }
}
