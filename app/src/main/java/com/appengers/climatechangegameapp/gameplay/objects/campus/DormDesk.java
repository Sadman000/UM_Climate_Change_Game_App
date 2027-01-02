package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class DormDesk extends SizedSceneObject {
    public DormDesk(Direction dir, float x, float y) {
        super("images/sprites/furniture/desk/study_desk_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public DormDesk(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
            case UP:
                return new float[]{68, 60, 64, 24, 2, 34};
            case LEFT:
            case RIGHT:
                return new float[]{45, 60, 42, 24, 1, 34};
            default: throw new IllegalArgumentException("No study_desk sprite for " + dir);
        }
    }
}
