package com.appengers.climatechangegameapp.data.interfaces;

import androidx.annotation.NonNull;

import com.appengers.climatechangegameapp.data.model.ReportData;

public interface ReportSubmitCallback {
    void onSuccess(@NonNull ReportData report);
    void onError(@NonNull String message);
}
