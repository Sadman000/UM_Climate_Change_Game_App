package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

public class MiniFridge extends SceneObject {

    public MiniFridge(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/fridge", "mini_fridge");
        if (isSideways()) {
            configure(25, 42, 21, 12, 2, 29);
        } else {
            configure(24, 42, 20, 10, 2, 31);
        }
    }
}
