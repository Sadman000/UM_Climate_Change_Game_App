package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Scene;
import java.util.Map;

/** Call register(scenes) in your existing SceneRegistry.createScenes(). */
public final class CampusSceneRegistry {
    private CampusSceneRegistry() {}

    public static void register(Map<String, Scene> scenes) {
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
    }
}
