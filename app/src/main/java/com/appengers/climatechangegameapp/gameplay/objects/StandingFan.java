package com.appengers.climatechangegameapp.gameplay.objects;

import com.appengers.climatechangegameapp.Direction;

public class StandingFan extends SceneObject {

    public StandingFan(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/fan", "pedestal_fan");
        if (isSideways()) {
            configure(27, 61, 23, 10, 2, 50);
        } else {
            configure(37, 61, 27, 10, 5, 50);
        }
    }
}
