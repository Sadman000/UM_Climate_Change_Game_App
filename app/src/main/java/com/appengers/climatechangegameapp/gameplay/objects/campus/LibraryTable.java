package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class LibraryTable extends SizedSceneObject {
    public LibraryTable(Direction dir, float x, float y) {
        super("images/sprites/scenery/library_table/library_table_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public LibraryTable(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{104, 52, 100, 26, 2, 25};
            default: throw new IllegalArgumentException("No library_table sprite for " + dir);
        }
    }
}
