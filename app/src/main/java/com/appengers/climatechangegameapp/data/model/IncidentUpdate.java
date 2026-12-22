package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.data.enums.ReportStatus;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.PropertyName;

import org.json.JSONObject;

import java.util.Date;

public class IncidentUpdate {
    @Nullable
    private String reportId;
    private int updateNumber;
    @Nullable
    private String updatedByName;
    @Nullable
    private String updatedByRole;
    private String status = ReportStatus.PENDING_VERIFICATION.getValue();
    @Nullable
    private String message;
    @Nullable
    private String photoUrl;
    @Nullable
    private Date updatedAt;

    public IncidentUpdate() {}

    public static IncidentUpdate fromJson(@Nullable JSONObject json) {
        if (json == null) return null;
        IncidentUpdate update = new IncidentUpdate();
        update.reportId = json.isNull("report_id") ? null : json.optString("report_id", null);
        update.updateNumber = json.optInt("update_number", 1);
        update.updatedByName = json.isNull("updated_by_name") ? null : json.optString("updated_by_name", null);
        update.updatedByRole = json.isNull("updated_by_role") ? null : json.optString("updated_by_role", null);
        update.status = json.optString("status", ReportStatus.PENDING_VERIFICATION.getValue());
        update.message = json.isNull("message") ? null : json.optString("message", null);
        update.photoUrl = json.isNull("photo_url") ? null : json.optString("photo_url", null);

        update.updatedAt = ReportData.parseJsonDate(json, "updated_at");
        return update;
    }

    @PropertyName("report_id")
    @Nullable
    public String getReportId() {
        return reportId;
    }

    @PropertyName("report_id")
    public void setReportId(@Nullable String reportId) {
        this.reportId = reportId;
    }

    @PropertyName("update_number")
    public int getUpdateNumber() {
        return updateNumber;
    }

    @PropertyName("update_number")
    public void setUpdateNumber(int updateNumber) {
        this.updateNumber = updateNumber;
    }

    @PropertyName("updated_by_name")
    @Nullable
    public String getUpdatedByName() {
        return updatedByName;
    }

    @PropertyName("updated_by_name")
    public void setUpdatedByName(@Nullable String updatedByName) {
        this.updatedByName = updatedByName;
    }

    @PropertyName("updated_by_role")
    @Nullable
    public String getUpdatedByRole() {
        return updatedByRole;
    }

    @PropertyName("updated_by_role")
    public void setUpdatedByRole(@Nullable String updatedByRole) {
        this.updatedByRole = updatedByRole;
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
    public String getMessage() {
        return message;
    }

    public void setMessage(@Nullable String message) {
        this.message = message;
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

    @PropertyName("updated_at")
    @Nullable
    public Date getUpdatedAt() {
        return updatedAt;
    }

    @PropertyName("updated_at")
    public void setUpdatedAt(@Nullable Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
