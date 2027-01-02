package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.Player;
import com.appengers.climatechangegameapp.Scene;
import com.appengers.climatechangegameapp.SpriteManager;
import com.appengers.climatechangegameapp.gameplay.GameObject;
import com.appengers.climatechangegameapp.gameplay.objects.campus.Bed;
import com.appengers.climatechangegameapp.gameplay.objects.campus.BedsideCabinet;
import com.appengers.climatechangegameapp.gameplay.objects.campus.Chair;
import com.appengers.climatechangegameapp.gameplay.objects.campus.MiniFridge;
import com.appengers.climatechangegameapp.gameplay.objects.campus.NPC;
import com.appengers.climatechangegameapp.gameplay.objects.campus.StandingFan;
import com.appengers.climatechangegameapp.gameplay.objects.campus.StudyDesk;
import com.appengers.climatechangegameapp.gameplay.objects.campus.Wardrobe;
import com.appengers.climatechangegameapp.gameplay.objects.campus.WasteBin;
import com.appengers.climatechangegameapp.gameplay.objects.campus.portal;


// this is just for testing
import com.appengers.climatechangegameapp.gameplay.objects.campus.InteractTestObject; // TODO: remove before merge


public class CollegeRoomScene extends Scene {

    public CollegeRoomScene() {
        super("College Dorm", 640, 360);
    }

    @Override
    public void init() {
        backdrop = SpriteManager.getSprite("images/backdrops/college_campus_dorm.png");

        // Left student's study area
        addGameObject("LeftWardrobe", new Wardrobe(Direction.DOWN, 14, 48));
        addGameObject("LeftDesk", new StudyDesk(Direction.DOWN, 72, 67));
        addGameObject("LeftChair", new Chair(Direction.UP, 96, 126));

        // Right student's study area
        addGameObject("RightWardrobe", new Wardrobe(Direction.DOWN, 579, 48));
        addGameObject("RightDesk", new StudyDesk(Direction.DOWN, 499, 67));
        addGameObject("RightChair", new Chair(Direction.UP, 523, 126));

        // Two beds and bedside cabinets
        addGameObject("LeftBed", new Bed(Direction.RIGHT, 12, 214));
        addGameObject("LeftCabinet", new BedsideCabinet(Direction.DOWN, 16, 175));
        addGameObject("RightBed", new Bed(Direction.LEFT, 535, 214));
        addGameObject("RightCabinet", new BedsideCabinet(Direction.DOWN, 595, 175));

        // Shared room furniture
        addGameObject("Fridge", new MiniFridge(Direction.DOWN, 290, 80));
        addGameObject("Fan", new StandingFan(Direction.DOWN, 350, 84));
        addGameObject("Bin", new WasteBin(Direction.DOWN, 148, 106));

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

        NPC mei = new NPC("mei", Direction.DOWN, 240, 200, "JohnDialogueEventDemo.json");
        mei.setFacePlayer(true, (Player) findGameObjectById("Player"));
        addGameObject("Mei", mei);

        addGameObject("Portal", new portal("Scene 1", 200, 320));


        // TODO: remove before merge
        addGameObject("InteractTest", new InteractTestObject(360, 270));

        super.init();
        camera.fitToScene();
    }
}
