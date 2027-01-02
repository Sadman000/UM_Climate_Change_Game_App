package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.gameplay.objects.campus.*;
import com.appengers.climatechangegameapp.weather.WeatherType;

public class CampusRoadWetFloodedScene extends CampusScene {
    public CampusRoadWetFloodedScene() {
        super("Campus Road (Flooded)", "campus_road_wet", WeatherType.STORM);
    }

    @Override
    protected void populate() {
        place("FloodWater", new FloodWater("campus_road", 0, 138, 640, 202));
        place("TreeL", new Tree(Direction.DOWN, 10, -12));
        place("TreeR", new Tree(Direction.DOWN, 240, -16));
        place("Palm", new PalmTree(Direction.DOWN, 560, -20));
        place("Shelter", new WalkwayShelter(Direction.DOWN, 96, 50));
        place("BusStop", new BusStop(Direction.DOWN, 410, 50));
        place("Mei", new Mei(Direction.DOWN, 455, 92).setDialogue("scene5_the_shortcut.json"));
        place("Player", new CampusPlayer(300, 64, Direction.DOWN));
        place("ShortcutTrigger", new DialogueTrigger(270, 118, 110, 22, "scene5_the_shortcut.json"));
        place("Branch", new FallenBranch(Direction.DOWN, 190, 110));
        place("Cone1", new TrafficCone(Direction.DOWN, 286, 112));
        place("Cone2", new TrafficCone(Direction.DOWN, 330, 112));
        place("WarningSign", new WarningSign(Direction.DOWN, 350, 80));
        place("RedCar", new CarRedFlooded(Direction.RIGHT, 80, 196));
    }

    @Override
    protected void addBarriers(SceneBarriers barriers) {
        barriers.box(0, 0, 640, 66);
        barriers.box(0, 138, 640, 202);
    }
}