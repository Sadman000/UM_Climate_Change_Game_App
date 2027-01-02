package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;

public class StudyDesk extends SceneObject {

    public StudyDesk(Direction dir, float x, float y) {
        super(dir, x, y, "images/sprites/furniture/desk", "study_desk");
        if (isSideways()) {
            configure(46, 61, 42, 34, 2, 26);
        } else if (dir == Direction.UP) {
            configure(70, 61, 66, 25, 2, 35);
        } else {
            configure(69, 61, 65, 25, 2, 35);
        }
    }
}
