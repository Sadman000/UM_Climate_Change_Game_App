package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

public class WasteBin extends SceneObject {

    public WasteBin(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/bin", "waste_bin");
        if (isSideways()) {
            configure(14, 22, 10, 9, 2, 12);
        } else if (dir == Direction.UP) {
            configure(19, 22, 15, 9, 2, 12);
        } else {
            configure(19, 22, 15, 9, 2, 12);
        }
    }
}
