package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class LibraryChair extends SizedSceneObject {
    public LibraryChair(Direction dir, float x, float y) {
        super("images/sprites/scenery/library_chair/library_chair_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public LibraryChair(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{24, 36, 20, 13, 2, 22};
            default: throw new IllegalArgumentException("No library_chair sprite for " + dir);
        }
    }
}
