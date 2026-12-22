package com.appengers.climatechangegameapp.data.interfaces;

import androidx.annotation.Nullable;

public interface DisputeStatusCallback {
    void onResult(boolean hasDisputed, @Nullable String reason);
}
