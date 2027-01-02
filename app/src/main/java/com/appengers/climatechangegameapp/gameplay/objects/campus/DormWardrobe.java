package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class DormWardrobe extends SizedSceneObject {
    public DormWardrobe(Direction dir, float x, float y) {
        super("images/sprites/furniture/wardrobe/wardrobe_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public DormWardrobe(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
            case UP:
                return new float[]{46, 73, 42, 17, 2, 55};
            case LEFT:
            case RIGHT:
                return new float[]{30, 73, 27, 17, 1, 55};
            default: throw new IllegalArgumentException("No wardrobe sprite for " + dir);
        }
    }
}
