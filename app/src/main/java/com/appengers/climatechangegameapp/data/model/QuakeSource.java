package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class QuakeSource {

    @Nullable
    private String name;
    @Nullable
    private String title;
    @Nullable
    private String url;
    @Nullable
    private String logo;

    public QuakeSource() {}

    @Nullable
    public static QuakeSource fromJson(@Nullable JSONObject json) {
        if (json == null) return null;
        QuakeSource source = new QuakeSource();
        source.name = optNullableString(json, "name");
        source.title = optNullableString(json, "title");
        source.url = optNullableString(json, "url");
        source.logo = optNullableString(json, "logo");
        return source;
    }

    @NonNull
    public static List<QuakeSource> fromJsonArray(@Nullable JSONArray array) {
        List<QuakeSource> list = new ArrayList<>();
        if (array == null) return list;
        for (int i = 0; i < array.length(); i++) {
            QuakeSource item = fromJson(array.optJSONObject(i));
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }

    @Nullable
    private static String optNullableString(@NonNull JSONObject json, @NonNull String key) {
        if (!json.has(key) || json.isNull(key)) return null;
        String val = json.optString(key, null);
        return (val == null || val.isEmpty() || "null".equalsIgnoreCase(val)) ? null : val;
    }

    @Nullable
    public String getName() {
        return name;
    }

    @Nullable
    public String getTitle() {
        return title;
    }

    @Nullable
    public String getUrl() {
        return url;
    }

    @Nullable
    public String getLogo() {
        return logo;
    }
}
