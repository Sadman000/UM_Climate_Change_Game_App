package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.data.enums.ReportStatus;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.PropertyName;

import org.json.JSONObject;

import java.util.Date;

public class IncidentTimelineItem {

    private int step;
    private String status = ReportStatus.PENDING_VERIFICATION.getValue();
    @Nullable
    private String title;
    @Nullable
    private String note;
    @Nullable
    private String actorName;
    @Nullable
    private String actorRole; // "reporter" | "ai" | "community" | "authority" >.<> <== can only be these
    @Nullable
    private String photoUrl;
    @Nullable
    private Date timestamp;

    public IncidentTimelineItem() {}

    public static IncidentTimelineItem fromJson(@Nullable JSONObject json) {
        if (json == null) return null;
        IncidentTimelineItem item = new IncidentTimelineItem();
        item.step = json.optInt("step", 0);
        item.status = json.optString("status", ReportStatus.PENDING_VERIFICATION.getValue());
        item.title = json.isNull("title") ? null : json.optString("title", null);
        item.note = json.isNull("note") ? null : json.optString("note", null);
        item.actorName = json.isNull("actor_name") ? null : json.optString("actor_name", null);
        item.actorRole = json.isNull("actor_role") ? null : json.optString("actor_role", null);
        item.photoUrl = json.isNull("photo_url") ? null : json.optString("photo_url", null);

        item.timestamp = ReportData.parseJsonDate(json, "timestamp");
        return item;
    }

    public int getStep() {
        return step;
    }

    public void setStep(int step) {
        this.step = step;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Exclude
    public ReportStatus getStatusEnum() {
        return ReportStatus.fromValue(status);
    }

    @Nullable
    public String getTitle() {
        return title;
    }

    public void setTitle(@Nullable String title) {
        this.title = title;
    }

    @Nullable
    public String getNote() {
        return note;
    }

    public void setNote(@Nullable String note) {
        this.note = note;
    }

    @PropertyName("actor_name")
    @Nullable
    public String getActorName() {
        return actorName;
    }

    @PropertyName("actor_name")
    public void setActorName(@Nullable String actorName) {
        this.actorName = actorName;
    }

    @PropertyName("actor_role")
    @Nullable
    public String getActorRole() {
        return actorRole;
    }

    @PropertyName("actor_role")
    public void setActorRole(@Nullable String actorRole) {
        this.actorRole = actorRole;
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

    @Nullable
    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(@Nullable Date timestamp) {
        this.timestamp = timestamp;
    }
}
