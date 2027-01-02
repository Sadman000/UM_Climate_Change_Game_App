package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class FallenTree extends SizedSceneObject {
    public FallenTree(Direction dir, float x, float y) {
        super("images/sprites/scenery/fallen_tree/fallen_tree_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public FallenTree(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{128, 70, 118, 22, 4, 42};
            default: throw new IllegalArgumentException("No fallen_tree sprite for " + dir);
        }
    }
}
