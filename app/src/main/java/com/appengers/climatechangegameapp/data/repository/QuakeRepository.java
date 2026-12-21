package com.appengers.climatechangegameapp.data.repository;

import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.data.interfaces.QuakeCallback;
import com.appengers.climatechangegameapp.data.interfaces.QuakeDetailCallback;
import com.appengers.climatechangegameapp.data.model.CoordinateModel;
import com.appengers.climatechangegameapp.data.model.QuakeEventModel;
import com.appengers.climatechangegameapp.data.model.QuakeFeedModel;
import com.appengers.climatechangegameapp.utils.CrashlyticsManager;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class QuakeRepository {

    public static final String SCOPE_ALL = "all";
    public static final String SCOPE_REGIONAL = "regional";

    private static final String LOGGING_TAG_THIS_TIME_IM_USING_KAWAII_VARIABLE_NAMES = "QUAKE_REPOSITORY";
    private static final String QUAKE_BASE_URL = "https://ews-api-my.arcanius.id/api/earthquake";
    private static volatile QuakeRepository instance;

    @Nullable
    public static String buildMapImageUrl(@Nullable String quakeId) {
        if (TextUtils.isEmpty(quakeId)) return null;
        HttpUrl baseUrl = HttpUrl.parse(QUAKE_BASE_URL);
        if (baseUrl == null) return null;
        return baseUrl.newBuilder()
                .addPathSegment(quakeId)
                .addPathSegment("map.png")
                .build()
                .toString();
    }

    public static QuakeRepository getInstance() {
        if (instance == null) {
            synchronized (QuakeRepository.class) {
                if (instance == null) {
                    instance = new QuakeRepository();
                }
            }
        }
        return instance;
    }

    private final OkHttpClient client = new OkHttpClient();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private volatile Call inflightListCall;
    private volatile Call inflightDetailCall;

    private QuakeRepository() {}

    public void fetchQuakes(@Nullable CoordinateModel location, @NonNull QuakeCallback callback) {
        fetchQuakes(null, null, location, callback);
    }

    public void fetchQuakes(@Nullable String scope,
                            @Nullable CoordinateModel location,
                            @NonNull QuakeCallback callback) {
        fetchQuakes(scope, null, location, callback);
    }

    /**
     * scope available: regional, all
     * scope, minMagnitude, location r all optional
     */
    public void fetchQuakes(@Nullable String scope,
                            @Nullable Double minMagnitude,
                            @Nullable CoordinateModel location,
                            @NonNull QuakeCallback callback) {
        HttpUrl baseUrl = HttpUrl.parse(QUAKE_BASE_URL);
        if (baseUrl == null) {
            mainHandler.post(() -> callback.onError("Invalid earthquake API URL"));
            return;
        }

        HttpUrl.Builder urlBuilder = baseUrl.newBuilder();
        if (!TextUtils.isEmpty(scope)) {
            urlBuilder.addQueryParameter("scope", scope.trim());
        }
        if (minMagnitude != null) {
            urlBuilder.addQueryParameter("min_magnitude", String.valueOf(minMagnitude));
        }
        if (location != null) {
            urlBuilder.addQueryParameter("latitude", String.valueOf(location.getLat()));
            urlBuilder.addQueryParameter("longitude", String.valueOf(location.getLng()));
        }

        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .get()
                .header("User-Agent", "Mozilla/5.0")
                .header("Accept", "application/json")
                .build();

        cancelListInflight();
        inflightListCall = enqueueJsonRequest(request, "API_ERROR_FETCH_QUAKES_FAILED", root -> {
            QuakeFeedModel feed = QuakeFeedModel.fromJson(root);
            if (feed == null) {
                mainHandler.post(() -> callback.onError("API_PARSING_ERROR_EMPTY_FEED"));
                return;
            }
            mainHandler.post(() -> callback.onSuccess(feed));
        }, callback::onError);
    }

    public void fetchQuakeDetail(@NonNull String quakeId, @NonNull QuakeDetailCallback callback) {
        fetchQuakeDetail(quakeId, null, callback);
    }

    // pass da CoordinateModel if u want it to be relative to ur loc
    public void fetchQuakeDetail(@NonNull String quakeId,
                                 @Nullable CoordinateModel location,
                                 @NonNull QuakeDetailCallback callback) {
        if (TextUtils.isEmpty(quakeId)) {
            mainHandler.post(() -> callback.onError("Invalid earthquake ID"));
            return;
        }

        HttpUrl baseUrl = HttpUrl.parse(QUAKE_BASE_URL);
        if (baseUrl == null) {
            mainHandler.post(() -> callback.onError("Invalid earthquake API URL"));
            return;
        }

        HttpUrl.Builder urlBuilder = baseUrl.newBuilder().addPathSegment(quakeId);
        if (location != null) {
            urlBuilder.addQueryParameter("latitude", String.valueOf(location.getLat()));
            urlBuilder.addQueryParameter("longitude", String.valueOf(location.getLng()));
        }

        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .get()
                .header("User-Agent", "Mozilla/5.0")
                .header("Accept", "application/json")
                .build();

        cancelDetailInflight();
        inflightDetailCall = enqueueJsonRequest(request, "API_ERROR_FETCH_QUAKE_DETAIL_FAILED", root -> {
            JSONObject dataObj = root.optJSONObject("data");
            QuakeEventModel detail = QuakeEventModel.fromJson(dataObj);
            if (detail == null) {
                mainHandler.post(() -> callback.onError("API_PARSING_ERROR_MISSING_DATA"));
                return;
            }
            mainHandler.post(() -> callback.onSuccess(detail));
        }, callback::onError);
    }

    private interface JsonSuccessConsumer {
        void onJson(@NonNull JSONObject root);
    }

    private interface ErrorConsumer {
        void onError(@NonNull String message);
    }

    private Call enqueueJsonRequest(@NonNull Request request,
                                    @NonNull String crashlyticsTag,
                                    @NonNull JsonSuccessConsumer onSuccess,
                                    @NonNull ErrorConsumer onError) {
        Call call = client.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call c, @NonNull IOException e) {
                if (c.isCanceled()) return;
                CrashlyticsManager.logException(LOGGING_TAG_THIS_TIME_IM_USING_KAWAII_VARIABLE_NAMES, crashlyticsTag, e);
                String message = e.getMessage() != null ? e.getMessage() : "Unknown (possibly) network error";
                mainHandler.post(() -> onError.onError(message));
            }

            @Override
            public void onResponse(@NonNull Call c, @NonNull Response response) throws IOException {
                if (c.isCanceled()) return;
                try (response) {
                    String rawBody = response.body() != null ? response.body().string() : "";
                    if (!response.isSuccessful()) {
                        String apiError = extractApiErrorMessage(rawBody, "API_ERROR_HTTP_" + response.code());
                        onFailure(c, new IOException(apiError));
                        return;
                    }

                    JSONObject root = new JSONObject(rawBody);
                    if (!root.optBoolean("success", false)) {
                        String apiError = extractApiErrorMessage(rawBody, "API_ERROR_SUCCESS_FALSE");
                        onFailure(c, new IOException(apiError));
                        return;
                    }

                    onSuccess.onJson(root);
                } catch (Exception e) {
                    onFailure(c, new IOException("API_PARSING_ERROR", e));
                }
            }
        });
        return call;
    }

    public void cancelListInflight() {
        Call call = inflightListCall;
        if (call != null) {
            call.cancel();
            inflightListCall = null;
        }
    }

    public void cancelDetailInflight() {
        Call call = inflightDetailCall;
        if (call != null) {
            call.cancel();
            inflightDetailCall = null;
        }
    }

    public void cancelInflight() {
        cancelListInflight();
        cancelDetailInflight();
    }

    @NonNull
    private static String extractApiErrorMessage(@Nullable String rawBody, @NonNull String fallback) {
        if (TextUtils.isEmpty(rawBody)) return fallback;
        try {
            JSONObject obj = new JSONObject(rawBody);
            String msg = obj.optString("message", null);
            if (!TextUtils.isEmpty(msg)) return msg;
            String err = obj.optString("error", null);
            if (!TextUtils.isEmpty(err)) return err;
        } catch (Exception ignored) {
        }
        return fallback;
    }
}
