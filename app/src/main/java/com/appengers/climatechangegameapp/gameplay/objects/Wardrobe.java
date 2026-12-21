package com.appengers.climatechangegameapp.gameplay.objects;

import com.appengers.climatechangegameapp.Direction;

public class Wardrobe extends SceneObject {

    public Wardrobe(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/wardrobe", "wardrobe");
        if (isSideways()) {
            configure(46, 112, 40, 39, 3, 71);
        } else if (dir == Direction.UP) {
            configure(73, 112, 67, 26, 3, 84);
        } else {
            configure(70, 112, 64, 26, 3, 84);
        }
    }
}
