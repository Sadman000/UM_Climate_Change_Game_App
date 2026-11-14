package com.appengers.climatechangegameapp.data.model;

import org.json.JSONObject;

public class LocationData {
    private boolean found;
    private String stateCode;
    private String stateName;
    private String districtName;
    private String districtSlug;
    private double distanceKm;
    private boolean isCoastalFallback;

    public LocationData() {}

    public static LocationData fromJson(JSONObject json) {
        if (json == null) return null;
        LocationData loc = new LocationData();
        loc.found = json.optBoolean("found", false);
        loc.stateCode = json.optString("state_code", null);
        loc.stateName = json.optString("state_name", null);
        loc.districtName = json.isNull("district_name") ? null : json.optString("district_name", null);
        loc.districtSlug = json.isNull("district_slug") ? null : json.optString("district_slug", null);
        loc.distanceKm = json.optDouble("distance_km", 0);
        loc.isCoastalFallback = json.optBoolean("is_coastal_fallback", false);
        return loc;
    }

    public boolean isFound() { return found; }
    public String getStateCode() { return stateCode; }
    public String getStateName() { return stateName; }
    public String getDistrictName() { return districtName; }
    public String getDistrictSlug() { return districtSlug; }
    public double getDistanceKm() { return distanceKm; }
    public boolean isCoastalFallback() { return isCoastalFallback; }
}
