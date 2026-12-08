package com.appengers.climatechangegameapp.data.interfaces;

public interface AccountConflictCallback {
    void onMergeAndSignIn();
    void onOverwriteLocalAndSignIn();
    default void onCancelled() {}
}
