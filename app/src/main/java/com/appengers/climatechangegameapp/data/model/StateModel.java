package com.appengers.climatechangegameapp.data.model;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class StateModel {
    public int id;
    public String code;
    public String name;
    public List<String> districts;

    public StateModel(int id, String code, String name, List<String> districts) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.districts = districts;
    }

    public static StateModel fromJson(JSONObject obj) {
        if (obj == null) return null;
        int stateId = obj.optInt("id", 0);
        String code = obj.optString("code", "");
        String name = obj.optString("name", "");

        List<String> districts = new ArrayList<>();
        JSONArray distArray = obj.optJSONArray("districts");
        if (distArray != null) {
            for (int j = 0; j < distArray.length(); j++) {
                districts.add(distArray.optString(j));
            }
        }
        return new StateModel(stateId, code, name, districts);
    }

    @Override
    public String toString() {
        return name; // Used by ArrayAdapter to display State Name in dropdown
    }
}