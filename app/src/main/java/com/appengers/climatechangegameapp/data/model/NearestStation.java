package com.appengers.climatechangegameapp.data.model;

import org.json.JSONObject;

public class NearestStation {
    private String id;
    private String locationName;
    private String fullLocation;
    private int api;
    private String className;
    private String classBm;
    private String primaryPollutant;
    private String recordedAt;
    private double distanceKm;

    public NearestStation() {}

    public static NearestStation fromJson(JSONObject json) {
        if (json == null) return null;
        NearestStation station = new NearestStation();
        station.id = json.optString("id", null);
        station.locationName = json.optString("location_name", null);
        station.fullLocation = json.optString("full_location", null);
        station.api = json.optInt("api", 0);
        station.className = json.optString("class", null);
        station.classBm = json.optString("class_bm", null);
        station.primaryPollutant = json.optString("primary_pollutant", null);
        station.recordedAt = json.optString("recorded_at", null);
        station.distanceKm = json.optDouble("distance_km", 0);
        return station;
    }

    public String getId() { return id; }
    public String getLocationName() { return locationName; }
    public String getFullLocation() { return fullLocation; }
    public int getApi() { return api; }
    public String getClassName() { return className; }
    public String getClassBm() { return classBm; }
    public String getPrimaryPollutant() { return primaryPollutant; }
    public String getRecordedAt() { return recordedAt; }
    public double getDistanceKm() { return distanceKm; }
}
