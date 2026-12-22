package com.appengers.climatechangegameapp.data.interfaces;

import com.appengers.climatechangegameapp.data.model.QuakeEventModel;

public interface QuakeDetailCallback {
    void onSuccess(QuakeEventModel quake);
    void onError(String message);
}
