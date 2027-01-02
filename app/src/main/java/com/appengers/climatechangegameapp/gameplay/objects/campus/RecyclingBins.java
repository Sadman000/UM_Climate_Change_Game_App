package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class RecyclingBins extends SizedSceneObject {
    public RecyclingBins(Direction dir, float x, float y) {
        super("images/sprites/scenery/recycling_bins/recycling_bins_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public RecyclingBins(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{54, 34, 50, 13, 2, 20};
            default: throw new IllegalArgumentException("No recycling_bins sprite for " + dir);
        }
    }
}
