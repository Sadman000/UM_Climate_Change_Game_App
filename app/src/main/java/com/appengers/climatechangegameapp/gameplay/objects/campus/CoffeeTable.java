package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class CoffeeTable extends SizedSceneObject {
    public CoffeeTable(Direction dir, float x, float y) {
        super("images/sprites/scenery/coffee_table/coffee_table_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public CoffeeTable(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{50, 30, 46, 16, 2, 13};
            default: throw new IllegalArgumentException("No coffee_table sprite for " + dir);
        }
    }
}
