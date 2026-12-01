package com.appengers.climatechangegameapp.data.model;

import org.json.JSONObject;

public class DailyForecast {
    private String date;
    private String dayEn;
    private String dayBm;
    private boolean isToday;
    private ForecastDetail morningForecast;
    private ForecastDetail afternoonForecast;
    private ForecastDetail nightForecast;
    private ForecastDetail summaryForecast;
    private ForecastDetail summaryWhen;
    private TemperatureRange temperature;

    public DailyForecast() {}

    public static DailyForecast fromJson(JSONObject json) {
        if (json == null) return null;
        DailyForecast df = new DailyForecast();
        df.date = json.optString("date", "");
        df.dayEn = json.optString("day_en", "");
        df.dayBm = json.optString("day_bm", "");
        df.isToday = json.optBoolean("is_today", false);
        df.morningForecast = ForecastDetail.fromJson(json.optJSONObject("morning_forecast"));
        df.afternoonForecast = ForecastDetail.fromJson(json.optJSONObject("afternoon_forecast"));
        df.nightForecast = ForecastDetail.fromJson(json.optJSONObject("night_forecast"));
        df.summaryForecast = ForecastDetail.fromJson(json.optJSONObject("summary_forecast"));
        df.summaryWhen = ForecastDetail.fromJson(json.optJSONObject("summary_when"));
        df.temperature = TemperatureRange.fromJson(json.optJSONObject("temperature"));
        return df;
    }

    public String getDate() { return date; }
    public String getDayEn() { return dayEn; }
    public String getDayBm() { return dayBm; }
    public boolean isToday() { return isToday; }
    public ForecastDetail getMorningForecast() { return morningForecast; }
    public ForecastDetail getAfternoonForecast() { return afternoonForecast; }
    public ForecastDetail getNightForecast() { return nightForecast; }
    public ForecastDetail getSummaryForecast() { return summaryForecast; }
    public ForecastDetail getSummaryWhen() { return summaryWhen; }
    public TemperatureRange getTemperature() { return temperature; }
}
