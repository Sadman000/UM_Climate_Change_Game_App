package com.appengers.climatechangegameapp.data.model;

import org.json.JSONObject;

public class WeatherOverviewModel {
    private LocationData location;
    private AirQualityData airQuality;
    private ForecastData forecast;
    private AdvisoriesData advisories;

    public WeatherOverviewModel() {}

    public static WeatherOverviewModel fromJson(JSONObject json) {
        if (json == null) return null;
        JSONObject dataObj = json.optJSONObject("data");
        if (dataObj == null) dataObj = json;

        WeatherOverviewModel model = new WeatherOverviewModel();
        model.location = LocationData.fromJson(dataObj.optJSONObject("location"));
        model.airQuality = AirQualityData.fromJson(dataObj.optJSONObject("air_quality"));
        model.forecast = ForecastData.fromJson(dataObj.optJSONObject("forecast"));
        model.advisories = AdvisoriesData.fromJson(dataObj.optJSONObject("advisories"));
        return model;
    }

    public LocationData getLocation() { return location; }
    public AirQualityData getAirQuality() { return airQuality; }
    public ForecastData getForecast() { return forecast; }
    public AdvisoriesData getAdvisories() { return advisories; }
}
