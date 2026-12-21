package com.appengers.climatechangegameapp.ui.home;

import android.Manifest;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.model.DailyForecast;
import com.appengers.climatechangegameapp.data.model.NearestStation;
import com.appengers.climatechangegameapp.data.model.WeatherOverviewModel;
import com.appengers.climatechangegameapp.ui.others.LocationBottomFragment;
import com.appengers.climatechangegameapp.ui.others.TopBarHelper;
import com.appengers.climatechangegameapp.ui.weather.WeatherViewModel;
import com.appengers.climatechangegameapp.utils.WeatherIconHelper;

import java.util.Calendar;

public class HomeFragment extends Fragment {

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    private WeatherViewModel weatherVm;

    private TextView tvWeatherTemp;
    private TextView tvWeatherDesc;
    private TextView tvWeatherRange;
    private ImageView ivWeatherIcon;
    private View viewAdvisoryDot;
    private TextView tvAdvisoryText;
    private ImageView ivAdvisoryChevron;
    private ImageView ivAirIcon;
    private TextView tvAirValue;
    private TextView tvAirStation;
    private LinearLayout btn_call_security;
    private LinearLayout btn_call_999;

    private TextView tvSelectedLocation;

    private final ActivityResultLauncher<String[]> locationPermissionRequest =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarse = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);

                if ((fine != null && fine) || (coarse != null && coarse)) {
                    weatherVm.loadFromGps(requireContext());
                } else {
                    Toast.makeText(requireContext(), "Location is needed to show nearby weather!!", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        weatherVm = new ViewModelProvider(requireActivity()).get(WeatherViewModel.class);

        locationPermissionRequest.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });



        // greetings!
        TextView greetings = view.findViewById(R.id.greetings);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 18) {
            greetings.setText("Good Evening");
        } else if (hour >= 12) {
            greetings.setText("Good Afternoon");
        } else {
            greetings.setText("Good Morning");
        }

        btn_call_999 = view.findViewById(R.id.btn_call_999);
        btn_call_999.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:999"));
            startActivity(intent);
        });
        btn_call_security = view.findViewById(R.id.btn_call_security);
        btn_call_security.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:0379677070"));
            startActivity(intent);
        });
        tvWeatherTemp = view.findViewById(R.id.tv_weather_temp);
        tvWeatherDesc = view.findViewById(R.id.tv_weather_desc);
        tvWeatherRange = view.findViewById(R.id.tv_weather_range);
        ivWeatherIcon = view.findViewById(R.id.iv_weather_icon);
        viewAdvisoryDot = view.findViewById(R.id.view_advisory_dot);
        tvAdvisoryText = view.findViewById(R.id.tv_advisory_text);
        ivAdvisoryChevron = view.findViewById(R.id.iv_advisory_chevron);
        ivAirIcon = view.findViewById(R.id.iv_air_icon);
        tvAirValue = view.findViewById(R.id.tv_air_value);
        tvAirStation = view.findViewById(R.id.tv_air_station);

        tvSelectedLocation = view.findViewById(R.id.tv_selected_location);
        TopBarHelper.setup(view, this, "Home", true);

        View btnLocationSelector = view.findViewById(R.id.whereabouts);
        btnLocationSelector.setOnClickListener(v -> {
            LocationBottomFragment bottomSheet = new LocationBottomFragment();
            bottomSheet.show(getChildFragmentManager(), "LocationBottomSheet");
        });

        Button floodMapBtn = view.findViewById(R.id.floodMapBtn);
        floodMapBtn.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_home_to_floodMap));

        View rowWeatherForecast = view.findViewById(R.id.row_weather_forecast);
        if (rowWeatherForecast != null) {
            rowWeatherForecast.setOnClickListener(v ->
                    Navigation.findNavController(v).navigate(R.id.action_home_to_weatherDetail));
        }

        View rowAdvisoryStatus = view.findViewById(R.id.row_advisory_status);
        if (rowAdvisoryStatus != null) {
            rowAdvisoryStatus.setOnClickListener(v ->
                    Navigation.findNavController(v).navigate(R.id.action_home_to_advisories));
        }

        weatherVm.getOverview().observe(getViewLifecycleOwner(), this::updateWeatherUi);
        weatherVm.getDisplayLocation().observe(getViewLifecycleOwner(), location -> {
            if (location != null) tvSelectedLocation.setText(location);
        });

        // refresh da page
        SwipeRefreshLayout swipeRefresh = view.findViewById(R.id.swipe_refresh);
        if (swipeRefresh != null) {
            swipeRefresh.setColorSchemeColors(Color.parseColor("#0284C7"));
            swipeRefresh.setOnRefreshListener(() -> weatherVm.forceRefresh(requireContext()));

            weatherVm.isLoading().observe(getViewLifecycleOwner(), loading -> {
                swipeRefresh.setRefreshing(loading != null && loading);
            });
        }

        weatherVm.loadFromGps(requireContext());
    }

    private void updateWeatherUi(WeatherOverviewModel overview) {
        if (overview == null) return;

        int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);

        // weather forc
        if (overview.getForecast() != null && overview.getForecast().getTodayForecast() != null) {
            DailyForecast today = overview.getForecast().getTodayForecast();

            if (today.getTemperature() != null && tvWeatherTemp != null && tvWeatherRange != null) {
                int max = today.getTemperature().getMax();
                int min = today.getTemperature().getMin();
                int currentTemp = estimateCurrentTemp(min, max, currentHour);
                tvWeatherTemp.setText(currentTemp + "°");
                tvWeatherRange.setText("Min " + min + "°  Max " + max + "°");
            }

            String forecastDesc = getTimeAppropriateDesc(today, currentHour);
            if (forecastDesc != null && !forecastDesc.isEmpty()) {
                if (tvWeatherDesc != null) tvWeatherDesc.setText(forecastDesc);
                if (ivWeatherIcon != null) ivWeatherIcon.setImageResource(
                        WeatherIconHelper.getWeatherIconRes(forecastDesc));
            }
        }

        bindAdvisoryCard(overview);
        bindAirQualityCard(overview);
    }

    private void bindAdvisoryCard(WeatherOverviewModel overview) {
        if (overview.getAdvisories() != null && overview.getAdvisories().getTotal() > 0) {
            int total = overview.getAdvisories().getTotal();
            if (tvAdvisoryText != null) {
                tvAdvisoryText.setText(total + (total > 1 ? " Advisories Issued" : " Advisory Issued"));
                int warningColor = Color.parseColor("#D97706");
                tvAdvisoryText.setTextColor(warningColor);
                if (viewAdvisoryDot != null) viewAdvisoryDot.setBackgroundTintList(
                        ColorStateList.valueOf(warningColor));
                if (ivAdvisoryChevron != null) ivAdvisoryChevron.setImageTintList(
                        ColorStateList.valueOf(warningColor));
            }
        } else {
            if (tvAdvisoryText != null) {
                tvAdvisoryText.setText("No Advisory");
                int greenColor = Color.parseColor("#10B981");
                tvAdvisoryText.setTextColor(greenColor);
                if (viewAdvisoryDot != null) viewAdvisoryDot.setBackgroundTintList(
                        ColorStateList.valueOf(greenColor));
                if (ivAdvisoryChevron != null) ivAdvisoryChevron.setImageTintList(
                        ColorStateList.valueOf(greenColor));
            }
        }
    }

    private void bindAirQualityCard(WeatherOverviewModel overview) {
        if (overview.getAirQuality() != null && overview.getAirQuality().getNearestStation() != null) {
            NearestStation station = overview.getAirQuality().getNearestStation();
            int api = station.getApi();
            String className = station.getClassName() != null ? station.getClassName() : "";
            if (tvAirValue != null) tvAirValue.setText(api + " - " + className);

            String rawName = station.getLocationName() != null
                    ? station.getLocationName() : station.getFullLocation();
            if (tvAirStation != null) tvAirStation.setText(formatStationName(rawName));

            if (ivAirIcon != null) {
                ivAirIcon.setImageTintList(ColorStateList.valueOf(getAirQualityColor(api)));
            }
        } else {
            if (tvAirValue != null) tvAirValue.setText("-");
            if (tvAirStation != null) tvAirStation.setText("-");
        }
    }

    /**
     * Estimate the temperature based on the time of day
     * @param min
     * @param max
     * @param hour
     * @return integer - the estimated temp for the hour
     */
    public static int estimateCurrentTemp(int min, int max, int hour) {
        if (hour >= 12 && hour <= 16) return max;
        if (hour >= 0 && hour <= 7) return min;
        if (hour > 16) {
            return min + (int) Math.round((max - min) * ((24.0 - hour) / 8.0));
        }
        return min + (int) Math.round((max - min) * ((hour - 7.0) / 5.0));
    }

    /**
     * To pick the best forecast based on the time
     * @param today
     * @param hour
     * @return
     */
    @Nullable
    static String getTimeAppropriateDesc(DailyForecast today, int hour) {
        String desc = null;
        if (hour < 12 && today.getMorningForecast() != null) {
            desc = today.getMorningForecast().getEn();
        } else if (hour >= 12 && hour < 18 && today.getAfternoonForecast() != null) {
            desc = today.getAfternoonForecast().getEn();
        } else if (hour >= 18 && today.getNightForecast() != null) {
            desc = today.getNightForecast().getEn();
        }
        if (desc != null && !desc.isEmpty()) return desc;
        return today.getSummaryForecast() != null ? today.getSummaryForecast().getEn() : null;
    }

    private static String formatStationName(String rawName) {
        if (rawName == null || rawName.trim().isEmpty()) return "-";
        String cleaned = rawName.replaceAll("\\d+", "").trim();
        cleaned = cleaned.replaceAll("^[-_\\s]+|[-_\\s]+$", "");
        return cleaned.isEmpty() ? "-" : cleaned;
    }

    private static int getAirQualityColor(int api) {
        if (api <= 50) return Color.parseColor("#10B981");
        if (api <= 100) return Color.parseColor("#047857");
        if (api <= 200) return Color.parseColor("#D97706");
        if (api <= 300) return Color.parseColor("#EA580C");
        return Color.parseColor("#DC2626");
    }
}
