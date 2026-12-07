package com.appengers.climatechangegameapp.data.interfaces;

import androidx.annotation.Nullable;

public interface CreateContainerCallback {
    void onCreateContainer(String name, @Nullable String locationNote);
}
