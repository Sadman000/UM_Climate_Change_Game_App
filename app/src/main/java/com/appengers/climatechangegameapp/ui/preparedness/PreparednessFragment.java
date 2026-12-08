package com.appengers.climatechangegameapp.ui.preparedness;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.ContainerActionListener;
import com.appengers.climatechangegameapp.data.model.PreparednessContainerModel;
import com.appengers.climatechangegameapp.services.notifications.PreparednessReminderScheduler;
import com.appengers.climatechangegameapp.ui.others.TopBarHelper;
import com.appengers.climatechangegameapp.ui.preparedness.container.ContainerCreateFragment;
import com.appengers.climatechangegameapp.ui.preparedness.container.ContainerEditFragment;
import com.appengers.climatechangegameapp.ui.preparedness.container.PreparednessContainerAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;

/**
 * Preparedness Fragment
 * @author Hafidz Muhammad Rizky
 */
public class PreparednessFragment extends Fragment {

    private PreparednessViewModel preparednessViewModel;

    // readiness overawll >,<
    private TextView tvOverallPercentage;
    private TextView tvOverallReadySummary;
    private LinearProgressIndicator progressOverallReadiness;
    private TextView tvCountReady;
    private TextView tvCountExpired;
    private TextView tvCountCheckDue;
    private TextView tvCountExpiringSoon;

    // containers >,<
    private TextView tvContainerCount;
    private RecyclerView rvContainers;
    private LinearLayout layoutEmptyContainers;
    private PreparednessContainerAdapter adapter;
    private MaterialButton btnAddContainer;
    private SwipeRefreshLayout swipeRefresh;

    // notification permission card >.<
    private MaterialCardView cardNotificationPermission;
    private MaterialButton btnAllowNotifications;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (!isAdded()) return;
                updateNotificationPermissionCard();
                if (isGranted && hasNotificationPermission(requireContext())) {
                    PreparednessReminderScheduler.ensureDailyReminderScheduled(requireContext());
                    PreparednessReminderScheduler.triggerImmediateCheck(requireContext());
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        && !shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                    openAppNotificationSettings();
                }
            });

    private final ActivityResultLauncher<Intent> notificationSettingsLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (!isAdded()) return;
                updateNotificationPermissionCard();
                if (hasNotificationPermission(requireContext())) {
                    PreparednessReminderScheduler.ensureDailyReminderScheduled(requireContext());
                    PreparednessReminderScheduler.triggerImmediateCheck(requireContext());
                }
            });

    public PreparednessFragment() {

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_preparedness, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        preparednessViewModel = new ViewModelProvider(requireActivity()).get(PreparednessViewModel.class);

        TopBarHelper.setup(view, this, "Preparedness", false);

        bindViews(view);
        setupRecyclerView();
        setupListeners();
        updateNotificationPermissionCard();
        PreparednessReminderScheduler.ensureDailyReminderScheduled(requireContext());

        preparednessViewModel.getContainerModel().observe(getViewLifecycleOwner(), this::renderContainers);
    }

    @Override
    public void onResume() {
        super.onResume();
        boolean wasVisible = cardNotificationPermission != null && cardNotificationPermission.getVisibility() == View.VISIBLE;
        updateNotificationPermissionCard();
        if (wasVisible && hasNotificationPermission(requireContext())) {
            PreparednessReminderScheduler.ensureDailyReminderScheduled(requireContext());
            PreparednessReminderScheduler.triggerImmediateCheck(requireContext());
        }
    }

    private void bindViews(@NonNull View view) {
        tvOverallPercentage = view.findViewById(R.id.tv_overall_percentage);
        tvOverallReadySummary = view.findViewById(R.id.tv_overall_ready_summary);
        progressOverallReadiness = view.findViewById(R.id.progress_overall_readiness);
        tvCountReady = view.findViewById(R.id.tv_count_ready);
        tvCountExpired = view.findViewById(R.id.tv_count_expired);
        tvCountCheckDue = view.findViewById(R.id.tv_count_check_due);
        tvCountExpiringSoon = view.findViewById(R.id.tv_count_expiring_soon);

        tvContainerCount = view.findViewById(R.id.tv_container_count);
        rvContainers = view.findViewById(R.id.rv_containers);
        layoutEmptyContainers = view.findViewById(R.id.layout_empty_containers);

        btnAddContainer = view.findViewById(R.id.btn_add_container);
        swipeRefresh = view.findViewById(R.id.swipe_refresh_preparedness);
        cardNotificationPermission = view.findViewById(R.id.card_notification_permission);
        btnAllowNotifications = view.findViewById(R.id.btn_allow_notifications);
    }

    private void setupRecyclerView() {
        adapter = new PreparednessContainerAdapter();
        adapter.setListener(new ContainerActionListener() {
            @Override
            public void onContainerClicked(PreparednessContainerModel container) {
                onOpenContainerDetail(container);
            }

            @Override
            public void onEditContainerClicked(PreparednessContainerModel container) {
                onOpenEditContainerSheet(container);
            }
        });

        rvContainers.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvContainers.setAdapter(adapter);
    }

    private void setupListeners() {
        btnAddContainer.setOnClickListener(v -> onOpenCreateContainerSheet());
        if (btnAllowNotifications != null) {
            btnAllowNotifications.setOnClickListener(v -> onAllowNotificationsClicked());
        }
        if (swipeRefresh != null) {
            swipeRefresh.setColorSchemeColors(Color.parseColor("#0284C7"));
            swipeRefresh.setOnRefreshListener(() -> preparednessViewModel.refreshAndSync());
        }
    }

    private void updateNotificationPermissionCard() {
        if (cardNotificationPermission == null || getContext() == null) return;
        boolean granted = hasNotificationPermission(requireContext());
        cardNotificationPermission.setVisibility(granted ? View.GONE : View.VISIBLE);
    }

    private boolean hasNotificationPermission(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            boolean runtimeGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
            if (!runtimeGranted) return false;
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    private void onAllowNotificationsClicked() {
        if (getContext() == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            openAppNotificationSettings();
        }
    }

    private void openAppNotificationSettings() {
        if (getContext() == null) return;
        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().getPackageName());
        try {
            notificationSettingsLauncher.launch(intent);
        } catch (Exception e) {
            Intent fallback = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(Uri.fromParts("package", requireContext().getPackageName(), null));
            notificationSettingsLauncher.launch(fallback);
        }
    }

    protected void renderContainers(@Nullable List<PreparednessContainerModel> containers) {
        if (swipeRefresh != null) {
            swipeRefresh.setRefreshing(false);
        }
        int kitCount = containers != null ? containers.size() : 0;
        tvContainerCount.setText(kitCount + (kitCount == 1 ? " kit" : " kits"));

        if (containers == null || containers.isEmpty()) {
            rvContainers.setVisibility(View.GONE);
            layoutEmptyContainers.setVisibility(View.VISIBLE);
        } else {
            layoutEmptyContainers.setVisibility(View.GONE);
            rvContainers.setVisibility(View.VISIBLE);
        }

        adapter.setItems(containers);
        updateOverallReadiness(containers);
    }

    protected void updateOverallReadiness(@Nullable List<PreparednessContainerModel> containers) {
        int totalItems = 0;
        int readyCount = 0;
        int expiredCount = 0;
        int checkDueCount = 0;
        int expiredSoonCount = 0;

        if (containers != null) {
            for (PreparednessContainerModel container : containers) {
                if (container == null || container.getItems() == null) continue;
                totalItems += container.getItemsCount();
                readyCount += container.getItemsReadyCount();
                expiredCount += container.getItemsExpiredCount();
                checkDueCount += container.getItemsCheckedDueCount();
                expiredSoonCount += container.getItemsExpiredSoonCount();
            }
        }

        int percentage = totalItems > 0 ? Math.round((readyCount * 100f) / totalItems) : 0;

        tvOverallPercentage.setText(percentage + "%");
        tvOverallReadySummary.setText(readyCount + " of " + totalItems + " items ready");
        progressOverallReadiness.setProgress(percentage);

        tvCountReady.setText(String.valueOf(readyCount));
        tvCountExpired.setText(String.valueOf(expiredCount));
        tvCountCheckDue.setText(String.valueOf(checkDueCount));
        tvCountExpiringSoon.setText(String.valueOf(expiredSoonCount));
    }

    // sheet launchers (the boittomsheet stuff, pencils, and open the container detail)
    protected void onOpenContainerDetail(@NonNull PreparednessContainerModel container) {
        preparednessViewModel.selectContainer(container.getId());
        Bundle args = new Bundle();
        args.putString(PreparednessFragmentDetail.ARG_CONTAINER_ID, container.getId());
        if (getView() != null) {
            Navigation.findNavController(getView())
                    .navigate(R.id.action_preparedness_to_detail, args);
        }
    }

    protected void onOpenEditContainerSheet(@NonNull PreparednessContainerModel container) {
        ContainerEditFragment.newInstance(container.getId())
                .show(getChildFragmentManager(), "ContainerEditBottomSheet");
    }

    protected void onOpenCreateContainerSheet() {
        ContainerCreateFragment sheet = ContainerCreateFragment.newInstance();
        sheet.setCallback((name, locationNote) -> {
            PreparednessContainerModel container = new PreparednessContainerModel();
            container.setName(name);
            container.setLocationNote(locationNote);
            preparednessViewModel.upsertContainer(container);
        });
        sheet.show(getChildFragmentManager(), "ContainerCreateBottomSheet");
    }
}
