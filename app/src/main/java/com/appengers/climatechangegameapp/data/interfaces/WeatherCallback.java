package com.appengers.climatechangegameapp.data.interfaces;

import com.appengers.climatechangegameapp.data.model.WeatherOverviewModel;

public interface WeatherCallback {
    void onSuccess(WeatherOverviewModel overview);
    void onError(String message);
}

