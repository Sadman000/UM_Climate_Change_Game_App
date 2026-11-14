package com.appengers.climatechangegameapp.data.repository;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.data.interfaces.CoordinatesCallback;
import com.appengers.climatechangegameapp.data.interfaces.GeoCallback;
import com.appengers.climatechangegameapp.data.interfaces.OnLocationResolvedListener;
import com.appengers.climatechangegameapp.data.model.StateModel;
import com.appengers.climatechangegameapp.utils.CrashlyticsManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * singleton for geography related api calls!!
 */
public final class GeoRepository {

    private static final String REPORTING_TAG = "GEO_REPOSITORY";
    private static final String STATES_API_URL = "https://ews-api-my.arcanius.id/api/geo/states";
    private static final String LOCATION_API_URL = "https://ews-api-my.arcanius.id/api/geo/location";
    private static final String COORDINATES_API_URL = "https://ews-api-my.arcanius.id/api/geo/states/";

    private static volatile GeoRepository instance;

    public static GeoRepository getInstance() {
        if (instance == null) {
            synchronized (GeoRepository.class) {
                if (instance == null) {
                    instance = new GeoRepository();
                }
            }
        }
        return instance;
    }

    private final OkHttpClient client = new OkHttpClient();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private volatile Call inflightCall;
    private volatile List<StateModel> cachedStates;

    private GeoRepository() {}

    /**
     * reverse geocodes device GPS coordinates into a state and district.
     */
    public void reverseGeocodeGPSLocation(double lat, double lng, @NonNull OnLocationResolvedListener callback) {
        String url = LOCATION_API_URL + "?lat=" + lat + "&lng=" + lng;
        Request request = new Request.Builder()
                .url(url)
                .get()
                .header("User-Agent", "Mozilla/5.0")
                .build();

        cancelInflight();
        Call call = client.newCall(request);
        inflightCall = call;

        call.enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call c, @NonNull IOException e) {
                if (c.isCanceled()) return;
                CrashlyticsManager.logException(REPORTING_TAG, "reversegeocode failed", e);
                mainHandler.post(() -> callback.onLocationResolved("Current Location (can't determine)", null, lat, lng, false));
            }

            @Override
            public void onResponse(@NonNull Call c, @NonNull Response response) throws IOException {
                if (c.isCanceled()) return;
                try (response) {
                    if (!response.isSuccessful() || response.body() == null) {
                        onFailure(c, new IOException("API_ERROR" + response.code()));
                        return;
                    }
                    String jsonStr = response.body().string();
                    JSONObject root = new JSONObject(jsonStr);
                    if (root.optBoolean("success", false)) {
                        JSONObject data = root.getJSONObject("data");
                        boolean found = data.optBoolean("found", false);
                        String stateName = data.optString("state_name", "Current Location");
                        String districtName = data.isNull("district_name")
                                ? null : data.optString("district_name", null);

                        mainHandler.post(() -> callback.onLocationResolved(
                                found ? stateName : "Current Location",
                                districtName, lat, lng, true));
                    } else {
                        onFailure(c, new IOException("Success false"));
                    }
                } catch (Exception e) {
                    onFailure(c, new IOException("Parse error", e));
                }
            }
        });
    }

    /**
     * fetches the list of states and their districts.
     * cache result in memory also, to save the trip
     */
    public void fetchStates(@NonNull GeoCallback callback) {
        if (cachedStates != null && !cachedStates.isEmpty()) {
            mainHandler.post(() -> callback.onSuccess(new ArrayList<>(cachedStates)));
            return;
        }

        Request request = new Request.Builder()
                .url(STATES_API_URL)
                .get()
                .header("User-Agent", "Mozilla/5.0")
                .header("Accept", "application/json")
                .build();

        cancelInflight();
        Call call = client.newCall(request);
        inflightCall = call;

        call.enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call c, @NonNull IOException e) {
                if (c.isCanceled()) return;
                CrashlyticsManager.logException(REPORTING_TAG, "API_ERROR_FETCH_STATE_FAILED", e);
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }

            @Override
            public void onResponse(@NonNull Call c, @NonNull Response response) throws IOException {
                if (c.isCanceled()) return;
                try (response) {
                    if (!response.isSuccessful() || response.body() == null) {
                        onFailure(c, new IOException("API_ERROR_" + response.code()));
                        return;
                    }
                    String jsonStr = response.body().string();
                    JSONObject root = new JSONObject(jsonStr);

                    if (root.optBoolean("success", false)) {
                        JSONArray dataArray = root.getJSONArray("data");
                        List<StateModel> states = new ArrayList<>();

                        for (int i = 0; i < dataArray.length(); i++) {
                            JSONObject obj = dataArray.getJSONObject(i);
                            StateModel model = StateModel.fromJson(obj);
                            if (model != null) {
                                states.add(model);
                            }
                        }
                        cachedStates = states;
                        mainHandler.post(() -> callback.onSuccess(states));
                    } else {
                        onFailure(c, new IOException("API_ERROR_SUCCESS_FALSE"));
                    }
                } catch (Exception e) {
                    onFailure(c, new IOException("API_RETURNING_DIFFERENT_API_SCHEMA", e));
                }
            }
        });
    }

    /**
     * resolves the latitude and longitude coordinates for a state and optional district.
     */
    public void fetchCoordinates(@NonNull String stateCode,
                                 @Nullable String districtName,
                                 @NonNull CoordinatesCallback callback) {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(COORDINATES_API_URL + stateCode + "/coordinates")
                .newBuilder();
        if (districtName != null && !districtName.isEmpty()) {
            urlBuilder.addQueryParameter("district", districtName);
        }

        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .get()
                .header("User-Agent", "Mozilla/5.0")
                .build();

        cancelInflight();
        Call call = client.newCall(request);
        inflightCall = call;

        call.enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call c, @NonNull IOException e) {
                if (c.isCanceled()) return;
                CrashlyticsManager.logException(REPORTING_TAG, "API_GEO_ERROR_COORDINATES", e);
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }

            @Override
            public void onResponse(@NonNull Call c, @NonNull Response response) throws IOException {
                if (c.isCanceled()) return;
                try (response) {
                    if (!response.isSuccessful() || response.body() == null) {
                        onFailure(c, new IOException("API_COORDINATE_ERROR_" + response.code()));
                        return;
                    }

                    String jsonStr = response.body().string();
                    JSONObject root = new JSONObject(jsonStr);

                    if (root.optBoolean("success", false)) {
                        String resolvedState = root.optString("state", null);
                        String resolvedDistrict = root.isNull("district")
                                ? null : root.optString("district", null);

                        JSONObject coords = root.getJSONObject("coordinates");
                        double lat = coords.getDouble("lat");
                        double lng = coords.getDouble("lng");

                        mainHandler.post(() -> callback.onSuccess(resolvedState, resolvedDistrict, lat, lng));
                    } else {
                        onFailure(c, new IOException("API_COORDINATE_SUCCESS_FALSE"));
                    }
                } catch (Exception e) {
                    onFailure(c, new IOException("API_COORDINATE_RETURNING_DIFFERENT_API_SCHEMA", e));
                }
            }
        });
    }


    public void cancelInflight() {
        Call call = inflightCall;
        if (call != null) {
            call.cancel();
            inflightCall = null;
        }
    }
}
