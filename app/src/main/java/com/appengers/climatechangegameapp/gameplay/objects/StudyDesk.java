package com.appengers.climatechangegameapp.gameplay.objects;

import com.appengers.climatechangegameapp.Direction;

public class StudyDesk extends SceneObject {

    public StudyDesk(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/desk", "study_desk");
        if (isSideways()) {
            configure(69, 91, 63, 51, 3, 39);
        } else if (dir == Direction.UP) {
            configure(105, 91, 99, 37, 3, 52);
        } else {
            configure(104, 91, 98, 37, 3, 52);
        }
    }
}
