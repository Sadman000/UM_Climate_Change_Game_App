package com.appengers.climatechangegameapp.data.interfaces;

import androidx.annotation.Nullable;

public interface CoordinatesCallback {
    void onSuccess(String state, @Nullable String district, double lat, double lng);
    void onError(String message);
}

