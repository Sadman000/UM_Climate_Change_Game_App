package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

public class Wardrobe extends SceneObject {

    public Wardrobe(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/wardrobe", "wardrobe");
        if (isSideways()) {
            configure(31, 75, 27, 26, 2, 47);
        } else if (dir == Direction.UP) {
            configure(49, 75, 45, 17, 2, 56);
        } else {
            configure(47, 75, 43, 17, 2, 56);
        }
    }
}
