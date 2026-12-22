package com.appengers.climatechangegameapp.data.enums;

public enum PreparednessItemStatus {
    STATUS_EXPIRED("EXPIRED"),
    STATUS_CHECKED_DUE("CHECKED_DUE"),
    STATUS_EXPIRED_SOON("EXPIRED_SOON"),
    STATUS_CHECK_SOON("CHECK_SOON"),
    STATUS_READY("READY");

    private final String status;

    PreparednessItemStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
