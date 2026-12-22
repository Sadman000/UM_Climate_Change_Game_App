package com.appengers.climatechangegameapp.data.interfaces;

import androidx.annotation.NonNull;

public interface ReportActionCallback {
    void onSuccess();
    void onError(@NonNull String message);
}
