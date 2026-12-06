package com.appengers.climatechangegameapp.data.repository;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.AuthCallback;
import com.appengers.climatechangegameapp.utils.CrashlyticsManager;
import com.appengers.climatechangegameapp.utils.ErrorTranslator;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class AuthRepository {
    private static AuthRepository instance;
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    @Nullable
    private AuthCredential pendingGoogleCredential;
    @Nullable
    private String pendingGoogleEmail;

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
                            clearPendingCredential();
                            CrashlyticsManager.updateUserContext(res.getUser());
                            authCallback.onSuccess(res.getUser());
                        })
                        .addOnFailureListener(error -> {
                            if (error instanceof FirebaseAuthUserCollisionException) {
                                pendingGoogleCredential = cred;
                                pendingGoogleEmail = account.getEmail();
                                authCallback.onAccountCollision(account.getEmail());
                                return;
                            }
                            CrashlyticsManager.logException("GOOGLE_SIGN_IN", "ANONYMOUS_TO_REGISTERED_INTEGRATION_FAILURE", error);
                            authCallback.onError(ErrorTranslator.translateErrorCode("GOOGLE_SIGN_IN_FAILURE_INTEGRATION"));
                        });
            } else {
                signInDirectlyWithCredential(cred, authCallback);
            }
        } catch (ApiException e) {
            CrashlyticsManager.logException("GOOGLE_SIGN_IN", "APIEXCEPTION_ERROR");
            authCallback.onError(ErrorTranslator.translateErrorCode("GOOGLE_SIGN_IN_FAILURE_SADCAT"));
        }
    }

    public void signInWithPendingCredential(AuthCallback authCallback) {
        if (pendingGoogleCredential == null) {
            authCallback.onError(ErrorTranslator.translateErrorCode("GOOGLE_SIGN_IN_FAILURE_NULL_ACCOUNT"));
            return;
        }
        AuthCredential cred = pendingGoogleCredential;
        signInDirectlyWithCredential(cred, authCallback);
    }

    public void clearPendingCredential() {
        pendingGoogleCredential = null;
        pendingGoogleEmail = null;
    }

    @Nullable
    public String getPendingGoogleEmail() {
        return pendingGoogleEmail;
    }

    private void signInDirectlyWithCredential(AuthCredential cred, AuthCallback authCallback) {
        auth.signInWithCredential(cred)
                .addOnSuccessListener(res -> {
                    clearPendingCredential();
                    CrashlyticsManager.updateUserContext(res.getUser());
                    authCallback.onSuccess(res.getUser());
                })
                .addOnFailureListener(error -> {
                    CrashlyticsManager.logException("GOOGLE_SIGN_IN", "NEW_ACCOUNT_FAILED", error);
                    authCallback.onError(ErrorTranslator.translateErrorCode("GOOGLE_SIGN_IN_FAILURE_NEW_ACCOUNT"));
                });
    }

    public void signOut(Context context) {
        clearPendingCredential();
        auth.signOut();
        GoogleSignIn.getClient(context, GoogleSignInOptions.DEFAULT_SIGN_IN).signOut();
    }
}
