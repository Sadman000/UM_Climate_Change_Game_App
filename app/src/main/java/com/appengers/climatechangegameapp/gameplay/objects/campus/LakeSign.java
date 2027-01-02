package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class LakeSign extends SizedSceneObject {
    public LakeSign(Direction dir, float x, float y) {
        super("images/sprites/scenery/lake_sign/lake_sign_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public LakeSign(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{62, 46, 50, 6, 6, 39};
            default: throw new IllegalArgumentException("No lake_sign sprite for " + dir);
        }
    }
}
