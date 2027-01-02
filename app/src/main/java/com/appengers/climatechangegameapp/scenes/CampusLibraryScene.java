package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueEvent;
import com.appengers.climatechangegameapp.gameplay.objects.campus.*;
import com.appengers.climatechangegameapp.weather.WeatherType;

public class CampusLibraryScene extends CampusScene {
    private boolean eventPlayed = false;

    public CampusLibraryScene() {
        super("Library", "library", WeatherType.CLEAR);
    }

    @Override
    protected void populate() {
        place("ShelfL", new LibraryShelf(Direction.DOWN, 24, 97));
        place("ShelfR", new LibraryShelf(Direction.DOWN, 512, 97));
        place("TableL", new LibraryTable(Direction.DOWN, 38, 164));
        place("TableR", new LibraryTable(Direction.DOWN, 498, 164));
        place("ChairL1", new LibraryChair(Direction.DOWN, 49, 207));
        place("ChairL2", new LibraryChair(Direction.DOWN, 102, 207));
        place("ChairR1", new LibraryChair(Direction.DOWN, 508, 207));
        place("ChairR2", new LibraryChair(Direction.DOWN, 563, 207));
        place("Player", new CampusPlayer(290, 258, Direction.UP));
        place("Adam", new Adam(Direction.DOWN, 350, 258).setDialogue("scene6_two_percent.json"));
        place("Mei", new Mei(Direction.DOWN, 251, 183).setDialogue("scene6_two_percent.json"));
    }

    @Override
    public void onEnter() {
        super.onEnter();
        if (!eventPlayed) {
            eventPlayed = true;
            new DialogueEvent("scene6_two_percent.json").startEvent();
        }
    }

    @Override
    protected void addBarriers(SceneBarriers barriers) {
        barriers.box(0, 0, 640, 94);
    }
}
