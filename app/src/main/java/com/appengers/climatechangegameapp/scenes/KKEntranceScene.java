package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.gameplay.objects.campus.*;
import com.appengers.climatechangegameapp.weather.WeatherType;

public class KKEntranceScene extends CampusScene {
    public KKEntranceScene() {
        super("KK Entrance", "kk_entrance", WeatherType.CLEAR);
    }

    @Override
    protected void populate() {
        place("TreeL", new Tree(Direction.DOWN, 30, 117));
        place("TreeR", new Tree(Direction.DOWN, 500, 111));
        place("AssemblySign", new AssemblyPointSign(Direction.DOWN, 160, 127));
        place("LightL", new StreetLight(Direction.DOWN, 238, 149));
        place("LightR", new StreetLight(Direction.DOWN, 386, 149));
        place("Razak", new Razak(Direction.DOWN, 302, 141).setDialogue("scene2_just_in_case.json"));
        place("BenchL", new Bench(Direction.DOWN, 140, 195));
        place("BenchR", new Bench(Direction.DOWN, 450, 195));
        place("Motorbike1", new Motorbike(Direction.DOWN, 470, 261));
        place("Motorbike2", new Motorbike(Direction.DOWN, 528, 261));
        place("BlueCar", new CarBlue(Direction.RIGHT, 40, 299));
        place("Player", new CampusPlayer(330, 213, Direction.UP));
        place("Mei", new Mei(Direction.RIGHT, 284, 229).setDialogue("scene2_just_in_case.json"));
    }

    @Override
    protected void addBarriers(SceneBarriers barriers) {
        barriers.box(0, 0, 640, 134);
    }
}