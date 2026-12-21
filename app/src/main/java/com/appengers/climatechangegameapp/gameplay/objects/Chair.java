package com.appengers.climatechangegameapp.gameplay.objects;

import com.appengers.climatechangegameapp.Direction;

public class Chair extends SceneObject {

    public Chair(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/chair", "desk_chair");

        if (isSideways()) {
            configure(28, 48, 24, 18, 2, 29);
        } else {
            configure(32, 48, 28, 18, 2, 29);
        }
    }
}