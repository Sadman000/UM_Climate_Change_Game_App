package com.appengers.climatechangegameapp.data.interfaces;

import com.appengers.climatechangegameapp.data.model.StateModel;

import java.util.List;

public interface GeoCallback {
    void onSuccess(List<StateModel> states);
    void onError(String message);
}
