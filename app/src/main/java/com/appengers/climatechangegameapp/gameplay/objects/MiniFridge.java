package com.appengers.climatechangegameapp.gameplay.objects;

import com.appengers.climatechangegameapp.Direction;

public class MiniFridge extends SceneObject {

    public MiniFridge(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/fridge", "mini_fridge");
        if (isSideways()) {
            configure(47, 78, 41, 22, 3, 54);
        } else {
            configure(44, 78, 40, 19, 2, 57);
        }
    }
}
