package com.appengers.climatechangegameapp.ui.radar;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.AccountConflictCallback;
import com.appengers.climatechangegameapp.data.interfaces.AuthCallback;
import com.appengers.climatechangegameapp.data.interfaces.LocationCallback;
import com.appengers.climatechangegameapp.data.interfaces.ReportActionCallback;
import com.appengers.climatechangegameapp.data.model.CoordinateModel;
import com.appengers.climatechangegameapp.data.model.QuakeEventModel;
import com.appengers.climatechangegameapp.data.model.QuakeFeedModel;
import com.appengers.climatechangegameapp.data.model.ReportData;
import com.appengers.climatechangegameapp.data.model.ReportLocation;
import com.appengers.climatechangegameapp.data.model.ReportStatus;
import com.appengers.climatechangegameapp.data.model.   ReportStatusVoteSummary;
import com.appengers.climatechangegameapp.data.repository.AuthRepository;
import com.appengers.climatechangegameapp.data.repository.QuakeRepository;
import com.appengers.climatechangegameapp.services.location.LocationService;
import com.appengers.climatechangegameapp.ui.others.AccountConflictBottomFragment;
import com.appengers.climatechangegameapp.ui.others.TopBarHelper;
import com.appengers.climatechangegameapp.ui.preparedness.PreparednessViewModel;
import com.appengers.climatechangegameapp.ui.weather.WeatherViewModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import org.osmdroid.config.Configuration;
import org.osmdroid.config.IConfigurationProvider;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polygon;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RadarFragment extends Fragment {

    private RadarViewModel radarViewModel;
    private WeatherViewModel weatherViewModel;
    private PreparednessViewModel preparednessViewModel;

    private TabLayout tabLayoutRadar;
    private MaterialButton btnRadarAction;
    private MaterialButton btnEmptyReportsSignIn;
    private boolean pendingNavigateToReportHazard = false;
    @Nullable
    private BottomSheetDialog activeSignInDialog;

    private final ActivityResultLauncher<Intent> googleSignInLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    AuthRepository.getInstance().handleGoogleSignIn(result.getData(), new AuthCallback() {
                        @Override
                        public void onSuccess(FirebaseUser user) {
                            onGoogleSignInCompleted(user, false);
                        }

                        @Override
                        public void onError(String message) {
                            pendingNavigateToReportHazard = false;
                            if (!isAdded()) return;
                            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                        }

                        @Override
                        public void onAccountCollision(@Nullable String email) {
                            if (!isAdded()) return;
                            showAccountConflictSheet(email);
                        }
                    });
                } else {
                    pendingNavigateToReportHazard = false;
                }
            });

    // flood reporting tabs!
    private CoordinatorLayout layoutTabFloodReporting;
    private MapView mapUmReports;
    private MaterialButton btnRecenterUm;
    private MaterialButton btnRefreshMapReports;
    private BottomSheetBehavior<LinearLayout> bottomSheetBehavior;
    private ChipGroup chipGroupReportSubmenu;
    private Chip chipReportsAll;
    private Chip chipReportsMine;
    private Chip chipReportsReviews;
    private TextView tvFloodReportCount;
    private RecyclerView rvFloodReports;
    private LinearLayout layoutEmptyFloodReports;
    private TextView tvEmptyReportsTitle;
    private TextView tvEmptyReportsDesc;
    private FloodReportAdapter floodAdapter;

    private final List<ReportData> latestAllReports = new ArrayList<>();
    private final List<ReportData> latestReviewReports = new ArrayList<>();
    private boolean canUpdateReport = false;
    private final Map<String, ListenerRegistration> statusVoteListeners = new HashMap<>();
    private final Map<String, ReportStatusVoteSummary> statusVoteSummaries = new HashMap<>();
    private final Set<String> submittingVoteReportIds = new HashSet<>();

    // quakes tab!!
    private CoordinatorLayout layoutTabQuakes;
    private MapView mapQuakes;
    private ProgressBar progressQuakesLoading;
    private MaterialButton btnRecenterQuakes;
    private MaterialButton btnRefreshQuakes;
    private BottomSheetBehavior<LinearLayout> quakeBottomSheetBehavior;
    private ChipGroup chipGroupScope;
    private TextView tvQuakeCount;
    private TextView tvQuakeError;
    private RecyclerView rvQuakes;
    private LinearLayout layoutEmptyQuakes;
    private QuakeEventAdapter quakeAdapter;
    private boolean hasCenteredQuakeMap = false;

    public RadarFragment() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initOsmdroidConfig();
    }

    private void initOsmdroidConfig() {
        Context appCtx = requireContext().getApplicationContext();
        IConfigurationProvider conf = Configuration.getInstance();
        conf.setUserAgentValue(appCtx.getPackageName());
        File basePath = new File(appCtx.getCacheDir(), "osmdroid");
        File tileCache = new File(basePath, "tiles");
        conf.setOsmdroidBasePath(basePath);
        conf.setOsmdroidTileCache(tileCache);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_radar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        radarViewModel = new ViewModelProvider(requireActivity()).get(RadarViewModel.class);
        weatherViewModel = new ViewModelProvider(requireActivity()).get(WeatherViewModel.class);
        preparednessViewModel = new ViewModelProvider(requireActivity()).get(PreparednessViewModel.class);

        TopBarHelper.setup(view, this, "Radar", false);

        bindViews(view);
        setupOsmMap();
        setupQuakeMap();
        setupRecyclerViews();
        setupListeners();
        syncUserLocation();
        observeViewModel();
        radarViewModel.refreshUserEntitlement();
    }

    private void bindViews(@NonNull View view) {
        tabLayoutRadar = view.findViewById(R.id.tab_layout_radar);
        btnRadarAction = view.findViewById(R.id.btn_radar_action);

        layoutTabFloodReporting = view.findViewById(R.id.layout_tab_flood_reporting);
        mapUmReports = view.findViewById(R.id.map_um_reports);
        btnRecenterUm = view.findViewById(R.id.btn_recenter_um);
        btnRefreshMapReports = view.findViewById(R.id.btn_refresh_map_reports);

        LinearLayout bottomSheet = view.findViewById(R.id.bottom_sheet_flood_reports);
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
        bottomSheetBehavior.setHideable(false);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        chipGroupReportSubmenu = view.findViewById(R.id.chip_group_report_submenu);
        chipReportsAll = view.findViewById(R.id.chip_reports_all);
        chipReportsMine = view.findViewById(R.id.chip_reports_mine);
        chipReportsReviews = view.findViewById(R.id.chip_reports_reviews);
        tvFloodReportCount = view.findViewById(R.id.tv_flood_report_count);
        rvFloodReports = view.findViewById(R.id.rv_flood_reports);
        layoutEmptyFloodReports = view.findViewById(R.id.layout_empty_flood_reports);
        tvEmptyReportsTitle = view.findViewById(R.id.tv_empty_reports_title);
        tvEmptyReportsDesc = view.findViewById(R.id.tv_empty_reports_desc);
        btnEmptyReportsSignIn = view.findViewById(R.id.btn_empty_reports_sign_in);

        layoutTabQuakes = view.findViewById(R.id.layout_tab_quakes);
        mapQuakes = view.findViewById(R.id.map_quakes);
        progressQuakesLoading = view.findViewById(R.id.progress_quakes_loading);
        btnRecenterQuakes = view.findViewById(R.id.btn_recenter_quakes);
        btnRefreshQuakes = view.findViewById(R.id.btn_refresh_quakes);

        LinearLayout quakeBottomSheet = view.findViewById(R.id.bottom_sheet_quakes);
        quakeBottomSheetBehavior = BottomSheetBehavior.from(quakeBottomSheet);
        quakeBottomSheetBehavior.setHideable(false);
        quakeBottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        chipGroupScope = view.findViewById(R.id.chip_group_quake_scope);
        tvQuakeCount = view.findViewById(R.id.tv_quake_count);
        tvQuakeError = view.findViewById(R.id.tv_quake_error);
        rvQuakes = view.findViewById(R.id.rv_quakes);
        layoutEmptyQuakes = view.findViewById(R.id.layout_empty_quakes);
    }

    private void setupOsmMap() {
        if (mapUmReports == null) return;
        mapUmReports.setTileSource(TileSourceFactory.MAPNIK);
        mapUmReports.setMultiTouchControls(true);
        mapUmReports.setMinZoomLevel(12.0);
        mapUmReports.setMaxZoomLevel(19.0);
        int offsetY = -Math.round(105 * getResources().getDisplayMetrics().density); // remember: the offset here helps to center the map exactly (me whent rial and err)
        mapUmReports.setMapCenterOffset(0, offsetY);
        centerMapOnUm(false);
        mapUmReports.post(() -> {
            if (isAdded() && mapUmReports != null) {
                centerMapOnUm(false);
            }
        });
    }

    private void centerMapOnUm(boolean animate) {
        if (mapUmReports == null) return;
        GeoPoint umCenter = new GeoPoint(
                HazardMapMarkerHelper.UM_CENTER_LAT,
                HazardMapMarkerHelper.UM_CENTER_LNG);
        if (animate) {
            mapUmReports.getController().animateTo(umCenter, 15.5, 450L);
        } else {
            mapUmReports.getController().setZoom(15.5);
            mapUmReports.getController().setCenter(umCenter);
        }
    }

    private void setupQuakeMap() {
        if (mapQuakes == null) return;
        mapQuakes.setTileSource(TileSourceFactory.MAPNIK);
        mapQuakes.setMultiTouchControls(true);
        mapQuakes.setMinZoomLevel(2.0);
        mapQuakes.setMaxZoomLevel(18.0);
        mapQuakes.setHorizontalMapRepetitionEnabled(true);
        mapQuakes.setVerticalMapRepetitionEnabled(false);
        int offsetY = -Math.round(105 * getResources().getDisplayMetrics().density);
        mapQuakes.setMapCenterOffset(0, offsetY);
        centerQuakeMap(radarViewModel.getQuakeScope().getValue(), false);
        mapQuakes.post(() -> {
            if (isAdded() && mapQuakes != null) {
                centerQuakeMap(radarViewModel.getQuakeScope().getValue(), false);
            }
        });
    }

    private void centerQuakeMap(@Nullable String scope, boolean animate) {
        if (mapQuakes == null) return;
        boolean regional = TextUtils.isEmpty(scope) || QuakeRepository.SCOPE_REGIONAL.equals(scope);
        GeoPoint target = new GeoPoint(
                QuakeMapMarkerHelper.MY_CENTER_LAT,
                QuakeMapMarkerHelper.MY_CENTER_LNG);
        double zoom = regional ? QuakeMapMarkerHelper.REGIONAL_ZOOM : QuakeMapMarkerHelper.GLOBAL_ZOOM;
        if (animate) {
            mapQuakes.getController().animateTo(target, zoom, 450L);
        } else {
            mapQuakes.getController().setZoom(zoom);
            mapQuakes.getController().setCenter(target);
        }
    }

    private void setupRecyclerViews() {
        floodAdapter = new FloodReportAdapter();
        floodAdapter.setListener(this::openReportDetail);
        floodAdapter.setVoteListener(this::handleInlineStatusVote);
        rvFloodReports.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvFloodReports.setAdapter(floodAdapter);

        quakeAdapter = new QuakeEventAdapter();
        quakeAdapter.setListener(this::openQuakeDetail);
        rvQuakes.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvQuakes.setAdapter(quakeAdapter);
    }

    private void setupListeners() {
        tabLayoutRadar.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                RadarViewModel.RadarTab selected = tab.getPosition() == 1
                        ? RadarViewModel.RadarTab.QUAKES
                        : RadarViewModel.RadarTab.FLOOD_REPORTING;
                radarViewModel.setActiveTab(selected);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        chipGroupReportSubmenu.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip_reports_mine) {
                radarViewModel.setReportSubFilter(RadarViewModel.ReportSubFilter.YOUR_REPORTS);
            } else if (id == R.id.chip_reports_reviews && canUpdateReport) {
                radarViewModel.setReportSubFilter(RadarViewModel.ReportSubFilter.REVIEWS);
            } else {
                radarViewModel.setReportSubFilter(RadarViewModel.ReportSubFilter.ALL_CAMPUS);
            }
        });

        btnRecenterUm.setOnClickListener(v -> centerMapOnUm(true));
        btnRefreshMapReports.setOnClickListener(v -> {
            radarViewModel.loadReports();
            Toast.makeText(requireContext(), "Refreshing campus reports...", Toast.LENGTH_SHORT).show();
        });

        btnRecenterQuakes.setOnClickListener(v ->
                centerQuakeMap(radarViewModel.getQuakeScope().getValue(), true));
        btnRefreshQuakes.setOnClickListener(v -> {
            radarViewModel.loadQuakes();
            Toast.makeText(requireContext(), "Refreshing earthquakes...", Toast.LENGTH_SHORT).show();
        });

        btnRadarAction.setOnClickListener(v -> onRadarActionButtonClicked());
        btnEmptyReportsSignIn.setOnClickListener(v -> {
            pendingNavigateToReportHazard = false;
            launchGoogleSignIn();
        });

        chipGroupScope.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            String newScope = (id == R.id.chip_scope_all)
                    ? QuakeRepository.SCOPE_ALL
                    : QuakeRepository.SCOPE_REGIONAL;
            radarViewModel.setQuakeScope(newScope);
            centerQuakeMap(newScope, true);
        });
    }

    private void syncUserLocation() {
        CoordinateModel existingCoords = weatherViewModel.getSelectedCoordinates();
        if (existingCoords != null) {
            radarViewModel.setUserLocation(existingCoords);
            return;
        }

        LocationService locationService = new LocationService(requireContext());
        if (locationService.hasLocationPermission()) {
            locationService.getUserLocation(new LocationCallback() {
                @Override
                public void onLocationRetrieved(CoordinateModel location) {
                    if (!isAdded()) return;
                    radarViewModel.setUserLocation(location);
                }

                @Override
                public void onError(String message) {
                }
            });
        }
    }

    private void observeViewModel() {
        radarViewModel.getActiveTab().observe(getViewLifecycleOwner(), this::renderTabState);

        radarViewModel.isLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (progressQuakesLoading != null) {
                progressQuakesLoading.setVisibility(Boolean.TRUE.equals(isLoading) ? View.VISIBLE : View.GONE);
            }
        });

        radarViewModel.getQuakeScope().observe(getViewLifecycleOwner(), this::syncQuakeScopeChips);

        radarViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (tvQuakeError == null) return;
            if (TextUtils.isEmpty(error)) {
                tvQuakeError.setVisibility(View.GONE);
            } else {
                tvQuakeError.setText(error);
                tvQuakeError.setVisibility(View.VISIBLE);
            }
        });

        radarViewModel.getFloodReports().observe(getViewLifecycleOwner(), reports -> {
            latestAllReports.clear();
            if (reports != null) {
                latestAllReports.addAll(reports);
            }
            applyReportFilterAndRender();
        });

        radarViewModel.canUpdateReport().observe(getViewLifecycleOwner(), entitled -> {
            canUpdateReport = Boolean.TRUE.equals(entitled);
            if (chipReportsReviews != null) {
                chipReportsReviews.setVisibility(canUpdateReport ? View.VISIBLE : View.GONE);
            }
            if (!canUpdateReport
                    && radarViewModel.getReportSubFilter().getValue() == RadarViewModel.ReportSubFilter.REVIEWS) {
                radarViewModel.setReportSubFilter(RadarViewModel.ReportSubFilter.ALL_CAMPUS);
            }
            applyReportFilterAndRender();
        });

        radarViewModel.getReviewReports().observe(getViewLifecycleOwner(), reports -> {
            latestReviewReports.clear();
            if (reports != null) {
                latestReviewReports.addAll(reports);
            }
            applyReportFilterAndRender();
        });

        radarViewModel.getReportSubFilter().observe(getViewLifecycleOwner(), filter -> {
            syncSubmenuChips(filter);
            applyReportFilterAndRender();
        });

        radarViewModel.getQuakeFeed().observe(getViewLifecycleOwner(), this::renderQuakeFeed);
    }

    private void syncQuakeScopeChips(@Nullable String scope) {
        if (chipGroupScope == null) return;
        int targetId = QuakeRepository.SCOPE_ALL.equals(scope)
                ? R.id.chip_scope_all
                : R.id.chip_scope_regional;
        if (chipGroupScope.getCheckedChipId() != targetId) {
            chipGroupScope.check(targetId);
        }
    }

    private void syncSubmenuChips(@Nullable RadarViewModel.ReportSubFilter filter) {
        if (chipGroupReportSubmenu == null) return;
        int targetId;
        if (filter == RadarViewModel.ReportSubFilter.YOUR_REPORTS) {
            targetId = R.id.chip_reports_mine;
        } else if (filter == RadarViewModel.ReportSubFilter.REVIEWS && canUpdateReport) {
            targetId = R.id.chip_reports_reviews;
        } else {
            targetId = R.id.chip_reports_all;
        }
        if (chipGroupReportSubmenu.getCheckedChipId() != targetId) {
            chipGroupReportSubmenu.check(targetId);
        }
    }

    private void applyReportFilterAndRender() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String currentUid = (currentUser != null && !currentUser.isAnonymous())
                ? currentUser.getUid() : null;
        floodAdapter.setCurrentUserUid(currentUid);

        List<ReportData> allCampusReports = new ArrayList<>();
        List<ReportData> myReports = new ArrayList<>();

        for (ReportData report : latestAllReports) {
            if (report == null) continue;
            boolean isMine = currentUid != null && currentUid.equals(report.getReporterUid());
            if (isMine) {
                myReports.add(report);
            }
            if (report.isPublicVisible()
                    || (isMine && report.getStatusEnum() != ReportStatus.REJECTED)) {
                allCampusReports.add(report);
            }
        }

        allCampusReports.sort((a, b) -> {
            int pa = getAllCampusSortPriority(a.getStatusEnum());
            int pb = getAllCampusSortPriority(b.getStatusEnum());
            if (pa != pb) {
                return Integer.compare(pa, pb);
            }
            Date da = a.getCreatedAt() != null ? a.getCreatedAt() : a.getUpdatedAt();
            Date db = b.getCreatedAt() != null ? b.getCreatedAt() : b.getUpdatedAt();
            if (da == null && db == null) return 0;
            if (da == null) return 1;
            if (db == null) return -1;
            return db.compareTo(da);
        });

        chipReportsAll.setText("All Campus (" + allCampusReports.size() + ")");
        chipReportsMine.setText("Your Reports (" + myReports.size() + ")");
        if (chipReportsReviews != null) {
            chipReportsReviews.setText("Reviews (" + latestReviewReports.size() + ")");
        }

        RadarViewModel.ReportSubFilter filter = radarViewModel.getReportSubFilter().getValue();
        boolean showReviews = canUpdateReport && filter == RadarViewModel.ReportSubFilter.REVIEWS;
        boolean showMine = filter == RadarViewModel.ReportSubFilter.YOUR_REPORTS;
        boolean showAll = !showReviews && !showMine;
        List<ReportData> displayed = showReviews
                ? latestReviewReports
                : (showMine ? myReports : allCampusReports);

        int count = displayed.size();
        tvFloodReportCount.setText(count + (count == 1 ? " report" : " reports"));

        floodAdapter.setShowInlineVoting(showAll);
        syncStatusVoteListeners(showAll ? displayed : Collections.emptyList());
        floodAdapter.setVoteState(statusVoteSummaries, submittingVoteReportIds);
        floodAdapter.setItems(displayed);
        if (displayed.isEmpty()) {
            rvFloodReports.setVisibility(View.GONE);
            layoutEmptyFloodReports.setVisibility(View.VISIBLE);
            if (showReviews) {
                tvEmptyReportsTitle.setText("No Reports to Review");
                tvEmptyReportsDesc.setText("Disputed reports and false-rejection appeals will appear here for review!");
                btnEmptyReportsSignIn.setVisibility(View.GONE);
            } else if (showMine) {
                tvEmptyReportsTitle.setText("You Haven't Reported Anything Yet");
                tvEmptyReportsDesc.setText(currentUid == null
                        ? "Sign in with your UM email to track your submitted hazard reports."
                        : "Your submitted flood, blocked route, or fallen tree reports will appear here.");
                btnEmptyReportsSignIn.setVisibility(currentUid == null ? View.VISIBLE : View.GONE);
            } else {
                tvEmptyReportsTitle.setText("No Campus Hazard Reports");
                tvEmptyReportsDesc.setText("Report flash floods, blocked routes, or fallen trees around UM to alert the campus community!");
                btnEmptyReportsSignIn.setVisibility(View.GONE);
            }
        } else {
            layoutEmptyFloodReports.setVisibility(View.GONE);
            btnEmptyReportsSignIn.setVisibility(View.GONE);
            rvFloodReports.setVisibility(View.VISIBLE);
        }

        renderMapOverlays(displayed);
    }

    private static int getAllCampusSortPriority(@NonNull ReportStatus status) {
        switch (status) {
            case VERIFIED:
                return 0;
            case SUBSIDING:
                return 1;
            case PENDING_VERIFICATION:
                return 2;
            case RESOLVED:
                return 3;
            case REJECTED:
            default:
                return 4;
        }
    }

    private void syncStatusVoteListeners(@NonNull List<ReportData> visibleAllCampusReports) {
        Set<String> eligibleIds = new HashSet<>();
        for (ReportData report : visibleAllCampusReports) {
            if (FloodReportAdapter.isEligibleForInlineVote(report) && report.getId() != null) {
                eligibleIds.add(report.getId());
            }
        }

        Iterator<Map.Entry<String, ListenerRegistration>> it = statusVoteListeners.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, ListenerRegistration> entry = it.next();
            if (!eligibleIds.contains(entry.getKey())) {
                entry.getValue().remove();
                it.remove();
            }
        }

        for (String reportId : eligibleIds) {
            if (!statusVoteListeners.containsKey(reportId)) {
                attachStatusVoteListener(reportId, false);
            }
        }
    }

    private void attachStatusVoteListener(@NonNull String reportId, boolean forceRestart) {
        if (forceRestart) {
            ListenerRegistration existing = statusVoteListeners.remove(reportId);
            if (existing != null) {
                existing.remove();
            }
        }
        if (!forceRestart && statusVoteListeners.containsKey(reportId)) {
            return;
        }
        ListenerRegistration reg = radarViewModel.listenToStatusVotes(reportId, summary -> {
            if (!isAdded() || floodAdapter == null) return;
            statusVoteSummaries.put(reportId, summary);
            floodAdapter.updateVoteSummary(reportId, summary);
        });
        statusVoteListeners.put(reportId, reg);
    }

    private void handleInlineStatusVote(@NonNull ReportData report, @NonNull String vote) {
        if (!isAdded() || TextUtils.isEmpty(report.getId())) return;
        String reportId = report.getId();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            Toast.makeText(requireContext(),
                    "Sign in with your UM account to vote!!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (submittingVoteReportIds.contains(reportId)) {
            return;
        }
        ReportStatusVoteSummary existing = statusVoteSummaries.get(reportId);
        if (existing != null && existing.hasCurrentUserVoted()) {
            return;
        }

        submittingVoteReportIds.add(reportId);
        floodAdapter.setVoteSubmitting(reportId, true);

        radarViewModel.submitStatusVote(reportId, vote, new ReportActionCallback() {
            @Override
            public void onSuccess() {
                if (!isAdded() || floodAdapter == null) return;
                submittingVoteReportIds.remove(reportId);

                ReportStatusVoteSummary current = statusVoteSummaries.get(reportId);
                if (current == null) {
                    current = new ReportStatusVoteSummary();
                }
                if (!current.hasCurrentUserVoted()) {
                    int nextStill = current.getStillThereCount()
                            + (ReportStatusVoteSummary.VOTE_STILL_THERE.equals(vote) ? 1 : 0);
                    int nextSubsided = current.getSubsidedCount()
                            + (ReportStatusVoteSummary.VOTE_SUBSIDED.equals(vote) ? 1 : 0);
                    ReportStatusVoteSummary optimistic =
                            new ReportStatusVoteSummary(nextStill, nextSubsided, vote);
                    statusVoteSummaries.put(reportId, optimistic);
                    attachStatusVoteListener(reportId, true);
                }
                ReportStatusVoteSummary latest = statusVoteSummaries.get(reportId);
                if (latest == null) {
                    latest = new ReportStatusVoteSummary();
                }
                floodAdapter.updateVoteState(reportId, latest, false);
            }

            @Override
            public void onError(@NonNull String message) {
                if (!isAdded() || floodAdapter == null) return;
                submittingVoteReportIds.remove(reportId);
                floodAdapter.setVoteSubmitting(reportId, false);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearStatusVoteListeners() {
        for (ListenerRegistration reg : statusVoteListeners.values()) {
            if (reg != null) {
                reg.remove();
            }
        }
        statusVoteListeners.clear();
        submittingVoteReportIds.clear();
        statusVoteSummaries.clear();
    }

    private void renderMapOverlays(@NonNull List<ReportData> reports) {
        if (mapUmReports == null || getContext() == null) return;
        mapUmReports.getOverlays().clear();
        mapUmReports.getOverlays().add(HazardMapMarkerHelper.buildUmBoundaryOverlay(requireContext()));

        // warning (exl resolvd + rejected)
        for (ReportData report : reports) {
            if (report == null) continue;
            ReportStatus status = report.getStatusEnum();
            if (status == ReportStatus.RESOLVED || status == ReportStatus.REJECTED) {
                continue;
            }
            Polygon warningCircle = HazardMapMarkerHelper.buildWarningCircle(report);
            if (warningCircle != null) {
                mapUmReports.getOverlays().add(warningCircle);
            }
        }

        // basically to give it the func
        for (ReportData report : reports) {
            if (report == null) continue;
            ReportStatus status = report.getStatusEnum();
            if (status == ReportStatus.RESOLVED || status == ReportStatus.REJECTED) {
                continue;
            }
            ReportLocation loc = report.getLocation();
            if (loc == null || (loc.getLatitude() == 0.0 && loc.getLongitude() == 0.0)) {
                continue;
            }
            Marker marker = new Marker(mapUmReports);
            marker.setPosition(new GeoPoint(loc.getLatitude(), loc.getLongitude()));
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
            marker.setIcon(HazardMapMarkerHelper.createPinDrawable(requireContext(), report));
            marker.setTitle(report.getHazardTypeEnum().getDisplayName());
            marker.setOnMarkerClickListener((clickedMarker, mapView) -> {
                openReportDetail(report);
                return true;
            });
            mapUmReports.getOverlays().add(marker);
        }

        mapUmReports.invalidate();
    }

    private void openReportDetail(@NonNull ReportData report) {
        if (getView() == null || !isAdded()) return;
        radarViewModel.selectReport(report);
        Bundle args = new Bundle();
        args.putString(ReportDetailFragment.ARG_REPORT_ID, report.getId());
        Navigation.findNavController(getView()).navigate(R.id.action_radar_to_reportDetail, args);
    }

    private void renderTabState(@Nullable RadarViewModel.RadarTab tab) {
        boolean isQuakes = tab == RadarViewModel.RadarTab.QUAKES;
        layoutTabFloodReporting.setVisibility(isQuakes ? View.GONE : View.VISIBLE);
        layoutTabQuakes.setVisibility(isQuakes ? View.VISIBLE : View.GONE);
        btnRadarAction.setVisibility(isQuakes ? View.GONE : View.VISIBLE);

        int expectedIndex = isQuakes ? 1 : 0;
        TabLayout.Tab targetTab = tabLayoutRadar.getTabAt(expectedIndex);
        if (targetTab != null && !targetTab.isSelected()) {
            targetTab.select();
        }

        if (isQuakes && mapQuakes != null) {
            if (!hasCenteredQuakeMap) {
                hasCenteredQuakeMap = true;
                mapQuakes.post(() -> {
                    if (isAdded() && mapQuakes != null) {
                        centerQuakeMap(radarViewModel.getQuakeScope().getValue(), false);
                    }
                });
            }
            mapQuakes.invalidate();
        } else {
            btnRadarAction.setText("Report Hazard");
            btnRadarAction.setIconResource(R.drawable.ic_add);
        }
    }

    private void renderQuakeFeed(@Nullable QuakeFeedModel feed) {
        List<QuakeEventModel> events = feed != null ? feed.getEvents() : null;
        int count = events != null ? events.size() : 0;
        tvQuakeCount.setText(count + (count == 1 ? " event" : " events"));

        quakeAdapter.setItems(events);
        if (events == null || events.isEmpty()) {
            rvQuakes.setVisibility(View.GONE);
            layoutEmptyQuakes.setVisibility(View.VISIBLE);
        } else {
            layoutEmptyQuakes.setVisibility(View.GONE);
            rvQuakes.setVisibility(View.VISIBLE);
        }

        renderQuakeMapOverlays(events);
    }

    private void renderQuakeMapOverlays(@Nullable List<QuakeEventModel> events) {
        if (mapQuakes == null || getContext() == null) return;
        mapQuakes.getOverlays().clear();

        if (events != null) {
            for (QuakeEventModel event : events) {
                if (event == null || event.getCoordinates() == null) continue;
                double lat = event.getCoordinates().getLatitude();
                double lng = event.getCoordinates().getLongitude();
                if (lat == 0.0 && lng == 0.0) continue;

                Marker marker = new Marker(mapQuakes);
                marker.setPosition(new GeoPoint(lat, lng));
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
                marker.setIcon(QuakeMapMarkerHelper.createQuakePinDrawable(requireContext(), event));
                marker.setTitle(!TextUtils.isEmpty(event.getTitle())
                        ? event.getTitle() : "Earthquake Event");
                marker.setOnMarkerClickListener((clickedMarker, mapView) -> {
                    openQuakeDetail(event);
                    return true;
                });
                mapQuakes.getOverlays().add(marker);
            }
        }

        mapQuakes.invalidate();
    }

    private void openQuakeDetail(@NonNull QuakeEventModel event) {
        if (getView() == null || !isAdded() || TextUtils.isEmpty(event.getId())) return;
        radarViewModel.selectQuakePreview(event);
        Bundle args = new Bundle();
        args.putString(QuakeDetailFragment.ARG_QUAKE_ID, event.getId());
        Navigation.findNavController(getView()).navigate(R.id.action_radar_to_quakeDetail, args);
    }

    private void onRadarActionButtonClicked() {
        if (radarViewModel.getActiveTab().getValue() == RadarViewModel.RadarTab.FLOOD_REPORTING
                && getView() != null) {
            if (isUserSignedIn()) {
                Navigation.findNavController(getView()).navigate(R.id.action_radar_to_reportHazard);
            } else {
                showSignInRequiredBottomSheet();
            }
        }
    }

    private boolean isUserSignedIn() {
        AuthRepository authRepo = AuthRepository.getInstance();
        return authRepo.getCurrentUser() != null && !authRepo.isGuest();
    }

    private void launchGoogleSignIn() {
        if (getContext() == null) return;
        Intent signInIntent = AuthRepository.getInstance().getGoogleSignInIntent(requireContext());
        googleSignInLauncher.launch(signInIntent);
    }

    private void showSignInRequiredBottomSheet() {
        if (!isAdded()) return;
        if (activeSignInDialog != null) {
            activeSignInDialog.dismiss();
            activeSignInDialog = null;
        }
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        activeSignInDialog = dialog;
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_report_sign_in, null, false);
        dialog.setContentView(sheetView);
        dialog.setOnDismissListener(d -> {
            if (activeSignInDialog == dialog) {
                activeSignInDialog = null;
            }
        });

        MaterialButton btnSignIn = sheetView.findViewById(R.id.btn_google_sign_in);
        MaterialButton btnCancel = sheetView.findViewById(R.id.btn_signin_cancel);

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSignIn.setOnClickListener(v -> {
            pendingNavigateToReportHazard = true;
            dialog.dismiss();
            launchGoogleSignIn();
        });

        dialog.show();
    }

    private void showAccountConflictSheet(@Nullable String email) {
        AccountConflictBottomFragment conflictSheet = AccountConflictBottomFragment.newInstance(email);
        conflictSheet.setCallback(new AccountConflictCallback() {
            @Override
            public void onMergeAndSignIn() {
                completePendingSignIn(false);
            }

            @Override
            public void onOverwriteLocalAndSignIn() {
                completePendingSignIn(true);
            }

            @Override
            public void onCancelled() {
                pendingNavigateToReportHazard = false;
                AuthRepository.getInstance().clearPendingCredential();
            }
        });
        conflictSheet.show(getChildFragmentManager(), "AccountConflictBottomSheet");
    }

    private void completePendingSignIn(boolean replaceLocalData) {
        AuthRepository.getInstance().signInWithPendingCredential(new AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                onGoogleSignInCompleted(user, replaceLocalData);
            }

            @Override
            public void onError(String message) {
                pendingNavigateToReportHazard = false;
                if (!isAdded()) return;
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void onGoogleSignInCompleted(@NonNull FirebaseUser user, boolean replaceLocalData) {
        if (!isAdded()) {
            pendingNavigateToReportHazard = false;
            return;
        }
        String email = user.getEmail() != null ? user.getEmail() : "Google account";
        Toast.makeText(requireContext(), "Signed in as " + email, Toast.LENGTH_SHORT).show();
        if (preparednessViewModel != null) {
            if (replaceLocalData) {
                preparednessViewModel.replaceLocalWithCloud();
            } else {
                preparednessViewModel.refreshAndSync();
            }
        }
        radarViewModel.loadReports();
        radarViewModel.refreshUserEntitlement();
        applyReportFilterAndRender();

        if (pendingNavigateToReportHazard) {
            pendingNavigateToReportHazard = false;
            if (getView() != null) {
                Navigation.findNavController(getView()).navigate(R.id.action_radar_to_reportHazard);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (radarViewModel != null) {
            radarViewModel.refreshUserEntitlement();
        }
        if (mapUmReports != null) {
            mapUmReports.onResume();
        }
        if (mapQuakes != null) {
            mapQuakes.onResume();
        }
    }

    @Override
    public void onPause() {
        if (mapUmReports != null) {
            mapUmReports.onPause();
        }
        if (mapQuakes != null) {
            mapQuakes.onPause();
        }
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        if (activeSignInDialog != null) {
            activeSignInDialog.dismiss();
            activeSignInDialog = null;
        }
        clearStatusVoteListeners();
        if (mapUmReports != null) {
            mapUmReports.onDetach();
            mapUmReports = null;
        }
        if (mapQuakes != null) {
            mapQuakes.onDetach();
            mapQuakes = null;
        }
        hasCenteredQuakeMap = false;
        super.onDestroyView();
    }
}
