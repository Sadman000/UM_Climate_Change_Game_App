package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class StudyTable extends SizedSceneObject {
    public StudyTable(Direction dir, float x, float y) {
        super("images/sprites/scenery/study_table/study_table_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public StudyTable(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{84, 50, 80, 26, 2, 23};
            default: throw new IllegalArgumentException("No study_table sprite for " + dir);
        }
    }
}
