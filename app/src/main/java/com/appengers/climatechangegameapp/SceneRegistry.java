package com.appengers.climatechangegameapp;

import com.appengers.climatechangegameapp.scenes.CampusGateFloodedScene;
import com.appengers.climatechangegameapp.scenes.CampusGateScene;
import com.appengers.climatechangegameapp.scenes.CampusLibraryScene;
import com.appengers.climatechangegameapp.scenes.CampusRoadFloodedNightScene;
import com.appengers.climatechangegameapp.scenes.CampusRoadFloodedScene;
import com.appengers.climatechangegameapp.scenes.CampusRoadNightScene;
import com.appengers.climatechangegameapp.scenes.CampusRoadScene;
import com.appengers.climatechangegameapp.scenes.CampusRoadWetFloodedScene;
import com.appengers.climatechangegameapp.scenes.CampusRoadWetScene;
import com.appengers.climatechangegameapp.scenes.CollegeRoomDayScene;
import com.appengers.climatechangegameapp.scenes.CollegeRoomNightScene;
import com.appengers.climatechangegameapp.scenes.CollegeRoomScene;
import com.appengers.climatechangegameapp.scenes.KKCommonRoomScene;
import com.appengers.climatechangegameapp.scenes.KKEntranceFloodedNightScene;
import com.appengers.climatechangegameapp.scenes.KKEntranceFloodedScene;
import com.appengers.climatechangegameapp.scenes.KKEntranceNightScene;
import com.appengers.climatechangegameapp.scenes.KKEntranceScene;
import com.appengers.climatechangegameapp.scenes.KKEntranceWetScene;
import com.appengers.climatechangegameapp.scenes.TestScene;
import com.appengers.climatechangegameapp.scenes.TestScene2;
import com.appengers.climatechangegameapp.scenes.CampusSceneRegistry;

import java.util.HashMap;

public class SceneRegistry {

    public static HashMap<String, Scene> createScenes()
    {
        HashMap<String, Scene> scenes = new HashMap<>();

        // add your scenes here
        //unused
        //scenes.put("TestScene", new TestScene());
        //scenes.put("TestScene2", new TestScene2());
        //scenes.put("CollegeRoomScene", new CollegeRoomScene());

        scenes.put("KKCommonRoomScene", new KKCommonRoomScene());
        scenes.put("CampusGateScene", new CampusGateScene());
        scenes.put("KKEntranceScene", new KKEntranceScene());
        scenes.put("KKEntranceFloodedScene", new KKEntranceFloodedScene());
        scenes.put("CampusRoadScene", new CampusRoadScene());
        scenes.put("CampusRoadFloodedScene", new CampusRoadFloodedScene());
        scenes.put("CampusGateFloodedScene", new CampusGateFloodedScene());
        scenes.put("CollegeRoomNightScene", new CollegeRoomNightScene());
        scenes.put("CampusRoadNightScene", new CampusRoadNightScene());
        scenes.put("KKEntranceFloodedNightScene", new KKEntranceFloodedNightScene());
        scenes.put("CollegeRoomDayScene", new CollegeRoomDayScene());
        scenes.put("KKEntranceWetScene", new KKEntranceWetScene());
        scenes.put("CampusRoadWetScene", new CampusRoadWetScene());
        scenes.put("CampusRoadWetFloodedScene", new CampusRoadWetFloodedScene());
        scenes.put("CampusLibraryScene", new CampusLibraryScene());
        scenes.put("CampusRoadFloodedNightScene", new CampusRoadFloodedNightScene());
        scenes.put("KKEntranceNightScene", new KKEntranceNightScene());

        return scenes;
    }
}
