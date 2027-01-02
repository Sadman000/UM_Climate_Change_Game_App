package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class FloatingPhone extends SizedSceneObject {
    public FloatingPhone(Direction dir, float x, float y) {
        super("images/sprites/scenery/floating_phone/floating_phone_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public FloatingPhone(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{16, 12};
            default: throw new IllegalArgumentException("No floating_phone sprite for " + dir);
        }
    }
}
