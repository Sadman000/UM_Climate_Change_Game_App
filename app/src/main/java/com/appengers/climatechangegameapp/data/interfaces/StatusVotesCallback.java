package com.appengers.climatechangegameapp.data.interfaces;

import androidx.annotation.NonNull;

import com.appengers.climatechangegameapp.data.model.ReportStatusVoteSummary;

public interface StatusVotesCallback {
    void onVotesUpdated(@NonNull ReportStatusVoteSummary summary);
}
