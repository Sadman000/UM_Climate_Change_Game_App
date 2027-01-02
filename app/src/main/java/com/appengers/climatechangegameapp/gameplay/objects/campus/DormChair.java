package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class DormChair extends SizedSceneObject {
    public DormChair(Direction dir, float x, float y) {
        super("images/sprites/furniture/chair/desk_chair_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public DormChair(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
            case UP:
                return new float[]{20, 30, 18, 11, 1, 18};
            case LEFT:
            case RIGHT:
                return new float[]{17, 30, 15, 11, 1, 18};
            default: throw new IllegalArgumentException("No desk_chair sprite for " + dir);
        }
    }
}
