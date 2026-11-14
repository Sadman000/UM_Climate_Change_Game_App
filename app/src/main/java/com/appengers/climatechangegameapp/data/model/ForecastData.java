package com.appengers.climatechangegameapp.data.model;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ForecastData {
    private String locationName;
    private String locationCategory;
    private List<DailyForecast> sevenDays = new ArrayList<>();

    public ForecastData() {}

    public static ForecastData fromJson(JSONObject json) {
        if (json == null) return null;
        ForecastData fd = new ForecastData();
        fd.locationName = json.optString("location_name", "");
        fd.locationCategory = json.optString("location_category", "");
        JSONArray arr = json.optJSONArray("seven_days");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj != null) {
                    fd.sevenDays.add(DailyForecast.fromJson(obj));
                }
            }
        }
        return fd;
    }

    public String getLocationName() { return locationName; }
    public String getLocationCategory() { return locationCategory; }
    public List<DailyForecast> getSevenDays() { return sevenDays; }

    public DailyForecast getTodayForecast() {
        for (DailyForecast day : sevenDays) {
            if (day.isToday()) return day;
        }
        return sevenDays.isEmpty() ? null : sevenDays.get(0);
    }
}
