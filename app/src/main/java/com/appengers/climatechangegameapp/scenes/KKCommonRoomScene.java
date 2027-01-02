package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.gameplay.objects.campus.*;
import com.appengers.climatechangegameapp.weather.WeatherType;

public class KKCommonRoomScene extends CampusScene {
    public KKCommonRoomScene() {
        super("KK Common Room", "kk_common_room", WeatherType.CLEAR);
    }

    @Override
    protected void populate() {
        place("Bookshelf", new Bookshelf(Direction.DOWN, 8, 52));
        place("WaterDispenser", new WaterDispenser(Direction.DOWN, 204, 70));
        place("StudyTable1", new StudyTable(Direction.DOWN, 56, 160));
        place("StudyTable2", new StudyTable(Direction.DOWN, 56, 258));
        place("Chair1", new PlasticChair(Direction.DOWN, 66, 200));
        place("Chair2", new PlasticChair(Direction.DOWN, 108, 200));
        place("Chair3", new PlasticChair(Direction.DOWN, 88, 298));
        place("Sofa", new Sofa(Direction.DOWN, 410, 150));
        place("Armchair", new Armchair(Direction.DOWN, 505, 160));
        place("CoffeeTable", new CoffeeTable(Direction.DOWN, 424, 204));
        place("RecyclingBins", new RecyclingBins(Direction.DOWN, 580, 92));
        place("Adam", new Adam(Direction.UP, 160, 170));
        place("Player", new CampusPlayer(300, 210, Direction.DOWN));
        place("Mei", new Mei(Direction.LEFT, 350, 212));
    }

    @Override
    protected void addBarriers(SceneBarriers barriers) {
        barriers.box(0, 0, 640, 97);
    }
}
