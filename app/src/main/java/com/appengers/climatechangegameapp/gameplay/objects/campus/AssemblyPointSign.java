package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

import java.util.Locale;

/** Sprite and collider dimensions in world pixels. */
public class AssemblyPointSign extends SizedSceneObject {
    public AssemblyPointSign(Direction dir, float x, float y) {
        super("images/sprites/scenery/assembly_point_sign/assembly_point_sign_" + dir.name().toLowerCase(Locale.ROOT) + ".png", x, y, dimensions(dir));
    }

    public AssemblyPointSign(float x, float y) {
        this(Direction.DOWN, x, y);
    }

    private static float[] dimensions(Direction dir) {
        switch (dir) {
            case DOWN:
                return new float[]{34, 54, 6, 6, 14, 47};
            default: throw new IllegalArgumentException("No assembly_point_sign sprite for " + dir);
        }
    }
}
