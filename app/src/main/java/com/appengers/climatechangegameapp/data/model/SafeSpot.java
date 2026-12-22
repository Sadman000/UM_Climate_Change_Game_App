package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.Nullable;

import com.google.firebase.firestore.PropertyName;

import org.json.JSONObject;

public class SafeSpot {

    @Nullable
    private String spotId;
    @Nullable
    private String name;
    private double latitude;
    private double longitude;
    private int distanceMeters;
    private int walkingMinutes;
    @Nullable
    private String directionsNote;

    public SafeSpot() {}

    public static SafeSpot fromJson(@Nullable JSONObject json) {
        if (json == null) return null;
        SafeSpot spot = new SafeSpot();
        spot.spotId = json.isNull("spot_id") ? null : json.optString("spot_id", null);
        spot.name = json.isNull("name") ? null : json.optString("name", null);
        spot.latitude = json.optDouble("latitude", 0.0);
        spot.longitude = json.optDouble("longitude", 0.0);
        spot.distanceMeters = json.optInt("distance_meters", 0);
        spot.walkingMinutes = json.optInt("walking_minutes", 0);
        spot.directionsNote = json.isNull("directions_note") ? null : json.optString("directions_note", null);
        return spot;
    }

    @PropertyName("spot_id")
    @Nullable
    public String getSpotId() {
        return spotId;
    }

    @PropertyName("spot_id")
    public void setSpotId(@Nullable String spotId) {
        this.spotId = spotId;
    }

    @Nullable
    public String getName() {
        return name;
    }

    public void setName(@Nullable String name) {
        this.name = name;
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

    @PropertyName("distance_meters")
    public int getDistanceMeters() {
        return distanceMeters;
    }

    @PropertyName("distance_meters")
    public void setDistanceMeters(int distanceMeters) {
        this.distanceMeters = distanceMeters;
    }

    @PropertyName("walking_minutes")
    public int getWalkingMinutes() {
        return walkingMinutes;
    }

    @PropertyName("walking_minutes")
    public void setWalkingMinutes(int walkingMinutes) {
        this.walkingMinutes = walkingMinutes;
    }

    @PropertyName("directions_note")
    @Nullable
    public String getDirectionsNote() {
        return directionsNote;
    }

    @PropertyName("directions_note")
    public void setDirectionsNote(@Nullable String directionsNote) {
        this.directionsNote = directionsNote;
    }
}
