package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class FallenBranch extends SizedSceneObject {
    public FallenBranch(Direction dir, float x, float y) {
        super("images/sprites/scenery/fallen_branch/fallen_branch_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public FallenBranch(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{82, 36, 74, 14, 4, 20};
            default: throw new IllegalArgumentException("No fallen_branch sprite for " + dir);
        }
    }
}
