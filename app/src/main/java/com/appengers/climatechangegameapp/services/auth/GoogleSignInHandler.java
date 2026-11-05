package com.appengers.climatechangegameapp.services.auth;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.appengers.climatechangegameapp.data.interfaces.AuthCallback;
import com.appengers.climatechangegameapp.data.interfaces.GoogleSignInListener;
import com.appengers.climatechangegameapp.data.repository.AuthRepository;
import com.google.firebase.auth.FirebaseUser;

public class GoogleSignInHandler {

    private final ActivityResultLauncher<Intent> launcher;
    private final AuthRepository authRepository = AuthRepository.getInstance();

    public GoogleSignInHandler(ComponentActivity activity, GoogleSignInListener listener) {
        this.launcher = activity.registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        authRepository.handleGoogleSignIn(result.getData(), new AuthCallback() {
                            @Override
                            public void onSuccess(FirebaseUser user) {
                                if (listener != null) {
                                    listener.onSuccess(user);
                                }
                            }

                            @Override
                            public void onError(String rawErrorMessage) {
                                if (listener != null) {
                                    listener.onError(rawErrorMessage);
                                }
                            }
                        });
                    } else {
                        if (listener != null) {
                            listener.onCancelled();
                        }
                    }
                }
        );
    }

    public void launch(Context context) {
        Intent signInIntent = authRepository.getGoogleSignInIntent(context);
        launcher.launch(signInIntent);
    }
}
