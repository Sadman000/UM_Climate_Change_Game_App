package com.appengers.climatechangegameapp.data.interfaces;

import com.appengers.climatechangegameapp.data.model.QuakeFeedModel;

public interface QuakeCallback {
    void onSuccess(QuakeFeedModel feed);
    void onError(String message);
}
