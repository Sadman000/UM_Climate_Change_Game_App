package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

public class StandingFan extends SceneObject {

    public StandingFan(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/fan", "pedestal_fan");
        if (isSideways()) {
            configure(18, 41, 14, 7, 2, 33);
        } else {
            configure(25, 41, 17, 7, 4, 33);
        }
    }
}
