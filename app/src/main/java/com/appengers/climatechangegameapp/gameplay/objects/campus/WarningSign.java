package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class WarningSign extends SizedSceneObject {
    public WarningSign(Direction dir, float x, float y) {
        super("images/sprites/scenery/warning_sign/warning_sign_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public WarningSign(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{34, 54, 6, 6, 14, 47};
            default: throw new IllegalArgumentException("No warning_sign sprite for " + dir);
        }
    }
}
