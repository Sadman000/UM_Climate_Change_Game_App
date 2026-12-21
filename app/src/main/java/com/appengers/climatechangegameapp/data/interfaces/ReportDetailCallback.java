package com.appengers.climatechangegameapp.data.interfaces;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.data.model.ReportData;

public interface ReportDetailCallback {
    void onReportUpdated(@Nullable ReportData report);
    void onError(@NonNull String message);
}
