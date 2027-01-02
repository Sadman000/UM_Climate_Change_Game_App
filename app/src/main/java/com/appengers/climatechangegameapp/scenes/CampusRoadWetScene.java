package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueEvent;
import com.appengers.climatechangegameapp.gameplay.objects.campus.*;
import com.appengers.climatechangegameapp.weather.WeatherType;

public class CampusRoadWetScene extends CampusScene {
    private boolean eventPlayed = false;

    public CampusRoadWetScene() {
        super("Campus Road (Wet)", "campus_road_wet", WeatherType.STORM);
    }

    @Override
    protected void populate() {
        place("TreeL", new Tree(Direction.DOWN, 10, -12));
        place("TreeR", new Tree(Direction.DOWN, 240, -16));
        place("Palm", new PalmTree(Direction.DOWN, 560, -20));
        place("Shelter", new WalkwayShelter(Direction.DOWN, 96, 50));
        place("Light", new StreetLight(Direction.DOWN, 340, 20));
        place("BusStop", new BusStop(Direction.DOWN, 410, 50));
        place("Player", new CampusPlayer(300, 90, Direction.RIGHT));
        place("Adam", new Adam(Direction.DOWN, 455, 92).setDialogue("scene4_the_wind_picks_up.json"));
        place("Mei", new Mei(Direction.DOWN, 300, 272).setDialogue("scene4_the_wind_picks_up.json"));
        place("Bench", new Bench(Direction.DOWN, 170, 290));
        place("RedCar", new CarRed(Direction.RIGHT, 90, 190));
        place("WhiteCar", new CarWhite(Direction.LEFT, 470, 236));
    }

    @Override
    public void onEnter() {
        super.onEnter();
        if (!eventPlayed) {
            eventPlayed = true;
            new DialogueEvent("scene4_the_wind_picks_up.json").startEvent();
        }
    }

    @Override
    protected void addBarriers(SceneBarriers barriers) {
        barriers.box(0, 0, 640, 66);
    }
}