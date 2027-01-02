package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueEvent;
import com.appengers.climatechangegameapp.gameplay.objects.campus.*;
import com.appengers.climatechangegameapp.weather.WeatherType;

public class CollegeRoomDayScene extends CampusScene {
    private boolean introPlayed = false;

    public CollegeRoomDayScene() {
        super("College Dorm", "college_campus_dorm", WeatherType.CLEAR);
    }

    @Override
    protected void populate() {
        place("WardrobeL", new DormWardrobe(Direction.DOWN, 15, 49));
        place("WardrobeR", new DormWardrobe(Direction.DOWN, 579, 49));
        place("DeskL", new DormDesk(Direction.DOWN, 73, 67));
        place("DeskR", new DormDesk(Direction.DOWN, 499, 67));
        place("ChairL", new DormChair(Direction.UP, 97, 126));
        place("ChairR", new DormChair(Direction.UP, 523, 126));
        place("BedL", new DormBed(Direction.RIGHT, 13, 214));
        place("BedR", new DormBed(Direction.LEFT, 535, 214));
        place("CabinetL", new DormCabinet(Direction.DOWN, 17, 175));
        place("CabinetR", new DormCabinet(Direction.DOWN, 595, 175));
        place("Fridge", new DormFridge(Direction.DOWN, 290, 80));
        place("Fan", new DormFan(Direction.DOWN, 350, 84));
        place("Bin", new DormBin(Direction.DOWN, 148, 106));
        place("Player", new CampusPlayer(300, 224, Direction.DOWN));
        place("Adam", new Adam(Direction.LEFT, 340, 224).setDialogue("scene1_five_more_minutes.json"));
    }

    @Override
    public void onEnter() {
        super.onEnter();
        if (!introPlayed) {
            introPlayed = true;
            new DialogueEvent("scene1_five_more_minutes.json").startEvent();
        }
    }

    @Override
    protected void addBarriers(SceneBarriers barriers) {
        barriers.box(0, 0, 640, 96);
    }
}