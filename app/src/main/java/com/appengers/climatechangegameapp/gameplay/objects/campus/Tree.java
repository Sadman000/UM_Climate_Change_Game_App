package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class Tree extends SizedSceneObject {
    public Tree(Direction dir, float x, float y) {
        super("images/sprites/scenery/tree/tree_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public Tree(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{88, 108, 18, 10, 35, 97};
            default: throw new IllegalArgumentException("No tree sprite for " + dir);
        }
    }
}
