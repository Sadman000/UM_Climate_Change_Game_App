package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class LibrarySign extends SizedSceneObject {
    public LibrarySign(Direction dir, float x, float y) {
        super("images/sprites/scenery/library_sign/library_sign_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public LibrarySign(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{80, 46, 68, 6, 6, 39};
            default: throw new IllegalArgumentException("No library_sign sprite for " + dir);
        }
    }
}
