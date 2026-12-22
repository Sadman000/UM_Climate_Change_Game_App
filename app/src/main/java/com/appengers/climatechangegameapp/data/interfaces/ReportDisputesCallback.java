package com.appengers.climatechangegameapp.data.interfaces;

import androidx.annotation.NonNull;

import com.appengers.climatechangegameapp.data.model.ReportDispute;

import java.util.List;

public interface ReportDisputesCallback {
    void onDisputesLoaded(@NonNull List<ReportDispute> disputes);
}
