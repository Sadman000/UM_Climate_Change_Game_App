package com.appengers.climatechangegameapp.data.interfaces;


import com.appengers.climatechangegameapp.data.model.CoordinateModel;

public interface LocationCallback {
    void onLocationRetrieved(CoordinateModel location);
    void onError(String message);
}