package com.appengers.climatechangegameapp.ui.weather;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.model.DailyForecast;
import com.appengers.climatechangegameapp.data.model.WeatherOverviewModel;
import com.appengers.climatechangegameapp.utils.WeatherIconHelper;
import com.google.android.material.button.MaterialButton;

import java.util.Calendar;

public class WeatherDetailFragment extends Fragment {

    public WeatherDetailFragment() {
        super(R.layout.fragment_weather_detail);
    }

    private WeatherViewModel weatherVm;

    private TextView tvDetailLocation;
    private TextView tvDetailTemp;
    private TextView tvDetailSummary;
    private TextView tvDetailTempRange;
    private ImageView ivDetailIcon;
    private TextView tvMorningDesc;
    private TextView tvAfternoonDesc;
    private TextView tvNightDesc;
    private ProgressBar progressWeatherDetail;
    private RecyclerView rvSevenDays;
    private DailyForecastAdapter adapter;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        weatherVm = new ViewModelProvider(requireActivity()).get(WeatherViewModel.class);

        MaterialButton btnBack = view.findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        }

        tvDetailLocation  = view.findViewById(R.id.tv_detail_location);
        tvDetailTemp      = view.findViewById(R.id.tv_detail_temp);
        tvDetailSummary   = view.findViewById(R.id.tv_detail_summary);
        tvDetailTempRange = view.findViewById(R.id.tv_detail_temp_range);
        ivDetailIcon      = view.findViewById(R.id.iv_detail_icon);
        tvMorningDesc     = view.findViewById(R.id.tv_morning_desc);
        tvAfternoonDesc   = view.findViewById(R.id.tv_afternoon_desc);
        tvNightDesc       = view.findViewById(R.id.tv_night_desc);
        progressWeatherDetail = view.findViewById(R.id.progress_weather_detail);

        rvSevenDays = view.findViewById(R.id.rv_seven_days);
        adapter = new DailyForecastAdapter();
        rvSevenDays.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvSevenDays.setAdapter(adapter);

        weatherVm.isLoading().observe(getViewLifecycleOwner(), loading -> {
            if (progressWeatherDetail != null) {
                progressWeatherDetail.setVisibility(loading ? View.VISIBLE : View.GONE);
            }
        });

        weatherVm.getOverview().observe(getViewLifecycleOwner(), this::bindData);

        weatherVm.getDisplayLocation().observe(getViewLifecycleOwner(), location -> {
            if (location != null && tvDetailLocation != null) {
                tvDetailLocation.setText(location);
            }
        });
    }

    private void bindData(WeatherOverviewModel overview) {
        if (overview == null || overview.getForecast() == null) return;

        DailyForecast today = overview.getForecast().getTodayForecast();
        if (today == null) return;

        int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);

        if (today.getTemperature() != null) {
            int max = today.getTemperature().getMax();
            int min = today.getTemperature().getMin();
            int currentTemp = com.appengers.climatechangegameapp.ui.home.HomeFragment
                    .estimateCurrentTemp(min, max, currentHour);
            tvDetailTemp.setText(currentTemp + "°");
            tvDetailTempRange.setText("Min " + min + "°  Max " + max + "°");
        }

        if (today.getSummaryForecast() != null && today.getSummaryForecast().getEn() != null) {
            String summary = today.getSummaryForecast().getEn();
            tvDetailSummary.setText(summary);
            if (ivDetailIcon != null) {
                ivDetailIcon.setImageResource(WeatherIconHelper.getWeatherIconRes(summary));
            }
        }

        if (today.getMorningForecast() != null) {
            tvMorningDesc.setText(today.getMorningForecast().getEn());
        }
        if (today.getAfternoonForecast() != null) {
            tvAfternoonDesc.setText(today.getAfternoonForecast().getEn());
        }
        if (today.getNightForecast() != null) {
            tvNightDesc.setText(today.getNightForecast().getEn());
        }

        adapter.setItems(overview.getForecast().getSevenDays());
    }
}
