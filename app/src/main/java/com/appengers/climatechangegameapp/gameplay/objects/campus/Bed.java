package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

public class Bed extends SceneObject {

    public Bed(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/bed", "bed");
        if (isSideways()) {
            configure(93, 69, 89, 37, 2, 30);
        } else if (dir == Direction.UP) {
            configure(52, 93, 48, 73, 2, 18);
        } else {
            configure(47, 93, 43, 73, 2, 18);
        }
    }
}
