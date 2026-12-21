package com.appengers.climatechangegameapp.gameplay.objects;

import com.appengers.climatechangegameapp.Direction;

public class WasteBin extends SceneObject {

    public WasteBin(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/bin", "waste_bin");
        if (isSideways()) {
            configure(21, 33, 17, 14, 2, 17);
        } else if (dir == Direction.UP) {
            configure(29, 33, 25, 14, 2, 17);
        } else {
            configure(28, 33, 24, 14, 2, 17);
        }
    }
}
