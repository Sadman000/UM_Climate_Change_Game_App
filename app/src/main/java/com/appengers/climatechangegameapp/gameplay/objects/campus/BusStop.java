package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class BusStop extends SizedSceneObject {
    public BusStop(Direction dir, float x, float y) {
        super("images/sprites/scenery/bus_stop/bus_stop_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public BusStop(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{128, 84, 120, 12, 4, 71};
            default: throw new IllegalArgumentException("No bus_stop sprite for " + dir);
        }
    }
}
