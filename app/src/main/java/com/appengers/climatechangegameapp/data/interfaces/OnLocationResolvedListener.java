package com.appengers.climatechangegameapp.data.interfaces;

import androidx.annotation.Nullable;

public interface OnLocationResolvedListener {
    void onLocationResolved(String state, @Nullable String district, double lat, double lng, boolean isGPS);
}
