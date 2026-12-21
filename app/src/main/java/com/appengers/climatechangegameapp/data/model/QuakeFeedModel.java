package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class QuakeFeedModel {

    private boolean success;
    @Nullable
    private String scope;
    private int count;
    @Nullable
    private String lastUpdated;
    @NonNull
    private List<QuakeSource> sourcesAvailable = new ArrayList<>();
    @NonNull
    private List<QuakeEventModel> events = new ArrayList<>();

    public QuakeFeedModel() {}

    @Nullable
    public static QuakeFeedModel fromJson(@Nullable JSONObject json) {
        if (json == null) return null;

        QuakeFeedModel feed = new QuakeFeedModel();
        feed.success = json.optBoolean("success", false);
        feed.scope = json.isNull("scope") ? null : json.optString("scope", null);
        feed.count = json.optInt("count", 0);
        feed.lastUpdated = json.isNull("last_updated") ? null : json.optString("last_updated", null);
        feed.sourcesAvailable = QuakeSource.fromJsonArray(json.optJSONArray("sources_available"));

        JSONArray dataArr = json.optJSONArray("data");
        if (dataArr != null) {
            for (int i = 0; i < dataArr.length(); i++) {
                QuakeEventModel event = QuakeEventModel.fromJson(dataArr.optJSONObject(i));
                if (event != null) {
                    feed.events.add(event);
                }
            }
        }
        return feed;
    }

    public boolean isSuccess() {
        return success;
    }

    @Nullable
    public String getScope() {
        return scope;
    }

    public int getCount() {
        return count;
    }

    @Nullable
    public String getLastUpdated() {
        return lastUpdated;
    }

    @NonNull
    public List<QuakeSource> getSourcesAvailable() {
        return sourcesAvailable;
    }

    @NonNull
    public List<QuakeEventModel> getEvents() {
        return events;
    }
}
