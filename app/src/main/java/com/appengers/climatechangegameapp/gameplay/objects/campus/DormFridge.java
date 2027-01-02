package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class DormFridge extends SizedSceneObject {
    public DormFridge(Direction dir, float x, float y) {
        super("images/sprites/furniture/fridge/mini_fridge_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public DormFridge(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
            case UP:
                return new float[]{24, 43, 21, 11, 1, 31};
            case LEFT:
            case RIGHT:
                return new float[]{26, 43, 23, 11, 1, 31};
            default: throw new IllegalArgumentException("No mini_fridge sprite for " + dir);
        }
    }
}
