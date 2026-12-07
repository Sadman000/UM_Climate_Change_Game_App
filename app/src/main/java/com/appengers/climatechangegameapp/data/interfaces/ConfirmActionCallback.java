package com.appengers.climatechangegameapp.data.interfaces;

public interface ConfirmActionCallback {
    void onConfirmed();
    default void onCancelled() {}
}
