package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

public class BedsideCabinet extends SceneObject {

    public BedsideCabinet(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/bedside_cabinet", "bedside_cabinet");
        if (isSideways()) {
            configure(21, 35, 17, 15, 2, 18);
        } else {
            configure(29, 35, 25, 12, 2, 21);
        }
    }
}
