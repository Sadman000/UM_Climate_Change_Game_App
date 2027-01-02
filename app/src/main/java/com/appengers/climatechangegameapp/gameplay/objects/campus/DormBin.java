package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class DormBin extends SizedSceneObject {
    public DormBin(Direction dir, float x, float y) {
        super("images/sprites/furniture/bin/waste_bin_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public DormBin(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
            case UP:
                return new float[]{19, 22, 16, 9, 1, 11};
            case LEFT:
            case RIGHT:
                return new float[]{14, 22, 12, 9, 1, 11};
            default: throw new IllegalArgumentException("No waste_bin sprite for " + dir);
        }
    }
}
