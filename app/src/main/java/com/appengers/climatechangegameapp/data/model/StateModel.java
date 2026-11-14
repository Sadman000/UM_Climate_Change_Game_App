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

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getDistricts() {
        return districts;
    }

    public void setDistricts(List<String> districts) {
        this.districts = districts;
    }

    @Override
    public String toString() {
        return getName();
    }
}