package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class GuardPost extends SizedSceneObject {
    public GuardPost(Direction dir, float x, float y) {
        super("images/sprites/scenery/guard_post/guard_post_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public GuardPost(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{62, 84, 58, 24, 2, 58};
            default: throw new IllegalArgumentException("No guard_post sprite for " + dir);
        }
    }
}
