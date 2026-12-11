package com.appengers.climatechangegameapp.ui.weather;

import android.content.Context;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.appengers.climatechangegameapp.data.interfaces.LocationCallback;
import com.appengers.climatechangegameapp.data.interfaces.WeatherCallback;
import com.appengers.climatechangegameapp.data.model.CoordinateModel;
import com.appengers.climatechangegameapp.data.model.WeatherOverviewModel;
import com.appengers.climatechangegameapp.data.repository.WeatherRepository;
import com.appengers.climatechangegameapp.services.location.LocationService;

/**
 * shared ViewModel holding weather and location state across all fragments
 */
public class WeatherViewModel extends ViewModel {

    private static final String UNRESOLVED_DONT_KNOW_DA_GPS_UWU = "Current Location (can't determine)";

    // states!
    private final MutableLiveData<WeatherOverviewModel> overview = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<String> displayLocation = new MutableLiveData<>("Location Access Needed");
    private String selectedState;
    private String selectedDistrict;
    private double selectedLat = 0.0;
    private double selectedLng = 0.0;
    private boolean manualLocation = false;
    private boolean isGpsLocation = true;
    private boolean hasLocationProvided = false;

    private final WeatherRepository repo = WeatherRepository.getInstance();


    public LiveData<WeatherOverviewModel> getOverview() { return overview; }
    public LiveData<Boolean> isLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<String> getDisplayLocation() { return displayLocation; }
    public boolean hasData() { return overview.getValue() != null; }

    @Nullable
    public CoordinateModel getSelectedCoordinates() {
        if (selectedLat != 0.0 || selectedLng != 0.0) {
            return new CoordinateModel(selectedLat, selectedLng);
        }
        return null;
    }

    // livedata helper

    private <T> void updateLiveData(MutableLiveData<T> liveData, T value) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            liveData.setValue(value);
        } else {
            liveData.postValue(value);
        }
    }


    /**
     * To set the selected location.
     * @param state
     * @param district
     * @param lat
     * @param lng
     * @param isFromGps
     */
    public void setSelectedLocation(@NonNull String state, @Nullable String district, double lat, double lng, boolean isFromGps) {
        boolean isUnresolvedPlaceholder = UNRESOLVED_DONT_KNOW_DA_GPS_UWU.equals(state);
        this.selectedState = (isFromGps && isUnresolvedPlaceholder) ? null : state;
        this.selectedDistrict = district;
        this.selectedLat = lat;
        this.selectedLng = lng;
        this.manualLocation = true;
        this.isGpsLocation = isFromGps;
        this.hasLocationProvided = true;

        // update the text
        if (district != null && !district.isEmpty() && this.selectedState != null) {
            updateLiveData(displayLocation, district + ", " + this.selectedState);
        } else {
            updateLiveData(displayLocation, state);
        }

        if (isFromGps) {
            loadByCoordinates(lat, lng);
        } else if (state != null && !state.isEmpty() && !isUnresolvedPlaceholder) {
            loadByLocation(state, district);
        } else {
            loadByCoordinates(lat, lng);
        }
    }
    public void setSelectedLocation(@NonNull String state,
                                    @Nullable String district,
                                    double lat, double lng) {
        setSelectedLocation(state, district, lat, lng, false);
    }


    /**
     * To fetch, the rule is simple: if user has location permission then hit the api, otherwise don't bother
     * @param context -- The context
     */
    public void loadFromGps(@NonNull Context context) {
        if (manualLocation || hasLocationProvided) return; // usr alr choose
        if (hasData()) return; // alr loaded

        LocationService locationService = new LocationService(context);
        if (locationService.hasLocationPermission()) {
            updateLiveData(loading, true);
            locationService.getUserLocation(new LocationCallback() {
                @Override
                public void onLocationRetrieved(CoordinateModel location) {
                    selectedLat = location.getLat();
                    selectedLng = location.getLng();
                    isGpsLocation = true;
                    hasLocationProvided = true;
                    loadByCoordinates(location.getLat(), location.getLng());
                }

                @Override
                public void onError(String message) {
                    updateLiveData(loading, false);
                    updateLiveData(displayLocation, "Location Access Needed");
                }
            });
        } else {
            updateLiveData(loading, false);
            updateLiveData(displayLocation, "Location Access Needed");
        }
    }

    /**
     * To force refresh, still with the same simple rule of: if user has location permission then hit the api, otherwise don't bother
     */
    public void forceRefresh() {
        forceRefresh(null);
    }

    /**
     * To force refresh, still with the same simple rule of: if user has location permission then hit the api, otherwise don't bother
     */
    public void forceRefresh(@Nullable Context context) {
        if (!hasLocationProvided && !manualLocation) {
            if (context != null) {
                loadFromGps(context);
            } else {
                updateLiveData(loading, false);
                updateLiveData(displayLocation, "Location Access Needed");
            }
            return;
        }

        if (isGpsLocation) {
            if (selectedLat == 0.0 && selectedLng == 0.0 && context != null) {
                hasLocationProvided = false;
                manualLocation = false;
                loadFromGps(context);
            } else {
                loadByCoordinates(selectedLat, selectedLng);
            }
        } else if (selectedState != null && !UNRESOLVED_DONT_KNOW_DA_GPS_UWU.equals(selectedState)
                && selectedDistrict != null && !selectedDistrict.isEmpty()) {
            loadByLocation(selectedState, selectedDistrict);
        } else if (selectedState != null && !UNRESOLVED_DONT_KNOW_DA_GPS_UWU.equals(selectedState)) {
            loadByLocation(selectedState, null);
        } else {
            loadByCoordinates(selectedLat, selectedLng);
        }
    }


    public void loadByCoordinates(double lat, double lng) {
        updateLiveData(loading, true);
        updateLiveData(error, null);
        repo.fetchOverview(lat, lng, repoCallback);
    }

    public void loadByLocation(String state, String district) {
        updateLiveData(loading, true);
        updateLiveData(error, null);
        repo.fetchOverview(state, district, repoCallback);
    }

    private final WeatherCallback repoCallback = new WeatherCallback() {
        @Override
        public void onSuccess(WeatherOverviewModel result) {
            updateLiveData(loading, false);
            updateLiveData(overview, result);
            updateLiveData(error, null);

            if (result != null && result.getLocation() != null && result.getLocation().isFound()) {
                String dist = result.getLocation().getDistrictName();
                String st = result.getLocation().getStateName();
                if (st != null && !st.isEmpty()) {
                    selectedState = st;
                    selectedDistrict = dist;
                }
                if (dist != null && !dist.isEmpty()) {
                    updateLiveData(displayLocation, dist + ", " + st);
                } else if (st != null) {
                    updateLiveData(displayLocation, st);
                }
            }
        }

        @Override
        public void onError(String message) {
            updateLiveData(loading, false);
            updateLiveData(error, message);
        }
    };

    @Override
    protected void onCleared() {
        super.onCleared();
        repo.cancelInflight();
    }
}
