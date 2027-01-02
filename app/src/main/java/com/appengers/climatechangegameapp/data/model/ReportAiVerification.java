package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.Nullable;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.PropertyName;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReportAiVerification {
    private boolean verified;
    @Nullable
    private String overview;
    private double confidenceScore;
    @Nullable
    private Date verifiedAt;
    private List<String> detectedHazards = new ArrayList<>();
    @Nullable
    private String rejectionReason;
    @Nullable
    private String modelVersion;

    public ReportAiVerification() {}

    public static ReportAiVerification fromJson(@Nullable JSONObject json) {
        if (json == null) return null;
        ReportAiVerification verification = new ReportAiVerification();
        verification.verified = json.optBoolean("verified", false);
        verification.overview = json.isNull("overview") ? null : json.optString("overview", null);
        verification.confidenceScore = json.optDouble("confidence_score", 0.0);

        verification.verifiedAt = ReportData.parseJsonDate(json, "verified_at");

        JSONArray hazardsArray = json.optJSONArray("detected_hazards");
        if (hazardsArray != null) {
            for (int i = 0; i < hazardsArray.length(); i++) {
                String label = hazardsArray.optString(i, null);
                if (label != null && !label.isEmpty()) {
                    verification.detectedHazards.add(label);
                }
            }
        }

        verification.rejectionReason = json.isNull("rejection_reason")
                ? null : json.optString("rejection_reason", null);
        verification.modelVersion = json.isNull("model_version")
                ? null : json.optString("model_version", null);
        return verification;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    @Nullable
    public String getOverview() {
        return overview;
    }

    public void setOverview(@Nullable String overview) {
        this.overview = overview;
    }

    @PropertyName("confidence_score")
    public double getConfidenceScore() {
        return confidenceScore;
    }

    @PropertyName("confidence_score")
    public void setConfidenceScore(double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    @PropertyName("verified_at")
    @Nullable
    public Date getVerifiedAt() {
        return verifiedAt;
    }

    @PropertyName("verified_at")
    public void setVerifiedAt(@Nullable Date verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    @PropertyName("detected_hazards")
    public List<String> getDetectedHazards() {
        return detectedHazards;
    }

    @PropertyName("detected_hazards")
    public void setDetectedHazards(@Nullable List<String> detectedHazards) {
        this.detectedHazards = detectedHazards != null ? detectedHazards : new ArrayList<>();
    }

    @PropertyName("rejection_reason")
    @Nullable
    public String getRejectionReason() {
        return rejectionReason;
    }

    @PropertyName("rejection_reason")
    public void setRejectionReason(@Nullable String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    @PropertyName("model_version")
    @Nullable
    public String getModelVersion() {
        return modelVersion;
    }

    @PropertyName("model_version")
    public void setModelVersion(@Nullable String modelVersion) {
        this.modelVersion = modelVersion;
    }

    @Exclude
    public boolean isManualReview() {
        return "manual_review".equalsIgnoreCase(modelVersion);
    }
}
