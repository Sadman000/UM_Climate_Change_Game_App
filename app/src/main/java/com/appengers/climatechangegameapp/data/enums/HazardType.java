package com.appengers.climatechangegameapp.data.enums;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public enum HazardType {
    FLASH_FLOOD("flash_flood", "Flash Flood"),
    BLOCKED_ROUTE("blocked_route", "Blocked Route"),
    FALLEN_TREE("fallen_tree", "Fallen Tree");

    private final String value;
    private final String displayName;

    HazardType(String value, String displayName) {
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
    public static HazardType fromValue(@Nullable String raw) {
        if (raw == null) return FLASH_FLOOD;
        for (HazardType type : values()) {
            if (type.value.equalsIgnoreCase(raw) || type.name().equalsIgnoreCase(raw)) {
                return type;
            }
        }
        return FLASH_FLOOD;
    }
}
