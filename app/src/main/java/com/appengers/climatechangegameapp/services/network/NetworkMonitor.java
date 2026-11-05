package com.appengers.climatechangegameapp.services.network;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.appengers.climatechangegameapp.data.model.HealthStatus;

import org.json.JSONObject;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class NetworkMonitor {

    private static final String HEALTH_URL = "https://ews-api-my.arcanius.id/api/health";

    private static final AtomicBoolean hasTriggeredInitialCheck = new AtomicBoolean(false);

    public interface HealthListener {
        void onServerHealthy(HealthStatus status);
        void onServiceDegraded(HealthStatus status, List<String> degradedServices);
        void onServerUnreachable(String errorMessage);
    }

    private final ConnectivityManager connectivityManager;
    private final OkHttpClient httpClient;
    private final Handler mainHandler;
    private HealthListener listener;
    private boolean isRegistered = false;

    public NetworkMonitor(@NonNull Context context, @NonNull HealthListener listener) {
        this.connectivityManager = (ConnectivityManager) context.getApplicationContext()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        this.listener = listener;
        this.mainHandler = new Handler(Looper.getMainLooper());

        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .build();
    }

    private final ConnectivityManager.NetworkCallback networkCallback = new ConnectivityManager.NetworkCallback() {
        @Override
        public void onAvailable(@NonNull Network network) {
            // to check on available network, it will only do once!
            if (hasTriggeredInitialCheck.compareAndSet(false, true)) {
                executeHealthCheck();
            }
        }

        @Override
        public void onLost(@NonNull Network network) {
            // todo: when lost network, do something in future here
        }
    };

    public void start() {
        if (isRegistered || connectivityManager == null) return;

        NetworkRequest request = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();

        connectivityManager.registerNetworkCallback(request, networkCallback);
        isRegistered = true;
    }

    public void stop() {
        if (!isRegistered || connectivityManager == null) return;
        try {
            connectivityManager.unregisterNetworkCallback(networkCallback);
        } catch (Exception ignored) {}
        isRegistered = false;
    }

    public void executeHealthCheck() {
        Request request = new Request.Builder()
                .url(HEALTH_URL)
                .get()
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                dispatchToMain(() -> {
                    if (listener != null) {
                        listener.onServerUnreachable("Network timeout / unreachable host " + e.getMessage());
                    }
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (!response.isSuccessful() || response.body() == null) {
                    dispatchToMain(() -> {
                        if (listener != null) {
                            listener.onServerUnreachable("server err code " + response.code());
                        }
                    });
                    return;
                }

                try {
                    String rawJson = response.body().string();
                    JSONObject jsonObject = new JSONObject(rawJson);
                    HealthStatus status = HealthStatus.fromJson(jsonObject);

                    dispatchToMain(() -> {
                        if (listener == null) return;
                        if (status.hasAnyDegradation()) {
                            listener.onServiceDegraded(status, status.getDegradedServices());
                        } else {
                            listener.onServerHealthy(status);
                        }
                    });
                } catch (Exception e) {
                    dispatchToMain(() -> {
                        if (listener != null) {
                            listener.onServerUnreachable("json payload is invalid");
                        }
                    });
                }
            }
        });
    }

    public static void resetTriggerFlag() {
        hasTriggeredInitialCheck.set(false);
    }

    private void dispatchToMain(Runnable runnable) {
        mainHandler.post(runnable);
    }
}