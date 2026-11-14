package com.appengers.climatechangegameapp.ui.others;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.GeoCallback;
import com.appengers.climatechangegameapp.data.interfaces.LocationCallback;
import com.appengers.climatechangegameapp.data.model.CoordinateModel;
import com.appengers.climatechangegameapp.data.model.StateModel;
import com.appengers.climatechangegameapp.data.repository.GeoRepository;
import com.appengers.climatechangegameapp.services.location.LocationService;
import com.appengers.climatechangegameapp.ui.weather.WeatherViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class LocationBottomFragment extends BottomSheetDialogFragment {

    private WeatherViewModel weatherVm;
    private final GeoRepository geoRepository = GeoRepository.getInstance();
    private LinearLayout layoutOptions;
    private LinearLayout layoutPermissionRequired;
    private LinearLayout layoutForm;
    private ProgressBar progressStates;
    private MaterialCardView cardUseGps;
    private MaterialCardView cardSelectLocation;
    private TextView tvPermissionTitle;
    private TextView tvPermissionDesc;
    private MaterialButton btnPermissionAction;
    private MaterialButton btnPermissionManual;
    private MaterialButton btnBackToOptions;
    private AutoCompleteTextView dropdownState;
    private TextInputLayout tilDistrict;
    private AutoCompleteTextView dropdownDistrict;
    private MaterialButton btnApply;

    private final List<StateModel> stateList = new ArrayList<>();

    private LocationService locationService;
    private StateModel selectedState = null;
    private String selectedDistrict = null;

    private final ActivityResultLauncher<Intent> appSettingsLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (locationService != null && locationService.hasLocationPermission()) {
                    fetchGpsLocation();
                } else {
                    showPermissionState(true);
                    Toast.makeText(getContext(),
                            "Location permission is still disabled in Settings", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String[]> locationPermissionRequest =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarse = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);

                if ((fine != null && fine) || (coarse != null && coarse)) {
                    fetchGpsLocation();
                } else {
                    boolean canAskAgain = ActivityCompat.shouldShowRequestPermissionRationale(
                            requireActivity(), Manifest.permission.ACCESS_FINE_LOCATION);
                    showPermissionState(!canAskAgain);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_location_bottom, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        weatherVm = new ViewModelProvider(requireActivity()).get(WeatherViewModel.class);
        locationService = new LocationService(requireContext());

        // layouts
        layoutOptions            = view.findViewById(R.id.layout_options);
        layoutPermissionRequired = view.findViewById(R.id.layout_permission_required);
        layoutForm               = view.findViewById(R.id.layout_form);
        progressStates           = view.findViewById(R.id.progress_states);

        // options >.<
        cardUseGps        = view.findViewById(R.id.card_use_gps);
        cardSelectLocation = view.findViewById(R.id.card_select_location);

        // perms
        tvPermissionTitle   = view.findViewById(R.id.tv_permission_title);
        tvPermissionDesc    = view.findViewById(R.id.tv_permission_desc);
        btnPermissionAction = view.findViewById(R.id.btn_permission_action);
        btnPermissionManual = view.findViewById(R.id.btn_permission_manual);

        // forms
        btnBackToOptions = view.findViewById(R.id.btn_back_to_options);
        dropdownState    = view.findViewById(R.id.dropdown_state);
        tilDistrict      = view.findViewById(R.id.til_district);
        dropdownDistrict = view.findViewById(R.id.dropdown_district);
        btnApply         = view.findViewById(R.id.btn_apply_location);

        setupOptionListeners();
        setupDropdownListeners();
        showOptionsState();
    }

    private void onLocationResolved(@NonNull String state, @Nullable String district, double lat, double lng, boolean isFromGps) {
        weatherVm.setSelectedLocation(state, district, lat, lng, isFromGps);
        dismiss();
    }

    private void showOptionsState() {
        layoutOptions.setVisibility(View.VISIBLE);
        layoutPermissionRequired.setVisibility(View.GONE);
        layoutForm.setVisibility(View.GONE);
        progressStates.setVisibility(View.GONE);
    }

    private void showPermissionState(boolean isPermanentlyDenied) {
        layoutOptions.setVisibility(View.GONE);
        layoutPermissionRequired.setVisibility(View.VISIBLE);
        layoutForm.setVisibility(View.GONE);
        progressStates.setVisibility(View.GONE);

        if (isPermanentlyDenied) {
            tvPermissionTitle.setText("Permission Permanently Denied");
            tvPermissionDesc.setText("Location access was permanently denied. " +
                    "Please open App Settings under Permissions > Location to enable access.");
            btnPermissionAction.setText("Open Settings");
            btnPermissionAction.setOnClickListener(v -> openAppSettings());
        } else {
            tvPermissionTitle.setText("Location Permission Required");
            tvPermissionDesc.setText("Location access is required to automatically " +
                    "detect your current location via GPS.");
            btnPermissionAction.setText("Give Permission");
            btnPermissionAction.setOnClickListener(v -> requestLocationPermission());
        }

        btnPermissionManual.setOnClickListener(v -> showFormState());
    }

    private void showFormState() {
        layoutOptions.setVisibility(View.GONE);
        layoutPermissionRequired.setVisibility(View.GONE);

        if (stateList.isEmpty()) {
            layoutForm.setVisibility(View.GONE);
            progressStates.setVisibility(View.VISIBLE);
            fetchStatesFromApi();
        } else {
            progressStates.setVisibility(View.GONE);
            layoutForm.setVisibility(View.VISIBLE);
        }
    }

    private void setupOptionListeners() {
        cardUseGps.setOnClickListener(v -> {
            if (locationService.hasLocationPermission()) {
                fetchGpsLocation();
            } else {
                requestLocationPermission();
            }
        });

        cardSelectLocation.setOnClickListener(v -> showFormState());

        if (btnBackToOptions != null) {
            btnBackToOptions.setOnClickListener(v -> showOptionsState());
        }
    }

    private void requestLocationPermission() {
        locationPermissionRequest.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", requireContext().getPackageName(), null);
        intent.setData(uri);
        appSettingsLauncher.launch(intent);
    }

    private void fetchGpsLocation() {
        locationService.getUserLocation(new LocationCallback() {
            @Override
            public void onLocationRetrieved(CoordinateModel location) {
                geoRepository.reverseGeocodeGPSLocation(
                        location.getLat(),
                        location.getLng(),
                        (state, district, lat, lng, isGPS) -> {
                            if (!isAdded()) return;
                            onLocationResolved(state, district, lat, lng, isGPS);
                        }
                );
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupDropdownListeners() {
        dropdownState.setOnItemClickListener((parent, view, position, id) -> {
            selectedState = stateList.get(position);
            selectedDistrict = null;
            dropdownDistrict.setText("", false);
            btnApply.setEnabled(true);

            if (selectedState.districts != null && !selectedState.districts.isEmpty()) {
                tilDistrict.setEnabled(true);
                List<String> districtOptions = new ArrayList<>();
                districtOptions.add("All / State Default");
                districtOptions.addAll(selectedState.districts);

                ArrayAdapter<String> districtAdapter = new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_dropdown_item_1line,
                        districtOptions
                );
                dropdownDistrict.setAdapter(districtAdapter);
            } else {
                tilDistrict.setEnabled(false);
            }
        });

        dropdownDistrict.setOnItemClickListener((parent, view, position, id) -> {
            selectedDistrict = (position == 0) ? null : (String) parent.getItemAtPosition(position);
        });

        btnApply.setOnClickListener(v -> {
            if (selectedState != null) {
                if (!isAdded()) return;
                onLocationResolved(selectedState.name, selectedDistrict, 0.0, 0.0, false);
            }
        });
    }

    private void fetchStatesFromApi() {
        geoRepository.fetchStates(new GeoCallback() {
            @Override
            public void onSuccess(List<StateModel> states) {
                if (!isAdded()) return;
                stateList.clear();
                stateList.addAll(states);
                progressStates.setVisibility(View.GONE);
                layoutForm.setVisibility(View.VISIBLE);

                ArrayAdapter<StateModel> stateAdapter = new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_dropdown_item_1line,
                        stateList
                );
                dropdownState.setAdapter(stateAdapter);
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                progressStates.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Failed to load states", Toast.LENGTH_SHORT).show();
                showOptionsState();
            }
        });
    }
}
