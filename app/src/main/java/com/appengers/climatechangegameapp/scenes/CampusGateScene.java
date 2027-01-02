package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.gameplay.objects.campus.*;
import com.appengers.climatechangegameapp.weather.WeatherType;

public class CampusGateScene extends CampusScene {
    public CampusGateScene() {
        super("Campus Gate", "campus_gate", WeatherType.CLEAR);
    }

    @Override
    protected void populate() {
        place("GuardPost", new GuardPost(Direction.DOWN, 26, 90));
        place("Palm1", new PalmTree(Direction.DOWN, 66, 160));
        place("Palm2", new PalmTree(Direction.DOWN, 556, 70));
        place("Palm3", new PalmTree(Direction.DOWN, 560, 210));
        place("Razak", new Razak(Direction.DOWN, 106, 130));
        place("Player", new CampusPlayer(496, 250, Direction.DOWN));
        place("WhiteCar", new CarWhite(Direction.UP, 172, 190));
        place("RedCar", new CarRed(Direction.DOWN, 400, 230));
    }

    @Override
    protected void addBarriers(SceneBarriers barriers) {
        barriers.box(0, 0, 640, 48);
        // The stone pillar bases and the planted road divider are part of the backdrop.
        barriers.box(131, 115, 26, 19);
        barriers.box(221, 115, 26, 19);
        barriers.box(305, 115, 26, 19);
        barriers.box(395, 115, 26, 19);
        barriers.box(486, 115, 26, 19);
        barriers.box(305, 134, 27, 226);
    }
}
