package com.appengers.climatechangegameapp.data.model;

import org.json.JSONObject;

public class ForecastDetail {
    private String bm;
    private String en;

    public ForecastDetail() {}

    public static ForecastDetail fromJson(JSONObject json) {
        if (json == null) return null;
        ForecastDetail fd = new ForecastDetail();
        fd.bm = json.optString("bm", "");
        fd.en = json.optString("en", "");
        return fd;
    }

    public String getBm() { return bm; }
    public String getEn() { return en; }
}
