package com.appengers.climatechangegameapp.data.model;

import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Date;
import java.util.Locale;

/**
 * Represents a user-submitted dispute or false-rejection appeal stored at
 * flood_reports/{reportId}/disputes/{uid}.
 */
public class ReportDispute {

    @Nullable
    private String uid;
    @Nullable
    private String reason;
    @Nullable
    private String note;
    @Nullable
    private Date createdAt;

    public ReportDispute() {}

    public ReportDispute(@Nullable String uid, @Nullable String reason, @Nullable String note, @Nullable Date createdAt) {
        this.uid = uid;
        this.reason = reason;
        this.note = note;
        this.createdAt = createdAt;
    }

    @Nullable
    public String getUid() {
        return uid;
    }

    public void setUid(@Nullable String uid) {
        this.uid = uid;
    }

    @Nullable
    public String getReason() {
        return reason;
    }

    public void setReason(@Nullable String reason) {
        this.reason = reason;
    }

    @Nullable
    public String getNote() {
        return note;
    }

    public void setNote(@Nullable String note) {
        this.note = note;
    }

    @Nullable
    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(@Nullable Date createdAt) {
        this.createdAt = createdAt;
    }

    @NonNull
    public String getDisplayReason() {
        if (TextUtils.isEmpty(reason)) {
            return "Dispute";
        }
        switch (reason.trim().toLowerCase(Locale.US)) {
            case "not_a_flood":
                return "Not a flood / hazard";
            case "old_photo_repost":
                return "Old photo or repost";
            case "wrong_location":
                return "Wrong location";
            case "flood_subsided":
                return "Hazard has subsided";
            case "false_rejection_appeal":
                return "False rejection appeal";
            default:
                String cleaned = reason.trim().replace('_', ' ');
                return cleaned.substring(0, 1).toUpperCase(Locale.US)
                        + (cleaned.length() > 1 ? cleaned.substring(1).toLowerCase(Locale.US) : "");
        }
    }
}
