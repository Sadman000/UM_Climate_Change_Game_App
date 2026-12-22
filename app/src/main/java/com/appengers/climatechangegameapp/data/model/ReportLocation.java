package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.Nullable;

import com.google.firebase.firestore.PropertyName;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ReportLocation {

    private double latitude;
    private double longitude;
    @Nullable
    private String locationName;
    @Nullable
    private String campusZone;
    private boolean withinUmBounds;

    public ReportLocation() {}

    public ReportLocation(double latitude, double longitude, @Nullable String locationName, @Nullable String campusZone, boolean withinUmBounds) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.locationName = locationName;
        this.campusZone = campusZone;
        this.withinUmBounds = withinUmBounds;
    }

    public static ReportLocation fromJson(@Nullable JSONObject json) {
        if (json == null) return null;
        ReportLocation loc = new ReportLocation();
        loc.latitude = json.optDouble("latitude", 0.0);
        loc.longitude = json.optDouble("longitude", 0.0);
        loc.locationName = json.isNull("location_name") ? null : json.optString("location_name", null);
        loc.campusZone = json.isNull("campus_zone") ? null : json.optString("campus_zone", null);
        loc.withinUmBounds = json.optBoolean("within_um_bounds", false);
        return loc;
    }

    public Map<String, Object> toFirestoreMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("latitude", latitude);
        map.put("longitude", longitude);
        map.put("location_name", locationName);
        map.put("campus_zone", campusZone);
        map.put("within_um_bounds", withinUmBounds);
        return map;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    @PropertyName("location_name")
    @Nullable
    public String getLocationName() {
        return locationName;
    }

    @PropertyName("location_name")
    public void setLocationName(@Nullable String locationName) {
        this.locationName = locationName;
    }

    @PropertyName("campus_zone")
    @Nullable
    public String getCampusZone() {
        return campusZone;
    }

    @PropertyName("campus_zone")
    public void setCampusZone(@Nullable String campusZone) {
        this.campusZone = campusZone;
    }

    @PropertyName("within_um_bounds")
    public boolean isWithinUmBounds() {
        return withinUmBounds;
    }

    @PropertyName("within_um_bounds")
    public void setWithinUmBounds(boolean withinUmBounds) {
        this.withinUmBounds = withinUmBounds;
    }
}
