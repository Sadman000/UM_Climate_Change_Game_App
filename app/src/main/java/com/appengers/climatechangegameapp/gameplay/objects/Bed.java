package com.appengers.climatechangegameapp.gameplay.objects;

import com.appengers.climatechangegameapp.Direction;

public class Bed extends SceneObject {

    public Bed(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/bed", "bed");
        if (isSideways()) {
            configure(140, 104, 134, 56, 3, 45);
        } else if (dir == Direction.UP) {
            configure(78, 140, 72, 110, 3, 27);
        } else {
            configure(70, 140, 64, 110, 3, 27);
        }
    }
}
