package com.appengers.climatechangegameapp.services.location;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.appengers.climatechangegameapp.data.interfaces.LocationCallback;

import com.appengers.climatechangegameapp.data.model.CoordinateModel;

public class LocationService {

    private final Context context;
    private CoordinateModel coordinateModel = null;

    public LocationService(Context context) {
        this.context = context;
    }

    public boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    public void getUserLocation(LocationCallback callback) {
        LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);

        if (locationManager == null) {
            if (callback != null) callback.onError("Location service unavailable");
            return;
        }

        boolean isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        boolean isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

        if (!isGpsEnabled && !isNetworkEnabled) {
            Toast.makeText(context, "Please turn on device Location/GPS", Toast.LENGTH_SHORT).show();
            if (callback != null) callback.onError("Location/GPS is disabled on device");
            return;
        }

        String provider = isGpsEnabled ? LocationManager.GPS_PROVIDER : LocationManager.NETWORK_PROVIDER;
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            if (callback != null) callback.onError("Location permission missing");
            return;
        }

        Location lastKnownLocation = locationManager.getLastKnownLocation(provider);
        if (lastKnownLocation != null) {
            double latitude = lastKnownLocation.getLatitude();
            double longitude = lastKnownLocation.getLongitude();
            coordinateModel = new CoordinateModel(latitude, longitude);
            if (callback != null) callback.onLocationRetrieved(coordinateModel);
            return;
        }

        locationManager.requestLocationUpdates(provider, 0, 0, new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                coordinateModel = new CoordinateModel(location.getLatitude(), location.getLongitude());
                if (callback != null) callback.onLocationRetrieved(coordinateModel);
                locationManager.removeUpdates(this);
            }
        });
    }

    public CoordinateModel getUserLocation() {
        getUserLocation(null);
        return coordinateModel;
    }
}
