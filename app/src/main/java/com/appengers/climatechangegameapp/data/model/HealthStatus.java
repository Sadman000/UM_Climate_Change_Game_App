package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.Nullable;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class HealthStatus {
    private final String timestamp;
    private final String earthquakeLastUpdate;
    private final String airLastUpdate;
    private final String weatherAdvisoryLastUpdate;
    private final String weatherForecastLastUpdate;

    public HealthStatus(
            @Nullable String timestamp,
            @Nullable String earthquakeLastUpdate,
            @Nullable String airLastUpdate,
            @Nullable String weatherAdvisoryLastUpdate,
            @Nullable String weatherForecastLastUpdate
    ) {
        this.timestamp = timestamp;
        this.earthquakeLastUpdate = earthquakeLastUpdate;
        this.airLastUpdate = airLastUpdate;
        this.weatherAdvisoryLastUpdate = weatherAdvisoryLastUpdate;
        this.weatherForecastLastUpdate = weatherForecastLastUpdate;
    }

    public static HealthStatus fromJson(JSONObject json) {
        if (json == null) {
            return new HealthStatus(null, null, null, null, null);
        }
        JSONObject payload = json.optJSONObject("data");
        if (payload == null) {
            payload = json;
        }
        return new HealthStatus(
                optionalNullableStr(payload, "timestamp"),
                optionalNullableStr(payload, "earthquake_last_successful_update"),
                optionalNullableStr(payload, "air_last_successful_update"),
                optionalNullableStr(payload, "weather_advisory_last_successful_update"),
                optionalNullableStr(payload, "weather_forecast_last_successful_update")
        );
    }

    private static String optionalNullableStr(JSONObject json, String key) {
        if (!json.has(key) || json.isNull(key)) return null;
        String val = json.optString(key, null);
        return (val == null || val.equalsIgnoreCase("null") || val.isEmpty()) ? null : val;
    }

    public boolean isEarthquakeDegraded() { return earthquakeLastUpdate == null; }
    public boolean isAirDegraded() { return airLastUpdate == null; }
    public boolean isWeatherAdvisoryDegraded() { return weatherAdvisoryLastUpdate == null; }
    public boolean isWeatherForecastDegraded() { return weatherForecastLastUpdate == null; }

    public boolean hasAnyDegradation() {
        return isEarthquakeDegraded() || isAirDegraded() ||
                isWeatherAdvisoryDegraded() || isWeatherForecastDegraded();
    }

    public List<String> getDegradedServices() {
        List<String> list = new ArrayList<>();
        if (isEarthquakeDegraded()) list.add("Earthquake Updates");
        if (isAirDegraded()) list.add("Air Quality Data");
        if (isWeatherAdvisoryDegraded()) list.add("Weather Advisories");
        if (isWeatherForecastDegraded()) list.add("Weather Forecasts");
        return list;
    }

    public String getTimestamp() { return timestamp; }
}