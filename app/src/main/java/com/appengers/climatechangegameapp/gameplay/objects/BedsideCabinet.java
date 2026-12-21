package com.appengers.climatechangegameapp.gameplay.objects;

import com.appengers.climatechangegameapp.Direction;

public class BedsideCabinet extends SceneObject {

    public BedsideCabinet(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/bedside_cabinet", "bedside_cabinet");
        if (isSideways()) {
            configure(32, 52, 26, 23, 3, 27);
        } else {
            configure(44, 52, 38, 18, 3, 32);
        }
    }
}
