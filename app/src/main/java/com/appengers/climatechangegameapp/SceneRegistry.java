package com.appengers.climatechangegameapp;

import com.appengers.climatechangegameapp.scenes.CollegeRoomScene;
import com.appengers.climatechangegameapp.scenes.TestScene;
import com.appengers.climatechangegameapp.scenes.TestScene2;

import java.util.HashMap;

public class SceneRegistry {

    public static HashMap<String, Scene> createScenes()
    {
        HashMap<String, Scene> scenes = new HashMap<>();

        // add your scenes here
        scenes.put("TestScene", new TestScene());
        scenes.put("TestScene2", new TestScene2());
        scenes.put("CollegeRoomScene", new CollegeRoomScene());

        return scenes;
    }
}
