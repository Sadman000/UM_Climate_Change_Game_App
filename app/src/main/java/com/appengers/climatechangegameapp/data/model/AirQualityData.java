package com.appengers.climatechangegameapp.data.model;

import org.json.JSONObject;

public class AirQualityData {
    private NearestStation nearestStation;

    public AirQualityData() {}

    public static AirQualityData fromJson(JSONObject json) {
        if (json == null) return null;
        AirQualityData aq = new AirQualityData();
        JSONObject stationObj = json.optJSONObject("nearest_station");
        if (stationObj != null) {
            aq.nearestStation = NearestStation.fromJson(stationObj);
        }
        return aq;
    }

    public NearestStation getNearestStation() {
        return nearestStation;
    }
}
