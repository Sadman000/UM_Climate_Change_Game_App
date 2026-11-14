package com.appengers.climatechangegameapp.data.interfaces;

import com.appengers.climatechangegameapp.data.model.HealthStatus;

import java.util.List;

public interface HealthListener {
    void onServerHealthy(HealthStatus status);
    void onServiceDegraded(HealthStatus status, List<String> degradedServices);
    void onServerUnreachable(String errorMessage);
}

