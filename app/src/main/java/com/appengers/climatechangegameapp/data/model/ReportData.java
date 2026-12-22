package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.data.enums.HazardType;
import com.appengers.climatechangegameapp.data.enums.ReportStatus;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.PropertyName;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ReportData {
    private String id = UUID.randomUUID().toString();
    @Nullable
    private String reportNumber;
    @Nullable
    private String reporterUid;
    @Nullable
    private String reporterName;
    private String hazardType = HazardType.FLASH_FLOOD.getValue();
    @Nullable
    private String severity;
    private String status = ReportStatus.PENDING_VERIFICATION.getValue();
    private boolean publicVisible = false;

    @Nullable
    private String description;
    @Nullable
    private String photoUrl;
    @Nullable
    private String photoStoragePath;
    @Nullable
    private String videoUrl;
    @Nullable
    private String videoStoragePath;

    @Nullable
    private ReportLocation location;
    @Nullable
    private ReportQuestionnaire questionnaire;
    @Nullable
    private ReportLocalPrecheck localPrecheck;
    @Nullable
    private ReportAiVerification verification;
    @Nullable
    private Double confidenceScore;
    @Nullable
    private SafeSpot nearestSafeSpot;
    @Nullable
    private IncidentUpdate latestUpdate;

    private int verificationCount = 0;
    @Exclude
    private boolean hasCurrentUserVerified = false;
    @Exclude
    private int disputeCount = 0;

    private List<IncidentTimelineItem> timeline = new ArrayList<>();

    @Nullable
    private Date createdAt;
    @Nullable
    private Date updatedAt;
    @Nullable
    private Date resolvedAt;

    public ReportData() {
        Date now = new Date();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public static ReportData fromJson(@Nullable JSONObject json) {
        if (json == null) return null;
        ReportData report = new ReportData();
        report.id = json.optString("id", UUID.randomUUID().toString());
        report.reportNumber = json.isNull("report_number") ? null : json.optString("report_number", null);
        report.reporterUid = json.isNull("reporter_uid") ? null : json.optString("reporter_uid", null);
        report.reporterName = json.isNull("reporter_name") ? null : json.optString("reporter_name", null);
        report.hazardType = json.optString("hazard_type", HazardType.FLASH_FLOOD.getValue());
        report.severity = json.isNull("severity") ? null : json.optString("severity", null);
        report.status = json.optString("status", ReportStatus.PENDING_VERIFICATION.getValue());
        report.publicVisible = json.optBoolean("public_visible", false);

        report.description = json.isNull("description") ? null : json.optString("description", null);
        report.photoUrl = json.isNull("photo_url") ? null : json.optString("photo_url", null);
        report.photoStoragePath = json.isNull("photo_storage_path") ? null : json.optString("photo_storage_path", null);
        report.videoUrl = json.isNull("video_url") ? null : json.optString("video_url", null);
        report.videoStoragePath = json.isNull("video_storage_path") ? null : json.optString("video_storage_path", null);

        report.location = ReportLocation.fromJson(json.optJSONObject("location"));
        report.questionnaire = ReportQuestionnaire.fromJson(json.optJSONObject("questionnaire"));
        report.localPrecheck = ReportLocalPrecheck.fromJson(json.optJSONObject("local_precheck"));
        report.verification = ReportAiVerification.fromJson(json.optJSONObject("verification"));
        report.confidenceScore = json.has("confidence_score") && !json.isNull("confidence_score")
                ? json.optDouble("confidence_score") : null;
        report.nearestSafeSpot = SafeSpot.fromJson(json.optJSONObject("nearest_safe_spot"));
        report.latestUpdate = IncidentUpdate.fromJson(json.optJSONObject("latest_update"));

        report.verificationCount = json.optInt("verification_count", 0);
        report.hasCurrentUserVerified = json.optBoolean("has_current_user_verified", false);

        JSONArray timelineArr = json.optJSONArray("timeline");
        if (timelineArr != null) {
            for (int i = 0; i < timelineArr.length(); i++) {
                IncidentTimelineItem item = IncidentTimelineItem.fromJson(timelineArr.optJSONObject(i));
                if (item != null) {
                    report.timeline.add(item);
                }
            }
        }

        report.createdAt = parseJsonDate(json, "created_at");
        report.updatedAt = parseJsonDate(json, "updated_at");
        report.resolvedAt = parseJsonDate(json, "resolved_at");
        return report;
    }

    @Nullable
    static Date parseJsonDate(@Nullable JSONObject json, @Nullable String key) {
        if (json == null || key == null || !json.has(key) || json.isNull(key)) {
            return null;
        }
        Object raw = json.opt(key);
        if (raw instanceof Number) {
            long ms = ((Number) raw).longValue();
            return ms > 0 ? new Date(ms) : null;
        }
        if (raw instanceof String) {
            String str = ((String) raw).trim();
            if (str.isEmpty()) return null;
            try {
                return Date.from(Instant.parse(str));
            } catch (Exception ignored) {
                try {
                    return Date.from(OffsetDateTime.parse(str).toInstant());
                } catch (Exception ignoredAgain) {
                    return null;
                }
            }
        }
        return null;
    }

    public Map<String, Object> toFirestoreCreateMap() {
        Date now = new Date();
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("reporter_uid", reporterUid);
        map.put("reporter_name", reporterName);
        map.put("hazard_type", hazardType);
        map.put("severity", severity);
        map.put("status", ReportStatus.PENDING_VERIFICATION.getValue());
        map.put("public_visible", false);
        map.put("description", description);
        map.put("photo_url", photoUrl);
        map.put("photo_storage_path", photoStoragePath);
        map.put("video_url", videoUrl);
        map.put("video_storage_path", videoStoragePath);
        if (location != null) {
            map.put("location", location.toFirestoreMap());
        }
        if (questionnaire != null) {
            map.put("questionnaire", questionnaire.toFirestoreMap());
        }
        if (localPrecheck != null) {
            map.put("local_precheck", localPrecheck.toFirestoreMap());
        }
        map.put("verification_count", 0);
        map.put("created_at", createdAt != null ? createdAt : now);
        map.put("updated_at", updatedAt != null ? updatedAt : now);
        return map;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @PropertyName("report_number")
    @Nullable
    public String getReportNumber() {
        return reportNumber;
    }

    @PropertyName("report_number")
    public void setReportNumber(@Nullable String reportNumber) {
        this.reportNumber = reportNumber;
    }

    @PropertyName("reporter_uid")
    @Nullable
    public String getReporterUid() {
        return reporterUid;
    }

    @PropertyName("reporter_uid")
    public void setReporterUid(@Nullable String reporterUid) {
        this.reporterUid = reporterUid;
    }

    @PropertyName("reporter_name")
    @Nullable
    public String getReporterName() {
        return reporterName;
    }

    @PropertyName("reporter_name")
    public void setReporterName(@Nullable String reporterName) {
        this.reporterName = reporterName;
    }

    @PropertyName("hazard_type")
    public String getHazardType() {
        return hazardType;
    }

    @PropertyName("hazard_type")
    public void setHazardType(String hazardType) {
        this.hazardType = hazardType != null ? hazardType : HazardType.FLASH_FLOOD.getValue();
    }

    @Exclude
    public HazardType getHazardTypeEnum() {
        return HazardType.fromValue(hazardType);
    }

    @Exclude
    public void setHazardTypeEnum(@Nullable HazardType type) {
        this.hazardType = (type != null ? type : HazardType.FLASH_FLOOD).getValue();
    }

    @Nullable
    public String getSeverity() {
        return severity;
    }

    public void setSeverity(@Nullable String severity) {
        this.severity = severity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status != null ? status : ReportStatus.PENDING_VERIFICATION.getValue();
    }

    @Exclude
    public ReportStatus getStatusEnum() {
        return ReportStatus.fromValue(status);
    }

    @Exclude
    public void setStatusEnum(@Nullable ReportStatus reportStatus) {
        this.status = (reportStatus != null ? reportStatus : ReportStatus.PENDING_VERIFICATION).getValue();
    }

    @PropertyName("public_visible")
    public boolean isPublicVisible() {
        return publicVisible;
    }

    @PropertyName("public_visible")
    public void setPublicVisible(boolean publicVisible) {
        this.publicVisible = publicVisible;
    }

    @Nullable
    public String getDescription() {
        return description;
    }

    public void setDescription(@Nullable String description) {
        this.description = description;
    }

    @PropertyName("photo_url")
    @Nullable
    public String getPhotoUrl() {
        return photoUrl;
    }

    @PropertyName("photo_url")
    public void setPhotoUrl(@Nullable String photoUrl) {
        this.photoUrl = photoUrl;
    }

    @PropertyName("photo_storage_path")
    @Nullable
    public String getPhotoStoragePath() {
        return photoStoragePath;
    }

    @PropertyName("photo_storage_path")
    public void setPhotoStoragePath(@Nullable String photoStoragePath) {
        this.photoStoragePath = photoStoragePath;
    }

    @PropertyName("video_url")
    @Nullable
    public String getVideoUrl() {
        return videoUrl;
    }

    @PropertyName("video_url")
    public void setVideoUrl(@Nullable String videoUrl) {
        this.videoUrl = videoUrl;
    }

    @PropertyName("video_storage_path")
    @Nullable
    public String getVideoStoragePath() {
        return videoStoragePath;
    }

    @PropertyName("video_storage_path")
    public void setVideoStoragePath(@Nullable String videoStoragePath) {
        this.videoStoragePath = videoStoragePath;
    }

    @Nullable
    public ReportLocation getLocation() {
        return location;
    }

    public void setLocation(@Nullable ReportLocation location) {
        this.location = location;
    }

    @Nullable
    public ReportQuestionnaire getQuestionnaire() {
        return questionnaire;
    }

    public void setQuestionnaire(@Nullable ReportQuestionnaire questionnaire) {
        this.questionnaire = questionnaire;
    }

    @PropertyName("local_precheck")
    @Nullable
    public ReportLocalPrecheck getLocalPrecheck() {
        return localPrecheck;
    }

    @PropertyName("local_precheck")
    public void setLocalPrecheck(@Nullable ReportLocalPrecheck localPrecheck) {
        this.localPrecheck = localPrecheck;
    }

    @Nullable
    public ReportAiVerification getVerification() {
        return verification;
    }

    public void setVerification(@Nullable ReportAiVerification verification) {
        this.verification = verification;
    }

    @PropertyName("confidence_score")
    @Nullable
    public Double getConfidenceScore() {
        return confidenceScore;
    }

    @PropertyName("confidence_score")
    public void setConfidenceScore(@Nullable Double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    @PropertyName("nearest_safe_spot")
    @Nullable
    public SafeSpot getNearestSafeSpot() {
        return nearestSafeSpot;
    }

    @PropertyName("nearest_safe_spot")
    public void setNearestSafeSpot(@Nullable SafeSpot nearestSafeSpot) {
        this.nearestSafeSpot = nearestSafeSpot;
    }

    @PropertyName("latest_update")
    @Nullable
    public IncidentUpdate getLatestUpdate() {
        return latestUpdate;
    }

    @PropertyName("latest_update")
    public void setLatestUpdate(@Nullable IncidentUpdate latestUpdate) {
        this.latestUpdate = latestUpdate;
    }

    @PropertyName("verification_count")
    public int getVerificationCount() {
        return verificationCount;
    }

    @PropertyName("verification_count")
    public void setVerificationCount(int verificationCount) {
        this.verificationCount = Math.max(0, verificationCount);
    }

    @Exclude
    public boolean isHasCurrentUserVerified() {
        return hasCurrentUserVerified;
    }

    @Exclude
    public void setHasCurrentUserVerified(boolean hasCurrentUserVerified) {
        this.hasCurrentUserVerified = hasCurrentUserVerified;
    }

    public List<IncidentTimelineItem> getTimeline() {
        return timeline;
    }

    public void setTimeline(@Nullable List<IncidentTimelineItem> timeline) {
        this.timeline = timeline != null ? timeline : new ArrayList<>();
    }

    @Exclude
    public int getDisputeCount() {
        return disputeCount;
    }

    @Exclude
    public void setDisputeCount(int disputeCount) {
        this.disputeCount = Math.max(0, disputeCount);
    }

    @PropertyName("created_at")
    @Nullable
    public Date getCreatedAt() {
        return createdAt;
    }

    @PropertyName("created_at")
    public void setCreatedAt(@Nullable Date createdAt) {
        this.createdAt = createdAt;
    }

    @PropertyName("updated_at")
    @Nullable
    public Date getUpdatedAt() {
        return updatedAt;
    }

    @PropertyName("updated_at")
    public void setUpdatedAt(@Nullable Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    @PropertyName("resolved_at")
    @Nullable
    public Date getResolvedAt() {
        return resolvedAt;
    }

    @PropertyName("resolved_at")
    public void setResolvedAt(@Nullable Date resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
