package com.appengers.climatechangegameapp.data.enums;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public enum ReportStatus {
    PENDING_VERIFICATION("pending_verification", "Pending AI Prescreen"),
    VERIFIED("verified", "AI-Prescreened"),
    SUBSIDING("subsiding", "Subsiding"),
    RESOLVED("resolved", "Resolved"),
    REJECTED("rejected", "Rejected");

    private final String value;
    private final String displayName;

    ReportStatus(String value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    @NonNull
    public String getValue() {
        return value;
    }

    @NonNull
    public String getDisplayName() {
        return displayName;
    }

    @NonNull
    public static ReportStatus fromValue(@Nullable String raw) {
        if (raw == null) return PENDING_VERIFICATION;
        for (ReportStatus status : values()) {
            if (status.value.equalsIgnoreCase(raw) || status.name().equalsIgnoreCase(raw)) {
                return status;
            }
        }
        return PENDING_VERIFICATION;
    }
}
