package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class PalmTree extends SizedSceneObject {
    public PalmTree(Direction dir, float x, float y) {
        super("images/sprites/scenery/palm_tree/palm_tree_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public PalmTree(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{72, 112, 12, 8, 30, 103};
            default: throw new IllegalArgumentException("No palm_tree sprite for " + dir);
        }
    }
}
