package com.appengers.climatechangegameapp.utils;

import com.appengers.climatechangegameapp.R;

import java.util.Locale;

public class WeatherIconHelper {

    public static int getWeatherIconRes(String conditionText) {
        if (conditionText == null || conditionText.trim().isEmpty()) {
            return R.drawable.ic_cloud;
        }

        String lower = conditionText.toLowerCase(Locale.ROOT);

        if (lower.contains("thunderstorm")) {
            return R.drawable.ic_thunderstorm;
        } else if (lower.equalsIgnoreCase("no rain")) {
            return R.drawable.ic_cloud;
        }
        else if (lower.contains("rain") || lower.equalsIgnoreCase("drizzle") || lower.contains("shower")) {
            return R.drawable.ic_rainy;
        } else if (lower.contains("fog") || lower.contains("foggy") || lower.contains("haze") || lower.contains("hazy")) {
            return R.drawable.ic_foggy;
        } else {
            return R.drawable.ic_cloud;
        }
    }
}
