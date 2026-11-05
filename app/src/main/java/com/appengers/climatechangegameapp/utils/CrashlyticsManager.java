package com.appengers.climatechangegameapp.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.crashlytics.FirebaseCrashlytics;

public class CrashlyticsManager {
    private static final FirebaseCrashlytics crashlytics = FirebaseCrashlytics.getInstance();

    public static void logException(@NonNull String tag, @NonNull String message) {
        crashlytics.log("[" + tag + "] " + message);
        crashlytics.recordException(new Exception(message));
    }

    public static void logException(@NonNull String tag, @NonNull String message, @NonNull Throwable throwable) {
        crashlytics.log("[" + tag + "] " + message);
        crashlytics.recordException(throwable);
    }

    public static void updateUserContext(@Nullable FirebaseUser user) {
        if (user == null) {
            crashlytics.setUserId("unauthenticated");
            crashlytics.setCustomKey("is_guest", false);
            crashlytics.setCustomKey("email_domain", "none");
            return;
        }

        crashlytics.setUserId(user.getUid());
        crashlytics.setCustomKey("is_guest", user.isAnonymous());

        String email = user.getEmail();
        if (email != null && email.contains("@")) {
            String domain = email.substring(email.indexOf("@") + 1);
            crashlytics.setCustomKey("email_domain", domain);
        } else {
            crashlytics.setCustomKey("email_domain", "anonymous");
        }
    }
}
