package com.appengers.climatechangegameapp.data.interfaces;

import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.utils.ErrorTranslator;
import com.google.firebase.auth.FirebaseUser;

public interface AuthCallback {
    void onSuccess(FirebaseUser user);
    void onError(String message);

    default void onAccountCollision(@Nullable String email) {
        onError(ErrorTranslator.translateErrorCode("GOOGLE_SIGN_IN_FAILURE_INTEGRATION"));
    }
}
