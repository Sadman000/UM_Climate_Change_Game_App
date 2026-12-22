package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.Nullable;

import com.google.firebase.firestore.PropertyName;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ReportLocalPrecheck {
    private boolean ranLocally;
    private double deviceRamGb;
    @Nullable
    private String sceneLabel;
    private double sceneConfidence;
    private boolean waterDetected;
    private double waterConfidence;
    private double waterCoveragePercent;
    @Nullable
    private String skippedReason;

    public ReportLocalPrecheck() {}

    @Nullable
    public static ReportLocalPrecheck fromJson(@Nullable JSONObject json) {
        if (json == null) return null;
        ReportLocalPrecheck precheck = new ReportLocalPrecheck();
        precheck.ranLocally = json.optBoolean("ran_locally", false);
        precheck.deviceRamGb = json.optDouble("device_ram_gb", 0.0);
        precheck.sceneLabel = json.isNull("scene_label") ? null : json.optString("scene_label", null);
        precheck.sceneConfidence = json.optDouble("scene_confidence", 0.0);
        precheck.waterDetected = json.optBoolean("water_detected", false);
        precheck.waterConfidence = json.optDouble("water_confidence", 0.0);
        precheck.waterCoveragePercent = json.optDouble("water_coverage_percent", 0.0);
        precheck.skippedReason = json.isNull("skipped_reason") ? null : json.optString("skipped_reason", null);
        return precheck;
    }

    public Map<String, Object> toFirestoreMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("ran_locally", ranLocally);
        map.put("device_ram_gb", deviceRamGb);
        map.put("scene_label", sceneLabel);
        map.put("scene_confidence", sceneConfidence);
        map.put("water_detected", waterDetected);
        map.put("water_confidence", waterConfidence);
        map.put("water_coverage_percent", waterCoveragePercent);
        map.put("skipped_reason", skippedReason);
        return map;
    }

    @PropertyName("ran_locally")
    public boolean isRanLocally() {
        return ranLocally;
    }

    @PropertyName("ran_locally")
    public void setRanLocally(boolean ranLocally) {
        this.ranLocally = ranLocally;
    }

    @PropertyName("device_ram_gb")
    public double getDeviceRamGb() {
        return deviceRamGb;
    }

    @PropertyName("device_ram_gb")
    public void setDeviceRamGb(double deviceRamGb) {
        this.deviceRamGb = deviceRamGb;
    }

    @PropertyName("scene_label")
    @Nullable
    public String getSceneLabel() {
        return sceneLabel;
    }

    @PropertyName("scene_label")
    public void setSceneLabel(@Nullable String sceneLabel) {
        this.sceneLabel = sceneLabel;
    }

    @PropertyName("scene_confidence")
    public double getSceneConfidence() {
        return sceneConfidence;
    }

    @PropertyName("scene_confidence")
    public void setSceneConfidence(double sceneConfidence) {
        this.sceneConfidence = sceneConfidence;
    }

    @PropertyName("water_detected")
    public boolean isWaterDetected() {
        return waterDetected;
    }

    @PropertyName("water_detected")
    public void setWaterDetected(boolean waterDetected) {
        this.waterDetected = waterDetected;
    }

    @PropertyName("water_confidence")
    public double getWaterConfidence() {
        return waterConfidence;
    }

    @PropertyName("water_confidence")
    public void setWaterConfidence(double waterConfidence) {
        this.waterConfidence = waterConfidence;
    }

    @PropertyName("water_coverage_percent")
    public double getWaterCoveragePercent() {
        return waterCoveragePercent;
    }

    @PropertyName("water_coverage_percent")
    public void setWaterCoveragePercent(double waterCoveragePercent) {
        this.waterCoveragePercent = waterCoveragePercent;
    }

    @PropertyName("skipped_reason")
    @Nullable
    public String getSkippedReason() {
        return skippedReason;
    }

    @PropertyName("skipped_reason")
    public void setSkippedReason(@Nullable String skippedReason) {
        this.skippedReason = skippedReason;
    }
}
