package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class LibraryShelf extends SizedSceneObject {
    public LibraryShelf(Direction dir, float x, float y) {
        super("images/sprites/scenery/library_shelf/library_shelf_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public LibraryShelf(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{100, 76, 96, 18, 2, 57};
            default: throw new IllegalArgumentException("No library_shelf sprite for " + dir);
        }
    }
}
