package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.Player;
import com.appengers.climatechangegameapp.Scene;
import com.appengers.climatechangegameapp.SpriteManager;
import com.appengers.climatechangegameapp.gameplay.GameObject;
import com.appengers.climatechangegameapp.gameplay.objects.Bed;
import com.appengers.climatechangegameapp.gameplay.objects.BedsideCabinet;
import com.appengers.climatechangegameapp.gameplay.objects.Chair;
import com.appengers.climatechangegameapp.gameplay.objects.MiniFridge;
import com.appengers.climatechangegameapp.gameplay.objects.StandingFan;
import com.appengers.climatechangegameapp.gameplay.objects.StudyDesk;
import com.appengers.climatechangegameapp.gameplay.objects.Wardrobe;
import com.appengers.climatechangegameapp.gameplay.objects.WasteBin;
import com.appengers.climatechangegameapp.gameplay.objects.portal;


// this is just for testing
import com.appengers.climatechangegameapp.gameplay.objects.InteractTestObject; // TODO: remove before merge


public class CollegeRoomScene extends Scene {

    public CollegeRoomScene() {
        super("College Dorm", 640, 360);
    }

    @Override
    public void init() {
        backdrop = SpriteManager.getSprite("images/backdrops/college_campus_dorm.png");

        // Left student's study area
        addGameObject("LeftWardrobe", new Wardrobe(Direction.DOWN, 14, 26));
        addGameObject("LeftDesk", new StudyDesk(Direction.DOWN, 112, 51));
        addGameObject("LeftChair", new Chair(Direction.UP, 148, 145));

        // Right student's study area
        addGameObject("RightWardrobe", new Wardrobe(Direction.DOWN, 556, 26));
        addGameObject("RightDesk", new StudyDesk(Direction.DOWN, 422, 51));
        addGameObject("RightChair", new Chair(Direction.UP, 458, 145));

        // Two beds and bedside cabinets
        addGameObject("LeftBed", new Bed(Direction.RIGHT, 16, 202));
        addGameObject("LeftCabinet", new BedsideCabinet(Direction.DOWN, 22, 145));
        addGameObject("RightBed", new Bed(Direction.LEFT, 484, 202));
        addGameObject("RightCabinet", new BedsideCabinet(Direction.DOWN, 574, 145));

        // Shared room furniture
        addGameObject("Fridge", new MiniFridge(Direction.DOWN, 280, 80));
        addGameObject("Fan", new StandingFan(Direction.DOWN, 343, 108));
        addGameObject("Bin", new WasteBin(Direction.DOWN, 225, 132));

        // add invisible walls
        addGameObject("RoomWalls", new GameObject() {
            @Override
            public void init() {
                setVisible(false);
                setPos(0, 0);

                // Back wall
                addCollider(640, 100, 0, 0, true, false);

                // Left wall
                addCollider(8, 252, 0, 100, true, false);

                // Right wall
                addCollider(8, 252, 632, 100, true, false);

                // Bottom wall
                addCollider(640, 8, 0, 352, true, false);
            }
        });

        addGameObject("Player", new Player(300, 245));
        addGameObject("Portal", new portal("Scene 1", 200, 320));


        // TODO: remove before merge
        addGameObject("InteractTest", new InteractTestObject(360, 270));

        super.init();
        camera.fitToScene();
    }
}
