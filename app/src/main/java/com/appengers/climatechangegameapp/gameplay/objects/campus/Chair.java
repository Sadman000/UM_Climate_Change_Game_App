package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

public class Chair extends SceneObject {

    public Chair(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/chair", "desk_chair");

        if (isSideways()) {
            configure(19, 32, 15, 12, 2, 19);
        } else {
            configure(21, 32, 17, 12, 2, 19);
        }
    }
}