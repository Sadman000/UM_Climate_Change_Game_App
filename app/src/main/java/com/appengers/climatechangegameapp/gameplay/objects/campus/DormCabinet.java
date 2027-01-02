package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class DormCabinet extends SizedSceneObject {
    public DormCabinet(Direction dir, float x, float y) {
        super("images/sprites/furniture/bedside_cabinet/bedside_cabinet_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public DormCabinet(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
            case UP:
                return new float[]{28, 33, 24, 12, 2, 20};
            case LEFT:
                return new float[]{21, 33, 18, 12, 2, 20};
            case RIGHT:
                return new float[]{20, 33, 17, 12, 1, 20};
            default: throw new IllegalArgumentException("No bedside_cabinet sprite for " + dir);
        }
    }
}
