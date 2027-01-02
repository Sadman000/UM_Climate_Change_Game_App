package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class Bookshelf extends SizedSceneObject {
    public Bookshelf(Direction dir, float x, float y) {
        super("images/sprites/scenery/bookshelf/bookshelf_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public Bookshelf(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{48, 72, 44, 16, 2, 55};
            default: throw new IllegalArgumentException("No bookshelf sprite for " + dir);
        }
    }
}
