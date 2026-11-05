package com.appengers.climatechangegameapp.data.interfaces;

import com.google.firebase.auth.FirebaseUser;

public interface AuthCallback {
    void onSuccess(FirebaseUser user);
    void onError(String message);
}
