package com.appengers.climatechangegameapp.ui.radar;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.model.QuakeEventModel;
import com.appengers.climatechangegameapp.data.model.QuakeSource;
import com.appengers.climatechangegameapp.data.repository.QuakeRepository;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.io.IOException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class QuakeDetailFragment extends Fragment {

    public static final String ARG_QUAKE_ID = "arg_quake_id";

    private static final DateTimeFormatter DISPLAY_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, h:mm:ss a", Locale.getDefault());
    private static final String[] ROMAN_MMI = {
            "", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"
    };

    private RadarViewModel radarViewModel;
    private final OkHttpClient httpClient = new OkHttpClient();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    private String quakeId;
    @Nullable
    private Call activeMapCall;
    @Nullable
    private String loadedMapUrl;
    @Nullable
    private Bitmap loadedMapBitmap;
    @Nullable
    private String currentPlaceLabel;
    @Nullable
    private String currentCoordsLabel;
    @Nullable
    private BottomSheetDialog activeMapDialog;

    // floating ctrls
    private LinearLayout layoutTopControls;
    private MaterialButton btnBack;
    private MaterialButton btnExpandMap;
    private MaterialButton btnRefreshQuakeDetail;
    private SwipeRefreshLayout swipeRefreshQuakeDetail;
    private LinearLayout layoutQuakeDetailContent;

    // map n spacer stuff
    private View viewHeroTouchArea;
    private ImageView ivQuakeMap;
    private ProgressBar progressQuakeMap;
    private TextView tvQuakeMapError;

    private LinearLayout layoutTsunamiAlert;
    private View dividerTsunamiAlert;
    private TextView tvQuakeDetailError;
    private TextView tvHeroMagnitude;
    private TextView tvHeroMagType;
    private TextView tvHeroCategory;
    private TextView tvHeroPlace;
    private TextView tvHeroTiming;
    private LinearLayout layoutHeroPills;
    private TextView tvHeroStatus;
    private TextView tvHeroScope;
    private ChipGroup chipGroupQuakeSources;

    private TextView tvStatDepth;
    private TextView tvStatDepthClass;
    private TextView tvStatDistance;
    private TextView tvStatDistanceDir;
    private TextView tvStatFelt;
    private TextView tvStatFeltSub;

    private View dividerHeroFooter;
    private LinearLayout layoutMetaRefPoint;
    private TextView tvMetaRefPoint;
    private LinearLayout layoutMetaCoords;
    private TextView tvMetaCoords;
    private LinearLayout layoutMetaUtc;
    private TextView tvMetaUtc;
    private MaterialButton btnQuakeOpenMaps;

    private MaterialCardView cardMetMalaysiaData;
    private TextView tvMetStatusBm;
    private LinearLayout layoutMetLocal;
    private TextView tvMetLocalPrimary;
    private TextView tvMetLocalBm;
    private LinearLayout layoutMetMalaysiaRef;
    private TextView tvMetMalaysiaRefPrimary;
    private TextView tvMetMalaysiaRefBm;
    private MaterialButton btnOpenMetMalaysia;

    private MaterialCardView cardUsgsData;
    private LinearLayout layoutUsgsMetrics;
    private LinearLayout layoutUsgsActions;
    private MaterialButton btnOpenUsgsEvent;
    private MaterialButton btnOpenUsgsMap;

    public QuakeDetailFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_quake_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        radarViewModel = new ViewModelProvider(requireActivity()).get(RadarViewModel.class);
        bindViews(view);
        applyWindowInsets(view);
        resolveInitialQuake();
        setupListeners();
        observeViewModel();
    }

    private void bindViews(@NonNull View view) {
        layoutTopControls = view.findViewById(R.id.layout_top_controls);
        btnBack = view.findViewById(R.id.btn_back);
        btnExpandMap = view.findViewById(R.id.btn_expand_map);
        btnRefreshQuakeDetail = view.findViewById(R.id.btn_refresh_quake_detail);
        swipeRefreshQuakeDetail = view.findViewById(R.id.swipe_refresh_quake_detail);
        layoutQuakeDetailContent = view.findViewById(R.id.layout_quake_detail_content);

        viewHeroTouchArea = view.findViewById(R.id.view_hero_touch_area);
        ivQuakeMap = view.findViewById(R.id.iv_quake_map);
        progressQuakeMap = view.findViewById(R.id.progress_quake_map);
        tvQuakeMapError = view.findViewById(R.id.tv_quake_map_error);

        btnExpandMap.setIcon(new ExpandIconDrawable(dp(20), ContextCompat.getColor(requireContext(), R.color.on_surface)));

        layoutTsunamiAlert = view.findViewById(R.id.layout_tsunami_alert);
        dividerTsunamiAlert = view.findViewById(R.id.divider_tsunami_alert);
        tvQuakeDetailError = view.findViewById(R.id.tv_quake_detail_error);
        tvHeroMagnitude = view.findViewById(R.id.tv_hero_magnitude);
        tvHeroMagType = view.findViewById(R.id.tv_hero_mag_type);
        tvHeroCategory = view.findViewById(R.id.tv_hero_category);
        tvHeroPlace = view.findViewById(R.id.tv_hero_place);
        tvHeroTiming = view.findViewById(R.id.tv_hero_timing);
        layoutHeroPills = view.findViewById(R.id.layout_hero_pills);
        tvHeroStatus = view.findViewById(R.id.tv_hero_status);
        tvHeroScope = view.findViewById(R.id.tv_hero_scope);
        chipGroupQuakeSources = view.findViewById(R.id.chip_group_quake_sources);

        tvStatDepth = view.findViewById(R.id.tv_stat_depth);
        tvStatDepthClass = view.findViewById(R.id.tv_stat_depth_class);
        tvStatDistance = view.findViewById(R.id.tv_stat_distance);
        tvStatDistanceDir = view.findViewById(R.id.tv_stat_distance_dir);
        tvStatFelt = view.findViewById(R.id.tv_stat_felt);
        tvStatFeltSub = view.findViewById(R.id.tv_stat_felt_sub);

        dividerHeroFooter = view.findViewById(R.id.divider_hero_footer);
        layoutMetaRefPoint = view.findViewById(R.id.layout_meta_ref_point);
        tvMetaRefPoint = view.findViewById(R.id.tv_meta_ref_point);
        layoutMetaCoords = view.findViewById(R.id.layout_meta_coords);
        tvMetaCoords = view.findViewById(R.id.tv_meta_coords);
        layoutMetaUtc = view.findViewById(R.id.layout_meta_utc);
        tvMetaUtc = view.findViewById(R.id.tv_meta_utc);
        btnQuakeOpenMaps = view.findViewById(R.id.btn_quake_open_maps);

        cardMetMalaysiaData = view.findViewById(R.id.card_metmalaysia_data);
        tvMetStatusBm = view.findViewById(R.id.tv_met_status_bm);
        layoutMetLocal = view.findViewById(R.id.layout_met_local);
        tvMetLocalPrimary = view.findViewById(R.id.tv_met_local_primary);
        tvMetLocalBm = view.findViewById(R.id.tv_met_local_bm);
        layoutMetMalaysiaRef = view.findViewById(R.id.layout_met_malaysia_ref);
        tvMetMalaysiaRefPrimary = view.findViewById(R.id.tv_met_malaysia_ref_primary);
        tvMetMalaysiaRefBm = view.findViewById(R.id.tv_met_malaysia_ref_bm);
        btnOpenMetMalaysia = view.findViewById(R.id.btn_open_metmalaysia);

        cardUsgsData = view.findViewById(R.id.card_usgs_data);
        layoutUsgsMetrics = view.findViewById(R.id.layout_usgs_metrics);
        layoutUsgsActions = view.findViewById(R.id.layout_usgs_actions);
        btnOpenUsgsEvent = view.findViewById(R.id.btn_open_usgs_event);
        btnOpenUsgsMap = view.findViewById(R.id.btn_open_usgs_map);
    }

    private void applyWindowInsets(@NonNull View rootView) {
        final int baseBottom = layoutQuakeDetailContent.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            int resolvedTop = sysInsets.top > 0 ? sysInsets.top + dp(10) : dp(16);
            layoutTopControls.setPadding(
                    layoutTopControls.getPaddingLeft(),
                    resolvedTop,
                    layoutTopControls.getPaddingRight(),
                    layoutTopControls.getPaddingBottom());
            if (swipeRefreshQuakeDetail != null) {
                swipeRefreshQuakeDetail.setProgressViewOffset(
                        false,
                        resolvedTop + dp(44),
                        resolvedTop + dp(96));
            }
            layoutQuakeDetailContent.setPadding(
                    layoutQuakeDetailContent.getPaddingLeft(),
                    layoutQuakeDetailContent.getPaddingTop(),
                    layoutQuakeDetailContent.getPaddingRight(),
                    baseBottom + sysInsets.bottom);
            return windowInsets;
        });

        requestApplyInsetsWhenAttached(rootView);
    }

    private static void requestApplyInsetsWhenAttached(@NonNull View view) {
        if (view.isAttachedToWindow()) {
            ViewCompat.requestApplyInsets(view);
        } else {
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(@NonNull View v) {
                    v.removeOnAttachStateChangeListener(this);
                    ViewCompat.requestApplyInsets(v);
                }

                @Override
                public void onViewDetachedFromWindow(@NonNull View v) {
                }
            });
        }
    }

    private void resolveInitialQuake() {
        Bundle args = getArguments();
        if (args != null) {
            quakeId = args.getString(ARG_QUAKE_ID);
        }

        QuakeEventModel current = radarViewModel.getSelectedQuakeDetail().getValue();
        if (current != null && (TextUtils.isEmpty(quakeId) || quakeId.equals(current.getId()))) {
            quakeId = current.getId();
            renderQuake(current);
        }

        if (TextUtils.isEmpty(quakeId)) {
            Toast.makeText(requireContext(), "Earthquake event not found.", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(requireView()).navigateUp();
            return;
        }

        radarViewModel.loadQuakeDetail(quakeId);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        btnRefreshQuakeDetail.setOnClickListener(v -> refreshDetail());
        btnExpandMap.setOnClickListener(v -> showFullMapDialog());
        viewHeroTouchArea.setOnClickListener(v -> showFullMapDialog());

        swipeRefreshQuakeDetail.setColorSchemeColors(ContextCompat.getColor(requireContext(), R.color.primary));
        swipeRefreshQuakeDetail.setOnRefreshListener(this::refreshDetail);
    }

    private void refreshDetail() {
        if (TextUtils.isEmpty(quakeId)) {
            swipeRefreshQuakeDetail.setRefreshing(false);
            return;
        }
        if (loadedMapBitmap == null) {
            loadedMapUrl = null;
        }
        radarViewModel.loadQuakeDetail(quakeId);
    }

    private void observeViewModel() {
        radarViewModel.isQuakeDetailLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (swipeRefreshQuakeDetail != null) {
                swipeRefreshQuakeDetail.setRefreshing(Boolean.TRUE.equals(isLoading));
            }
        });

        radarViewModel.getQuakeDetailError().observe(getViewLifecycleOwner(), error -> {
            if (tvQuakeDetailError == null) return;
            if (TextUtils.isEmpty(error)) {
                tvQuakeDetailError.setVisibility(View.GONE);
            } else {
                tvQuakeDetailError.setText(error);
                tvQuakeDetailError.setVisibility(View.VISIBLE);
            }
        });

        radarViewModel.getSelectedQuakeDetail().observe(getViewLifecycleOwner(), event -> {
            if (event == null || !isAdded()) return;
            if (TextUtils.isEmpty(quakeId) || quakeId.equals(event.getId())) {
                renderQuake(event);
            }
        });
    }

    private void renderQuake(@NonNull QuakeEventModel event) {
        if (!isAdded() || layoutQuakeDetailContent == null) return;

        QuakeEventModel.Magnitude mag = event.getMagnitude();
        QuakeEventModel.Coordinates coords = event.getCoordinates();
        QuakeEventModel.Location loc = event.getLocation();
        QuakeEventModel.MalaysiaContext myCtx = event.getMalaysiaContext();
        QuakeEventModel.Timing timing = event.getTiming();
        QuakeEventModel.Visual visual = event.getVisual();
        QuakeEventModel.UsgsData usgsData = event.getUsgsData();

        String place = resolveDisplayPlace(event, loc);
        currentPlaceLabel = place;
        currentCoordsLabel = coords != null
                ? String.format(Locale.US, "%.4f, %.4f", coords.getLatitude(), coords.getLongitude())
                : null;

        renderHeroMap(event, visual, usgsData);

        int tsunamiVis = event.isTsunamiAlert() ? View.VISIBLE : View.GONE;
        layoutTsunamiAlert.setVisibility(tsunamiVis);
        dividerTsunamiAlert.setVisibility(tsunamiVis);

        renderHeroSection(event, mag, loc, timing, place);
        renderStatStrip(event, coords, myCtx, usgsData);
        renderMetadataFooter(event, coords, myCtx, timing, place);

        renderMetMalaysiaCard(event, myCtx);
        renderUsgsCard(event, visual);
    }

    private void renderHeroMap(@NonNull QuakeEventModel event,
                               @Nullable QuakeEventModel.Visual visual,
                               @Nullable QuakeEventModel.UsgsData usgsData) {
        String primaryUrl = QuakeRepository.buildMapImageUrl(event.getId());
        String fallbackUrl = visual != null && !TextUtils.isEmpty(visual.getMapImageUrl())
                ? visual.getMapImageUrl()
                : (usgsData != null ? usgsData.getVisualMapImageUrl() : null);

        if (!TextUtils.isEmpty(primaryUrl)) {
            loadMapImage(primaryUrl, fallbackUrl);
        } else if (!TextUtils.isEmpty(fallbackUrl)) {
            loadMapImage(fallbackUrl, null);
        } else {
            progressQuakeMap.setVisibility(View.GONE);
            tvQuakeMapError.setVisibility(View.VISIBLE);
        }
    }

    private void renderHeroSection(@NonNull QuakeEventModel event,
                                   @Nullable QuakeEventModel.Magnitude mag,
                                   @Nullable QuakeEventModel.Location loc,
                                   @Nullable QuakeEventModel.Timing timing,
                                   @NonNull String place) {
        double magVal = mag != null ? mag.getValue() : 0.0;
        tvHeroMagnitude.setText(String.format(Locale.getDefault(), "%.1f", magVal));

        String magType = mag != null && !TextUtils.isEmpty(mag.getType()) ? mag.getType().trim() : "M";
        tvHeroMagType.setText(magType);

        int magPillBg;
        int magPillFg;
        if (magVal >= 6.0) {
            magPillBg = Color.parseColor("#FEE2E2");
            magPillFg = Color.parseColor("#991B1B");
        } else {
            magPillBg = ContextCompat.getColor(requireContext(), R.color.background);
            magPillFg = ContextCompat.getColor(requireContext(), R.color.on_surface_variant);
        }
        tvHeroMagnitude.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));

        String category = mag != null && !TextUtils.isEmpty(mag.getCategory())
                ? capitalizeWords(mag.getCategory())
                : classifyMagnitudeCategory(magVal);
        tvHeroCategory.setText(category);
        tvHeroCategory.setBackgroundTintList(ColorStateList.valueOf(magPillBg));
        tvHeroCategory.setTextColor(magPillFg);

        tvHeroPlace.setText(place);

        List<String> timingParts = new ArrayList<>();
        String formattedLocal = formatIsoTimestamp(timing != null ? timing.getLocalMy() : null);
        if (!TextUtils.isEmpty(formattedLocal)) {
            timingParts.add(formattedLocal + " MYT");
        }
        if (timing != null && !TextUtils.isEmpty(timing.getTimeAgo())) {
            timingParts.add(timing.getTimeAgo().trim());
        }
        if (timingParts.isEmpty()) {
            tvHeroTiming.setVisibility(View.GONE);
        } else {
            tvHeroTiming.setText(TextUtils.join(" - ", timingParts));
            tvHeroTiming.setVisibility(View.VISIBLE);
        }

        boolean hasStatus = !TextUtils.isEmpty(event.getStatus());
        if (hasStatus) {
            tvHeroStatus.setText(capitalizeWords(event.getStatus()));
            tvHeroStatus.setVisibility(View.VISIBLE);
        } else {
            tvHeroStatus.setVisibility(View.GONE);
        }

        String regionScope = loc != null ? loc.getRegionScope() : null;
        boolean hasScope = !TextUtils.isEmpty(regionScope);
        if (hasScope) {
            tvHeroScope.setText(capitalizeWords(regionScope));
            tvHeroScope.setVisibility(View.VISIBLE);
        } else {
            tvHeroScope.setVisibility(View.GONE);
        }
        layoutHeroPills.setVisibility(hasStatus || hasScope ? View.VISIBLE : View.GONE);

        renderSourceChips(event.getSources());
    }

    private void renderSourceChips(@NonNull List<QuakeSource> sources) {
        chipGroupQuakeSources.removeAllViews();

        Map<String, QuakeSource> uniqueSources = new LinkedHashMap<>();
        for (QuakeSource source : sources) {
            if (source == null || TextUtils.isEmpty(source.getName())) continue;
            String key = source.getName().trim().toLowerCase(Locale.US);
            QuakeSource existing = uniqueSources.get(key);
            if (existing == null || (TextUtils.isEmpty(existing.getUrl()) && !TextUtils.isEmpty(source.getUrl()))) {
                uniqueSources.put(key, source);
            }
        }

        if (uniqueSources.isEmpty()) {
            chipGroupQuakeSources.setVisibility(View.GONE);
            return;
        }

        chipGroupQuakeSources.setVisibility(View.VISIBLE);
        Typeface semiBold = ResourcesCompat.getFont(requireContext(), R.font.jakarta_sans_semi_bold);
        int chipBg = ContextCompat.getColor(requireContext(), R.color.background);
        int chipStroke = ContextCompat.getColor(requireContext(), R.color.outline_variant);
        int linkedFg = ContextCompat.getColor(requireContext(), R.color.on_surface);
        int neutralFg = ContextCompat.getColor(requireContext(), R.color.on_surface_variant);

        for (QuakeSource source : uniqueSources.values()) {
            boolean hasUrl = !TextUtils.isEmpty(source.getUrl());
            Chip chip = new Chip(requireContext());
            chip.setText(source.getName().trim());
            chip.setCheckable(false);
            chip.setEnsureMinTouchTargetSize(false);
            chip.setChipMinHeight(dp(28));
            chip.setChipStrokeWidth(dp(1));
            chip.setChipStrokeColor(ColorStateList.valueOf(chipStroke));
            chip.setChipCornerRadius(dp(14));
            chip.setChipBackgroundColor(ColorStateList.valueOf(chipBg));
            chip.setTextColor(hasUrl ? linkedFg : neutralFg);
            chip.setTextSize(11.5f);
            if (semiBold != null) {
                chip.setTypeface(semiBold);
            }
            if (hasUrl) {
                chip.setClickable(true);
                chip.setOnClickListener(v -> openUrl(source.getUrl()));
            } else {
                chip.setClickable(false);
            }
            chipGroupQuakeSources.addView(chip);
        }
    }

    private void renderStatStrip(@NonNull QuakeEventModel event,
                                 @Nullable QuakeEventModel.Coordinates coords,
                                 @Nullable QuakeEventModel.MalaysiaContext myCtx,
                                 @Nullable QuakeEventModel.UsgsData usgsData) {
        // depth
        if (coords != null) {
            double depthKm = coords.getDepthKm();
            tvStatDepth.setText(String.format(Locale.getDefault(), "%.1f km", depthKm));
            tvStatDepthClass.setText(classifyDepth(depthKm));
            tvStatDepthClass.setVisibility(View.VISIBLE);
        } else {
            tvStatDepth.setText("—");
            tvStatDepthClass.setVisibility(View.GONE);
        }

        // dist
        if (myCtx != null && myCtx.getDistanceKm() > 0) {
            tvStatDistance.setText(String.format(Locale.getDefault(), "%,d km",
                    Math.round(myCtx.getDistanceKm())));
            if (!TextUtils.isEmpty(myCtx.getDirection())) {
                tvStatDistanceDir.setText(myCtx.getDirection().trim());
                tvStatDistanceDir.setVisibility(View.VISIBLE);
            } else {
                tvStatDistanceDir.setVisibility(View.GONE);
            }
        } else {
            tvStatDistance.setText("—");
            tvStatDistanceDir.setVisibility(View.GONE);
        }

        // felt: felt/not felt/unconfirmed
        Integer dyfiCount = (usgsData != null && usgsData.getMetrics() != null)
                ? usgsData.getMetrics().getFeltReports()
                : null;
        if (dyfiCount != null && dyfiCount > 0) {
            tvStatFelt.setText(dyfiCount + (dyfiCount == 1 ? " report" : " reports"));
            tvStatFelt.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
            tvStatFeltSub.setText("USGS DYFI");
            tvStatFeltSub.setVisibility(View.VISIBLE);
        } else if (event.isFelt()) {
            tvStatFelt.setText("Felt");
            tvStatFelt.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
            tvStatFeltSub.setText("Tremors reported");
            tvStatFeltSub.setVisibility(View.VISIBLE);
        } else if (Boolean.FALSE.equals(event.getIsFelt())) {
            tvStatFelt.setText("Not felt");
            tvStatFelt.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
            tvStatFeltSub.setVisibility(View.GONE);
        } else {
            tvStatFelt.setText("Unconfirmed");
            tvStatFelt.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface_variant));
            tvStatFeltSub.setVisibility(View.GONE);
        }
    }

    private void renderMetadataFooter(@NonNull QuakeEventModel event,
                                      @Nullable QuakeEventModel.Coordinates coords,
                                      @Nullable QuakeEventModel.MalaysiaContext myCtx,
                                      @Nullable QuakeEventModel.Timing timing,
                                      @NonNull String place) {
        boolean anyVisible = false;

        String refPoint = myCtx != null ? myCtx.getNearestReferencePoint() : null;
        if (!TextUtils.isEmpty(refPoint)) {
            layoutMetaRefPoint.setVisibility(View.VISIBLE);
            tvMetaRefPoint.setText(refPoint.trim());
            anyVisible = true;
        } else {
            layoutMetaRefPoint.setVisibility(View.GONE);
        }

        boolean hasValidCoords = coords != null
                && (coords.getLatitude() != 0.0 || coords.getLongitude() != 0.0);
        if (coords != null) {
            layoutMetaCoords.setVisibility(View.VISIBLE);
            tvMetaCoords.setText(String.format(Locale.US, "%.4f, %.4f",
                    coords.getLatitude(), coords.getLongitude()));
            anyVisible = true;
        } else {
            layoutMetaCoords.setVisibility(View.GONE);
        }

        String utcRaw = timing != null ? timing.getUtc() : null;
        String utcFormatted = formatIsoTimestamp(utcRaw);
        if (!TextUtils.isEmpty(utcFormatted)) {
            layoutMetaUtc.setVisibility(View.VISIBLE);
            tvMetaUtc.setText(utcFormatted + " UTC");
            anyVisible = true;
        } else if (!TextUtils.isEmpty(utcRaw)) {
            layoutMetaUtc.setVisibility(View.VISIBLE);
            tvMetaUtc.setText(utcRaw);
            anyVisible = true;
        } else {
            layoutMetaUtc.setVisibility(View.GONE);
        }

        if (hasValidCoords) {
            btnQuakeOpenMaps.setVisibility(View.VISIBLE);
            btnQuakeOpenMaps.setOnClickListener(v ->
                    openCoordinatesInMaps(coords.getLatitude(), coords.getLongitude(), place));
            anyVisible = true;
        } else {
            btnQuakeOpenMaps.setVisibility(View.GONE);
        }

        dividerHeroFooter.setVisibility(anyVisible ? View.VISIBLE : View.GONE);
    }

    private void renderMetMalaysiaCard(@NonNull QuakeEventModel event,
                                       @Nullable QuakeEventModel.MalaysiaContext myCtx) {
        if (!event.hasMetMalaysiaData()) {
            cardMetMalaysiaData.setVisibility(View.GONE);
            return;
        }
        QuakeEventModel.MetMalaysiaData met = event.getMetMalaysiaData();
        if (met == null) {
            cardMetMalaysiaData.setVisibility(View.GONE);
            return;
        }
        cardMetMalaysiaData.setVisibility(View.VISIBLE);

        if (!TextUtils.isEmpty(met.getStatusBm())) {
            tvMetStatusBm.setText(capitalizeWords(met.getStatusBm()));
            tvMetStatusBm.setVisibility(View.VISIBLE);
        } else {
            tvMetStatusBm.setVisibility(View.GONE);
        }

        bindBilingualRow(
                layoutMetLocal,
                tvMetLocalPrimary,
                tvMetLocalBm,
                met.getDistanceRestEn(),
                met.getDistanceRestBm());

        String masEn = met.getDistanceMasEn();
        String masBm = met.getDistanceMasBm();
        boolean enDuplicatesCard1 = isMetDistanceRedundantWithContext(masEn, myCtx);
        if (enDuplicatesCard1) {
            bindBilingualRow(
                    layoutMetMalaysiaRef,
                    tvMetMalaysiaRefPrimary,
                    tvMetMalaysiaRefBm,
                    isDistinctText(masBm, masEn) ? masBm : null,
                    null);
        } else {
            bindBilingualRow(
                    layoutMetMalaysiaRef,
                    tvMetMalaysiaRefPrimary,
                    tvMetMalaysiaRefBm,
                    masEn,
                    masBm);
        }

        String metPortalUrl = resolveSourceUrl(event.getSources(), "MetMalaysia", "https://www.met.gov.my/");
        btnOpenMetMalaysia.setOnClickListener(v -> openUrl(metPortalUrl));
    }

    private static void bindBilingualRow(@NonNull View row,
                                         @NonNull TextView primaryView,
                                         @NonNull TextView sublineView,
                                         @Nullable String primaryText,
                                         @Nullable String secondaryText) {
        String cleanPrimary = !TextUtils.isEmpty(primaryText) ? primaryText.trim() : null;
        String cleanSecondary = !TextUtils.isEmpty(secondaryText) ? secondaryText.trim() : null;
        if (cleanPrimary != null) {
            row.setVisibility(View.VISIBLE);
            primaryView.setText(cleanPrimary);
            if (isDistinctText(cleanSecondary, cleanPrimary)) {
                sublineView.setText(cleanSecondary);
                sublineView.setVisibility(View.VISIBLE);
            } else {
                sublineView.setVisibility(View.GONE);
            }
        } else if (cleanSecondary != null) {
            row.setVisibility(View.VISIBLE);
            primaryView.setText(cleanSecondary);
            sublineView.setVisibility(View.GONE);
        } else {
            row.setVisibility(View.GONE);
        }
    }

    private static boolean isMetDistanceRedundantWithContext(@Nullable String masEn, @Nullable QuakeEventModel.MalaysiaContext myCtx) {
        if (TextUtils.isEmpty(masEn) || myCtx == null) return false;
        String refPoint = myCtx.getNearestReferencePoint();
        if (TextUtils.isEmpty(refPoint)) return false;

        String normMas = normalizeComparisonText(masEn);
        String normRef = normalizeComparisonText(refPoint);
        if (normRef.isEmpty()) return false;

        boolean refMatches = normMas.contains(normRef);
        if (!refMatches) {
            int commaIdx = refPoint.indexOf(',');
            if (commaIdx > 0) {
                String locality = normalizeComparisonText(refPoint.substring(0, commaIdx));
                refMatches = !locality.isEmpty() && normMas.contains(locality);
            }
        }
        if (!refMatches) return false;

        if (myCtx.getDistanceKm() <= 0) return true;
        Integer parsedKm = parseLeadingKm(masEn);
        return parsedKm != null && Math.abs(parsedKm - Math.round(myCtx.getDistanceKm())) <= 2;
    }

    @NonNull
    private static String normalizeComparisonText(@NonNull String raw) {
        return raw.toLowerCase(Locale.US)
                .replaceAll("[^a-z0-9]+", " ")
                .trim();
    }

    @Nullable
    private static Integer parseLeadingKm(@NonNull String raw) {
        StringBuilder digits = new StringBuilder();
        boolean started = false;
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (Character.isDigit(ch)) {
                digits.append(ch);
                started = true;
            } else if (ch == ',' && started) {
                continue;
            } else if (started) {
                break;
            }
        }
        if (digits.length() == 0) return null;
        try {
            return Integer.parseInt(digits.toString());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private void renderUsgsCard(@NonNull QuakeEventModel event, @Nullable QuakeEventModel.Visual visual) {
        if (!event.hasUsgsData()) {
            cardUsgsData.setVisibility(View.GONE);
            return;
        }
        QuakeEventModel.UsgsData usgs = event.getUsgsData();
        if (usgs == null) {
            cardUsgsData.setVisibility(View.GONE);
            return;
        }

        QuakeEventModel.UsgsMetrics metrics = usgs.getMetrics();

        // da grid
        List<MetricItem> items = new ArrayList<>();
        if (metrics != null) {
            if (metrics.getSignificance() != null) {
                items.add(new MetricItem("Significance", String.valueOf(metrics.getSignificance())));
            }
            if (metrics.getMmi() != null) {
                items.add(new MetricItem("MMI Intensity", formatIntensity(metrics.getMmi())));
            }
            if (metrics.getCdi() != null) {
                items.add(new MetricItem("Community CDI", formatIntensity(metrics.getCdi())));
            }
            if (metrics.getNst() != null) {
                items.add(new MetricItem("Stations (NST)", String.valueOf(metrics.getNst())));
            }
            if (metrics.getGap() != null) {
                items.add(new MetricItem("Azimuthal gap",
                        String.format(Locale.US, "%.0f°", metrics.getGap())));
            }
            if (metrics.getRms() != null) {
                items.add(new MetricItem("Residual (RMS)",
                        String.format(Locale.US, "%.2f s", metrics.getRms())));
            }
        }
        renderUsgsMetricsGrid(items);

        String eventPageUrl = usgs.getEventPageUrl();
        boolean hasEventUrl = !TextUtils.isEmpty(eventPageUrl);
        if (hasEventUrl) {
            btnOpenUsgsEvent.setVisibility(View.VISIBLE);
            btnOpenUsgsEvent.setOnClickListener(v -> openUrl(eventPageUrl));
        } else {
            btnOpenUsgsEvent.setVisibility(View.GONE);
        }

        String interactiveMapUrl = !TextUtils.isEmpty(usgs.getInteractiveMapUrl())
                ? usgs.getInteractiveMapUrl()
                : (visual != null ? visual.getInteractiveMapUrl() : null);
        boolean hasMapUrl = !TextUtils.isEmpty(interactiveMapUrl);
        if (hasMapUrl) {
            btnOpenUsgsMap.setVisibility(View.VISIBLE);
            btnOpenUsgsMap.setOnClickListener(v -> openUrl(interactiveMapUrl));
            LinearLayout.LayoutParams mapBtnLp = (LinearLayout.LayoutParams) btnOpenUsgsMap.getLayoutParams();
            mapBtnLp.topMargin = hasEventUrl ? dp(8) : 0;
            btnOpenUsgsMap.setLayoutParams(mapBtnLp);
        } else {
            btnOpenUsgsMap.setVisibility(View.GONE);
        }

        boolean hasActions = hasEventUrl || hasMapUrl;
        layoutUsgsActions.setVisibility(hasActions ? View.VISIBLE : View.GONE);

        cardUsgsData.setVisibility((!items.isEmpty() || hasActions) ? View.VISIBLE : View.GONE);
    }

    private void renderUsgsMetricsGrid(@NonNull List<MetricItem> items) {
        layoutUsgsMetrics.removeAllViews();
        if (items.isEmpty()) {
            layoutUsgsMetrics.setVisibility(View.GONE);
            return;
        }
        layoutUsgsMetrics.setVisibility(View.VISIBLE);

        Typeface regular = ResourcesCompat.getFont(requireContext(), R.font.jakartasans_regular);
        Typeface semiBold = ResourcesCompat.getFont(requireContext(), R.font.jakarta_sans_semi_bold);
        int labelColor = Color.parseColor("#64748B");
        int valueColor = ContextCompat.getColor(requireContext(), R.color.on_surface);
        int dividerColor = Color.parseColor("#E2E8F0");
        int rowDividerColor = Color.parseColor("#F1F5F9");

        for (int i = 0; i < items.size(); i += 2) {
            if (i > 0) {
                View hDivider = new View(requireContext());
                LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
                divLp.topMargin = dp(10);
                divLp.bottomMargin = dp(10);
                hDivider.setLayoutParams(divLp);
                hDivider.setBackgroundColor(rowDividerColor);
                layoutUsgsMetrics.addView(hDivider);
            }

            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBaselineAligned(false);
            row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            MetricItem left = items.get(i);
            boolean hasRight = (i + 1) < items.size();

            row.addView(buildMetricCell(left, 0, hasRight ? dp(10) : 0, regular, semiBold, labelColor, valueColor));

            if (hasRight) {
                View vDivider = new View(requireContext());
                vDivider.setLayoutParams(new LinearLayout.LayoutParams(dp(1), ViewGroup.LayoutParams.MATCH_PARENT));
                vDivider.setBackgroundColor(dividerColor);
                row.addView(vDivider);

                MetricItem right = items.get(i + 1);
                row.addView(buildMetricCell(right, dp(12), 0, regular, semiBold, labelColor, valueColor));
            }

            layoutUsgsMetrics.addView(row);
        }
    }

    @NonNull
    private LinearLayout buildMetricCell(@NonNull MetricItem item,
                                         int padStartPx,
                                         int padEndPx,
                                         @Nullable Typeface labelFont,
                                         @Nullable Typeface valueFont,
                                         int labelColor,
                                         int valueColor) {
        LinearLayout cell = new LinearLayout(requireContext());
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        cell.setPaddingRelative(padStartPx, 0, padEndPx, 0);

        TextView tvLabel = new TextView(requireContext());
        tvLabel.setText(item.label);
        tvLabel.setTextSize(11.5f);
        tvLabel.setTextColor(labelColor);
        if (labelFont != null) tvLabel.setTypeface(labelFont);
        cell.addView(tvLabel);

        TextView tvValue = new TextView(requireContext());
        LinearLayout.LayoutParams valLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        valLp.topMargin = dp(2);
        tvValue.setLayoutParams(valLp);
        tvValue.setText(item.value);
        tvValue.setTextSize(14f);
        tvValue.setTextColor(valueColor);
        if (valueFont != null) tvValue.setTypeface(valueFont);
        cell.addView(tvValue);

        return cell;
    }

    private void loadMapImage(@NonNull String url, @Nullable String fallbackUrl) {
        if (url.equals(loadedMapUrl) && loadedMapBitmap != null && !loadedMapBitmap.isRecycled()) {
            ivQuakeMap.setImageBitmap(loadedMapBitmap);
            progressQuakeMap.setVisibility(View.GONE);
            tvQuakeMapError.setVisibility(View.GONE);
            return;
        }
        if (url.equals(loadedMapUrl) && activeMapCall != null && !activeMapCall.isCanceled()) {
            return;
        }

        if (activeMapCall != null) {
            activeMapCall.cancel();
            activeMapCall = null;
        }
        loadedMapUrl = url;
        loadedMapBitmap = null;
        ivQuakeMap.setImageDrawable(null);
        tvQuakeMapError.setVisibility(View.GONE);
        progressQuakeMap.setVisibility(View.VISIBLE);

        Request request = new Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0")
                .build();
        final Call call = httpClient.newCall(request);
        activeMapCall = call;
        call.enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call c, @NonNull IOException e) {
                if (c.isCanceled()) return;
                mainHandler.post(() -> {
                    if (activeMapCall == c) activeMapCall = null;
                    if (!isAdded() || progressQuakeMap == null) return;
                    if (!TextUtils.isEmpty(fallbackUrl) && !fallbackUrl.equals(url)) {
                        loadMapImage(fallbackUrl, null);
                    } else {
                        loadedMapUrl = null;
                        progressQuakeMap.setVisibility(View.GONE);
                        tvQuakeMapError.setVisibility(View.VISIBLE);
                    }
                });
            }

            @Override
            public void onResponse(@NonNull Call c, @NonNull Response response) {
                Bitmap decoded = null;
                try (ResponseBody body = response.body()) {
                    if (response.isSuccessful() && body != null) {
                        byte[] bytes = body.bytes();
                        decoded = decodeSampledBitmap(bytes, 1400);
                    }
                } catch (Exception ignored) {
                }

                final Bitmap result = decoded;
                mainHandler.post(() -> {
                    if (activeMapCall == c) activeMapCall = null;
                    if (!isAdded() || ivQuakeMap == null) return;
                    if (result != null) {
                        loadedMapBitmap = result;
                        progressQuakeMap.setVisibility(View.GONE);
                        tvQuakeMapError.setVisibility(View.GONE);
                        ivQuakeMap.setImageBitmap(result);
                    } else if (!TextUtils.isEmpty(fallbackUrl) && !fallbackUrl.equals(url)) {
                        loadMapImage(fallbackUrl, null);
                    } else {
                        loadedMapUrl = null;
                        progressQuakeMap.setVisibility(View.GONE);
                        tvQuakeMapError.setVisibility(View.VISIBLE);
                    }
                });
            }
        });
    }

    @Nullable
    private static Bitmap decodeSampledBitmap(@NonNull byte[] bytes, int maxEdgePx) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        int largest = Math.max(bounds.outWidth, bounds.outHeight);
        int sampleSize = 1;
        while (largest / sampleSize > maxEdgePx) {
            sampleSize *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sampleSize;
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
    }

    private void showFullMapDialog() {
        if (!isAdded() || loadedMapBitmap == null || loadedMapBitmap.isRecycled()) {
            Toast.makeText(requireContext(), "Map image is still loading or unavailable.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (activeMapDialog != null && activeMapDialog.isShowing()) {
            activeMapDialog.dismiss();
        }
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        activeMapDialog = dialog;
        dialog.setOnDismissListener(d -> {
            if (activeMapDialog == dialog) {
                activeMapDialog = null;
            }
        });
        Typeface bold = ResourcesCompat.getFont(requireContext(), R.font.jakartasans_bold);
        Typeface semiBold = ResourcesCompat.getFont(requireContext(), R.font.jakarta_sans_semi_bold);
        Typeface regular = ResourcesCompat.getFont(requireContext(), R.font.jakartasans_regular);

        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundResource(R.drawable.bg_dialog_rounded);
        root.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.surface)));
        root.setPadding(dp(20), dp(12), dp(20), dp(24));

        View handle = new View(requireContext());
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(dp(36), dp(4));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.bottomMargin = dp(14);
        handle.setLayoutParams(handleLp);
        handle.setBackgroundResource(R.drawable.bg_drag_handle);
        root.addView(handle);

        LinearLayout header = new LinearLayout(requireContext());
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout titleCol = new LinearLayout(requireContext());
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(requireContext());
        tvTitle.setText("Epicenter Map");
        tvTitle.setTextSize(18f);
        tvTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
        if (bold != null) tvTitle.setTypeface(bold);
        titleCol.addView(tvTitle);

        String subtitleText = !TextUtils.isEmpty(currentPlaceLabel)
                ? currentPlaceLabel
                : currentCoordsLabel;
        if (!TextUtils.isEmpty(subtitleText)) {
            TextView tvSub = new TextView(requireContext());
            tvSub.setText(subtitleText);
            tvSub.setTextSize(12.5f);
            tvSub.setMaxLines(1);
            tvSub.setEllipsize(TextUtils.TruncateAt.END);
            tvSub.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface_variant));
            if (regular != null) tvSub.setTypeface(regular);
            titleCol.addView(tvSub);
        }
        header.addView(titleCol);

        ImageView btnClose = new ImageView(requireContext());
        btnClose.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        btnClose.setBackgroundResource(R.drawable.bg_icon_badge);
        btnClose.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.background)));
        btnClose.setPadding(dp(9), dp(9), dp(9), dp(9));
        btnClose.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        btnClose.setImageResource(R.drawable.ic_close);
        btnClose.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.on_surface)));
        btnClose.setContentDescription("Close map preview");
        btnClose.setClickable(true);
        btnClose.setFocusable(true);
        btnClose.setOnClickListener(v -> dialog.dismiss());
        header.addView(btnClose);
        root.addView(header);

        // map container card
        MaterialCardView mapCard = new MaterialCardView(requireContext());
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(360));
        cardLp.topMargin = dp(14);
        mapCard.setLayoutParams(cardLp);
        mapCard.setCardBackgroundColor(Color.parseColor("#0F172A"));
        mapCard.setRadius(dp(18));
        mapCard.setCardElevation(0f);
        mapCard.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.outline_variant));
        mapCard.setStrokeWidth(dp(1));

        ImageView ivExpanded = new ImageView(requireContext());
        ivExpanded.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        ivExpanded.setScaleType(ImageView.ScaleType.FIT_CENTER);
        ivExpanded.setContentDescription("Expanded earthquake epicenter map");
        ivExpanded.setImageBitmap(loadedMapBitmap);
        mapCard.addView(ivExpanded);
        root.addView(mapCard);

        MaterialButton btnDone = new MaterialButton(requireContext());
        LinearLayout.LayoutParams doneLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        doneLp.topMargin = dp(16);
        btnDone.setLayoutParams(doneLp);
        btnDone.setInsetTop(0);
        btnDone.setInsetBottom(0);
        btnDone.setCornerRadius(dp(24));
        btnDone.setElevation(0f);
        btnDone.setAllCaps(false);
        btnDone.setLetterSpacing(0f);
        btnDone.setText("Done");
        btnDone.setTextSize(14.5f);
        btnDone.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_primary));
        btnDone.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.primary)));
        if (semiBold != null) btnDone.setTypeface(semiBold);
        btnDone.setOnClickListener(v -> dialog.dismiss());
        root.addView(btnDone);

        dialog.setContentView(root);
        dialog.show();
    }


    @NonNull
    private static String resolveDisplayPlace(@NonNull QuakeEventModel event, @Nullable QuakeEventModel.Location loc) {
        String place = loc != null && !TextUtils.isEmpty(loc.getPlace())
                ? loc.getPlace().trim()
                : (!TextUtils.isEmpty(event.getTitle()) ? event.getTitle().trim() : "Earthquake Event");
        String country = loc != null && !TextUtils.isEmpty(loc.getCountry())
                ? loc.getCountry().trim()
                : null;
        if (country != null && !place.toLowerCase(Locale.US).contains(country.toLowerCase(Locale.US))) {
            return place + ", " + country;
        }
        return place;
    }

    private static boolean isDistinctText(@Nullable String candidate, @Nullable String baseline) {
        if (TextUtils.isEmpty(candidate)) return false;
        if (TextUtils.isEmpty(baseline)) return true;
        return !candidate.trim().equalsIgnoreCase(baseline.trim());
    }

    @NonNull
    private static String resolveSourceUrl(@NonNull List<QuakeSource> sources,
                                           @NonNull String targetName,
                                           @NonNull String fallbackUrl) {
        for (QuakeSource source : sources) {
            if (source != null && targetName.equalsIgnoreCase(source.getName())
                    && !TextUtils.isEmpty(source.getUrl())) {
                return source.getUrl();
            }
        }
        return fallbackUrl;
    }

    @NonNull
    private static String formatIntensity(@NonNull Double value) {
        int rounded = (int) Math.round(value);
        if (rounded >= 1 && rounded < ROMAN_MMI.length) {
            return String.format(Locale.US, "%.1f (%s)", value, ROMAN_MMI[rounded]);
        }
        return String.format(Locale.US, "%.1f", value);
    }

    @NonNull
    private static String classifyDepth(double depthKm) {
        if (depthKm < 70.0) return "Shallow";
        if (depthKm <= 300.0) return "Intermediate";
        return "Deep";
    }

    @NonNull
    private static String classifyMagnitudeCategory(double mag) {
        if (mag >= 7.0) return "Major";
        if (mag >= 6.0) return "Strong";
        if (mag >= 5.0) return "Moderate";
        if (mag >= 4.0) return "Light";
        return "Minor";
    }

    @Nullable
    private static String formatIsoTimestamp(@Nullable String iso) {
        if (TextUtils.isEmpty(iso)) return null;
        try {
            OffsetDateTime odt = OffsetDateTime.parse(iso.trim());
            return odt.format(DISPLAY_TIME_FORMAT);
        } catch (Exception ignored) {
            try {
                Instant instant = Instant.parse(iso.trim());
                return instant.atZone(ZoneId.of("UTC")).format(DISPLAY_TIME_FORMAT);
            } catch (Exception ignoredAgain) {
                return null;
            }
        }
    }

    @NonNull
    private static String capitalizeWords(@NonNull String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return "";
        String[] parts = trimmed.split("\\s+");
        StringBuilder sb = new StringBuilder(trimmed.length());
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (part.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(part.substring(0, 1).toUpperCase(Locale.US));
            if (part.length() > 1) {
                sb.append(part.substring(1).toLowerCase(Locale.US));
            }
        }
        return sb.toString();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void openUrl(@NonNull String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(),"No browser app available to open link.", Toast.LENGTH_SHORT).show();
        }
    }

    private void openCoordinatesInMaps(double lat, double lng, @NonNull String label) {
        String uriStr = String.format(Locale.US, "geo:%.6f,%.6f?q=%.6f,%.6f(%s)",
                lat, lng, lat, lng, Uri.encode(label));
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr)));
        } catch (ActivityNotFoundException e) {
            String webUrl = String.format(Locale.US, "https://www.openstreetmap.org/?mlat=%.6f&mlon=%.6f#map=8/%.6f/%.6f", lat, lng, lat, lng);
            openUrl(webUrl);
        }
    }

    @Override
    public void onDestroyView() {
        if (activeMapDialog != null) {
            if (activeMapDialog.isShowing()) {
                activeMapDialog.dismiss();
            }
            activeMapDialog = null;
        }
        if (activeMapCall != null) {
            activeMapCall.cancel();
            activeMapCall = null;
        }
        mainHandler.removeCallbacksAndMessages(null);
        layoutTopControls = null;
        layoutQuakeDetailContent = null;
        swipeRefreshQuakeDetail = null;
        viewHeroTouchArea = null;
        ivQuakeMap = null;
        progressQuakeMap = null;
        tvQuakeMapError = null;
        tvQuakeDetailError = null;
        super.onDestroyView();
    }

    private static final class MetricItem {
        final String label;
        final String value;

        MetricItem(@NonNull String label, @NonNull String value) {
            this.label = label;
            this.value = value;
        }
    }

    private static final class ExpandIconDrawable extends Drawable {

        private final int sizePx;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        ExpandIconDrawable(int sizePx, int color) {
            this.sizePx = sizePx;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(color);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float w = b.width();
            float h = b.height();
            float scale = Math.min(w, h) / 24f;
            float ox = b.left + (w - 24f * scale) * 0.5f;
            float oy = b.top + (h - 24f * scale) * 0.5f;

            paint.setStrokeWidth(2.1f * scale);
            path.reset();

            // top right outward corner
            path.moveTo(ox + 14.5f * scale, oy + 4.5f * scale);
            path.lineTo(ox + 19.5f * scale, oy + 4.5f * scale);
            path.lineTo(ox + 19.5f * scale, oy + 9.5f * scale);
            path.moveTo(ox + 19.5f * scale, oy + 4.5f * scale);
            path.lineTo(ox + 13.5f * scale, oy + 10.5f * scale);

            path.moveTo(ox + 9.5f * scale, oy + 19.5f * scale);
            path.lineTo(ox + 4.5f * scale, oy + 19.5f * scale);
            path.lineTo(ox + 4.5f * scale, oy + 14.5f * scale);
            path.moveTo(ox + 4.5f * scale, oy + 19.5f * scale);
            path.lineTo(ox + 10.5f * scale, oy + 13.5f * scale);

            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public void setTint(int tintColor) {
            paint.setColor(tintColor);
            invalidateSelf();
        }

        @Override
        public void setTintList(@Nullable ColorStateList tint) {
            if (tint != null) {
                paint.setColor(tint.getColorForState(getState(), tint.getDefaultColor()));
                invalidateSelf();
            }
        }

        @Override
        public int getIntrinsicWidth() {
            return sizePx;
        }

        @Override
        public int getIntrinsicHeight() {
            return sizePx;
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
