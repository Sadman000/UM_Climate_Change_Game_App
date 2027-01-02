package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.gameplay.objects.campus.*;
import com.appengers.climatechangegameapp.weather.WeatherType;

public class CampusGateFloodedScene extends CampusScene {
    public CampusGateFloodedScene() {
        super("Campus Gate (Flooded)", "campus_gate", WeatherType.CLEAR);
    }

    @Override
    protected void populate() {
        place("FloodWater", new FloodWater("campus_gate", 99, 49, 442, 311));
        place("GuardPost", new GuardPost(Direction.DOWN, 26, 89));
        place("Palm1", new PalmTree(Direction.DOWN, 20, 225));
        place("Palm2", new PalmTree(Direction.DOWN, 556, 69));
        place("Palm3", new PalmTree(Direction.DOWN, 560, 212));
        place("Razak", new Razak(Direction.DOWN, 62, 189));
        place("Player", new CampusPlayer(542, 169, Direction.DOWN));
        place("WarningSign", new WarningSign(Direction.DOWN, 84, 117));
        place("WhiteCar", new CarWhiteFlooded(Direction.UP, 172, 199));
        place("BlueCar", new CarBlueFlooded(Direction.DOWN, 400, 249));
    }

    @Override
    protected void addBarriers(SceneBarriers barriers) {
        barriers.box(0, 0, 640, 48);
        barriers.box(99, 49, 442, 311);
    }
}
