package com.appengers.climatechangegameapp.data.repository;

import android.content.Context;
import android.content.Intent;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.AuthCallback;
import com.appengers.climatechangegameapp.utils.CrashlyticsManager;
import com.appengers.climatechangegameapp.utils.ErrorTranslator;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.firebase.auth.GoogleAuthCredential;
import com.google.firebase.auth.GoogleAuthProvider;

public class AuthRepository {
    private static AuthRepository instance;
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private AuthRepository() {}

    public static AuthRepository getInstance() {
        if (instance == null) {
            instance = new AuthRepository();
        }
        return instance;
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public boolean isGuest() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null && user.isAnonymous();
    }

    public void ensureAuthentication(AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            CrashlyticsManager.updateUserContext(user);
            callback.onSuccess(user);
            return;
        }
        signInAsGuest(callback, false);
    }

    public void signInAsGuest(AuthCallback callback, boolean log) {
        auth.signInAnonymously()
                .addOnSuccessListener(res -> {
                    CrashlyticsManager.updateUserContext(res.getUser());
                    callback.onSuccess(res.getUser());
                })
                .addOnFailureListener(error -> {
                    CrashlyticsManager.logException("GOOGLE_SIGN_IN", "Anonymous Sign in failed :c", error);
                    if (log) {
                        callback.onError(ErrorTranslator.translateErrorCode("GOOGLE_SIGN_IN_ANONYMOUS_FAILURE"));
                    }
                });
    }

    public Intent getGoogleSignInIntent(Context context) {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(context.getString(R.string.default_web_client_id))
                .requestEmail()
                .setHostedDomain("siswa.um.edu.my")
                .build();

        GoogleSignInClient client = GoogleSignIn.getClient(context, gso);
        return client.getSignInIntent();
    }

    public void handleGoogleSignIn(Intent intent, AuthCallback authCallback) {
        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(intent);

        try {
            GoogleSignInAccount account = task.getResult(ApiException.class);
            if (account == null || account.getIdToken() == null) {
                authCallback.onError(ErrorTranslator.translateErrorCode("GOOGLE_SIGN_IN_FAILURE_NULL_ACCOUNT"));
                CrashlyticsManager.logException("GOOGLE_SIGN_IN", "FAILURE_NULL_ACCOUNT");
                return;
            }

            AuthCredential cred = GoogleAuthProvider.getCredential(account.getIdToken(), null);
            FirebaseUser currentUser = auth.getCurrentUser();

            if (currentUser != null && currentUser.isAnonymous()) {
                currentUser.linkWithCredential(cred)
                        .addOnSuccessListener(res -> {
                            CrashlyticsManager.updateUserContext(res.getUser());
                            authCallback.onSuccess(res.getUser());
                        })
                        .addOnFailureListener(error -> {
                            CrashlyticsManager.logException("GOOGLE_SIGN_IN", "ANONYMOUS_TO_REGISTERED_INTEGRATION_FAILURE", error);
                            authCallback.onError(ErrorTranslator.translateErrorCode("GOOGLE_SIGN_IN_FAILURE_INTEGRATION"));
                        });
            } else {
                auth.signInWithCredential(cred)
                        .addOnSuccessListener(res -> {
                            CrashlyticsManager.updateUserContext(res.getUser());
                            authCallback.onSuccess(res.getUser());
                        })
                        .addOnFailureListener(error -> {
                            CrashlyticsManager.logException("GOOGLE_SIGN_IN", "NEW_ACCOUNT_FAILED", error);
                            authCallback.onError(ErrorTranslator.translateErrorCode("GOOGLE_SIGN_IN_FAILURE_NEW_ACCOUNT"));
                        });
            }
        } catch (ApiException e) {
            CrashlyticsManager.logException("GOOGLE_SIGN_IN", "APIEXCEPTION_ERROR");
            authCallback.onError(ErrorTranslator.translateErrorCode("GOOGLE_SIGN_IN_FAILURE_SADCAT"));
        }

    }

    public void signOut(Context context) {
        auth.signOut();
        GoogleSignIn.getClient(context, GoogleSignInOptions.DEFAULT_SIGN_IN).signOut();
    }
}
