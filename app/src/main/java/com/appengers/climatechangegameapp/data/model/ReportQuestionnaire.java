package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.Nullable;

import com.google.firebase.firestore.PropertyName;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ReportQuestionnaire {
    @Nullable
    private String waterDepth; // "ankle" | "knee" | "waist_plus" | "not_applicable"!
    @Nullable
    private String routePassable; // "passable" | "partially_blocked" | "impassable"!

    public ReportQuestionnaire() {}

    public ReportQuestionnaire(@Nullable String waterDepth, @Nullable String routePassable) {
        this.waterDepth = waterDepth;
        this.routePassable = routePassable;
    }

    @Nullable
    public static ReportQuestionnaire fromJson(@Nullable JSONObject json) {
        if (json == null) return null;
        ReportQuestionnaire q = new ReportQuestionnaire();
        q.waterDepth = json.isNull("water_depth") ? null : json.optString("water_depth", null);
        q.routePassable = json.isNull("route_passable") ? null : json.optString("route_passable", null);
        return q;
    }

    public Map<String, Object> toFirestoreMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("water_depth", waterDepth);
        map.put("route_passable", routePassable);
        return map;
    }

    @PropertyName("water_depth")
    @Nullable
    public String getWaterDepth() {
        return waterDepth;
    }

    @PropertyName("water_depth")
    public void setWaterDepth(@Nullable String waterDepth) {
        this.waterDepth = waterDepth;
    }

    @PropertyName("route_passable")
    @Nullable
    public String getRoutePassable() {
        return routePassable;
    }

    @PropertyName("route_passable")
    public void setRoutePassable(@Nullable String routePassable) {
        this.routePassable = routePassable;
    }

}
