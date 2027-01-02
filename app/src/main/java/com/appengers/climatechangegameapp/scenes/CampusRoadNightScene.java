package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.gameplay.objects.campus.*;
import com.appengers.climatechangegameapp.weather.WeatherType;

public class CampusRoadNightScene extends CampusScene {
    public CampusRoadNightScene() {
        super("Campus Road (Storm)", "campus_road_night", WeatherType.STORM);
    }

    @Override
    protected void populate() {
        place("TreeL", new Tree(Direction.DOWN, 10, -12));
        place("TreeR", new Tree(Direction.DOWN, 240, -16));
        place("Palm", new PalmTree(Direction.DOWN, 560, -20));
        place("Shelter", new WalkwayShelter(Direction.DOWN, 96, 50));
        place("Light", new StreetLight(Direction.DOWN, 340, 20));
        place("BusStop", new BusStop(Direction.DOWN, 410, 50));
        place("Mei", new Mei(Direction.DOWN, 455, 92));
        place("Player", new CampusPlayer(380, 90, Direction.DOWN));
        place("Branch", new FallenBranch(Direction.DOWN, 150, 196));
        place("WarningSign", new WarningSign(Direction.DOWN, 246, 60));
    }

    @Override
    protected void addBarriers(SceneBarriers barriers) {
        barriers.box(0, 0, 640, 66);
    }
}
