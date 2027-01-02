package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.gameplay.objects.campus.*;
import com.appengers.climatechangegameapp.weather.WeatherType;

public class KKEntranceFloodedNightScene extends CampusScene {
    public KKEntranceFloodedNightScene() {
        super("KK Entrance (Flooded, Storm)", "kk_entrance_night", WeatherType.STORM);
    }

    @Override
    protected void populate() {
        place("FloodWater", new FloodWater("kk_entrance_night", 0, 253, 640, 107));
        place("TreeL", new Tree(Direction.DOWN, 30, 117));
        place("TreeR", new Tree(Direction.DOWN, 500, 111));
        place("AssemblySign", new AssemblyPointSign(Direction.DOWN, 160, 127));
        place("LightL", new StreetLight(Direction.DOWN, 238, 149));
        place("LightR", new StreetLight(Direction.DOWN, 386, 149));
        place("Razak", new Razak(Direction.DOWN, 302, 141));
        place("WarningSign", new WarningSign(Direction.DOWN, 196, 199));
        place("Sandbags1", new Sandbags(Direction.DOWN, 262, 235));
        place("Sandbags2", new Sandbags(Direction.DOWN, 320, 235));
        place("Cone", new TrafficCone(Direction.DOWN, 404, 231));
        place("Player", new CampusPlayer(290, 185, Direction.DOWN));
        place("Adam", new Adam(Direction.LEFT, 340, 185));
        place("WhiteCar", new CarWhiteFlooded(Direction.RIGHT, 80, 291));
    }

    @Override
    protected void addBarriers(SceneBarriers barriers) {
        barriers.box(0, 0, 640, 134);
        barriers.box(0, 253, 640, 107);
    }
}
