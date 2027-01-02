package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class WalkwayShelter extends SizedSceneObject {
    public WalkwayShelter(Direction dir, float x, float y) {
        super("images/sprites/scenery/walkway_shelter/walkway_shelter_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public WalkwayShelter(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{132, 86};
            default: throw new IllegalArgumentException("No walkway_shelter sprite for " + dir);
        }
    }
}
