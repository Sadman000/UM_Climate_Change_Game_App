package com.appengers.climatechangegameapp.data.repository;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.data.interfaces.WeatherCallback;
import com.appengers.climatechangegameapp.data.model.WeatherOverviewModel;
import com.appengers.climatechangegameapp.utils.CrashlyticsManager;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * singleton implementation of WeatherRepository to do the api calls
 */
public final class WeatherRepository {

    private static final String TAG = "WEATHER_REPOSITORY";
    private static final String OVERVIEW_URL = "https://ews-api-my.arcanius.id/api/weather/overview";
    private static volatile WeatherRepository instance;

    public static WeatherRepository getInstance() {
        if (instance == null) {
            synchronized (WeatherRepository.class) {
                if (instance == null) {
                    instance = new WeatherRepository();
                }
            }
        }
        return instance;
    }

    private final OkHttpClient client = new OkHttpClient();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private volatile Call inflightCall;
    private volatile WeatherOverviewModel cachedOverview;

    private WeatherRepository() {}

    /**
     * Fetch weather overview (air quality, weather forecast for the next 7-days, advisories, etc.)
     * @param lat
     * @param lng
     * @param callback
     */
    public void fetchOverview(double lat, double lng, @NonNull WeatherCallback callback) {
        HttpUrl url = HttpUrl.parse(OVERVIEW_URL).newBuilder()
                .addQueryParameter("lat", String.valueOf(lat))
                .addQueryParameter("lng", String.valueOf(lng))
                .build();
        execute(url, callback);
    }

    /**
     * Fetch overview by state and distinct name
     * @param state
     * @param district
     * @param callback
     */
    public void fetchOverview(@NonNull String state, @Nullable String district, @NonNull WeatherCallback callback) {
        HttpUrl.Builder builder = HttpUrl.parse(OVERVIEW_URL).newBuilder()
                .addQueryParameter("state", state);
        if (district != null && !district.isEmpty()) {
            builder.addQueryParameter("district", district);
        }
        execute(builder.build(), callback);
    }

    /**
     * last cached overview
     * @return WeatherOverviewModel
     */
    @Nullable
    public WeatherOverviewModel getCachedOverview() {
        return cachedOverview;
    }

    public void cancelInflight() {
        Call call = inflightCall;
        if (call != null) {
            call.cancel();
            inflightCall = null;
        }
    }

    private void execute(HttpUrl url, WeatherCallback callback) {
        cancelInflight();

        Request request = new Request.Builder()
                .url(url)
                .get()
                .header("User-Agent", "Mozilla/5.0")
                .build();

        Call call = client.newCall(request);
        inflightCall = call;

        call.enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call c, @NonNull IOException e) {
                if (c.isCanceled()) return;
                CrashlyticsManager.logException(TAG, "API_ERROR", e);
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }

            @Override
            public void onResponse(@NonNull Call c, @NonNull Response response) throws IOException {
                if (c.isCanceled()) return;
                try {
                    if (!response.isSuccessful() || response.body() == null) {
                        onFailure(c, new IOException("API_ERROR_HTTP_ " + response.code()));
                        return;
                    }
                    String json = response.body().string();
                    JSONObject root = new JSONObject(json);
                    if (!root.optBoolean("success", false)) {
                        onFailure(c, new IOException("API_ERROR_SUCCESS_FALSE"));
                        return;
                    }
                    WeatherOverviewModel overview = WeatherOverviewModel.fromJson(root);
                    cachedOverview = overview;
                    mainHandler.post(() -> callback.onSuccess(overview));
                } catch (Exception e) {
                    onFailure(c, new IOException("API_ERROR_DIFFERENT_SCHEMA", e));
                } finally {
                    response.close();
                }
            }
        });
    }
}
