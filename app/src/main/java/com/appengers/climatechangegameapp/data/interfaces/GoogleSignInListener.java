package com.appengers.climatechangegameapp.data.interfaces;

import com.google.firebase.auth.FirebaseUser;

public interface GoogleSignInListener {
    void onSuccess(FirebaseUser user);
    void onError(String rawErrorMessage);
    void onCancelled();
}
