package com.appengers.climatechangegameapp.ui.advisory;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.model.AdvisoriesData;
import com.appengers.climatechangegameapp.data.model.WeatherOverviewModel;
import com.appengers.climatechangegameapp.ui.weather.WeatherViewModel;
import com.google.android.material.button.MaterialButton;

public class AdvisoriesFragment extends Fragment {

    public AdvisoriesFragment() {
        super(R.layout.fragment_advisories);
    }

    private WeatherViewModel weatherVm;

    private SwipeRefreshLayout swipeRefreshAdvisories;
    private ProgressBar progressAdvisories;
    private LinearLayout layoutEmptyAdvisories;
    private RecyclerView rvAdvisories;
    private AdvisoriesAdapter adapter;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        weatherVm = new ViewModelProvider(requireActivity()).get(WeatherViewModel.class);

        MaterialButton btnBack = view.findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        }

        swipeRefreshAdvisories    = view.findViewById(R.id.swipe_refresh_advisories);
        progressAdvisories    = view.findViewById(R.id.progress_advisories);
        layoutEmptyAdvisories = view.findViewById(R.id.layout_empty_advisories);
        rvAdvisories          = view.findViewById(R.id.rv_advisories);

        adapter = new AdvisoriesAdapter();
        rvAdvisories.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvAdvisories.setAdapter(adapter);

        swipeRefreshAdvisories.setColorSchemeColors(Color.parseColor("#0284C7"));
        swipeRefreshAdvisories.setOnRefreshListener(() -> weatherVm.forceRefresh());

        weatherVm.isLoading().observe(getViewLifecycleOwner(), loading -> {
            swipeRefreshAdvisories.setRefreshing(loading != null && loading);
        });
        weatherVm.loadFromGps(requireContext());
        weatherVm.getOverview().observe(getViewLifecycleOwner(), this::bindData);
    }

    private void bindData(WeatherOverviewModel overview) {
        if (overview == null) return;

        AdvisoriesData advisories = overview.getAdvisories();
        if (advisories != null && advisories.getTotal() > 0
                && advisories.getItems() != null && !advisories.getItems().isEmpty()) {
            layoutEmptyAdvisories.setVisibility(View.GONE);
            rvAdvisories.setVisibility(View.VISIBLE);
            adapter.setItems(advisories.getItems());
        } else {
            rvAdvisories.setVisibility(View.GONE);
            layoutEmptyAdvisories.setVisibility(View.VISIBLE);
        }
    }
}