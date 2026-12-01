package com.appengers.climatechangegameapp.data.model;

import org.json.JSONObject;

public class TemperatureRange {
    private int min;
    private int max;
    private String unit;

    public TemperatureRange() {}

    public static TemperatureRange fromJson(JSONObject json) {
        if (json == null) return null;
        TemperatureRange tr = new TemperatureRange();
        tr.min = json.optInt("min", 0);
        tr.max = json.optInt("max", 0);
        tr.unit = json.optString("unit", "Celsius");
        return tr;
    }

    public int getMin() { return min; }
    public int getMax() { return max; }
    public String getUnit() { return unit; }
}
