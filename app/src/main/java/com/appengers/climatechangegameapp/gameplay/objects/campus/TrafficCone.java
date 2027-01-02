package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class TrafficCone extends SizedSceneObject {
    public TrafficCone(Direction dir, float x, float y) {
        super("images/sprites/scenery/traffic_cone/traffic_cone_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public TrafficCone(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{18, 24, 14, 7, 2, 16};
            default: throw new IllegalArgumentException("No traffic_cone sprite for " + dir);
        }
    }
}
