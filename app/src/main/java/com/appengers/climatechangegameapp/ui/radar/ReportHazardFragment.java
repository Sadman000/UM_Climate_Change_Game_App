package com.appengers.climatechangegameapp.ui.radar;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Size;
import android.view.LayoutInflater;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.ConfirmActionCallback;
import com.appengers.climatechangegameapp.data.interfaces.LocationCallback;
import com.appengers.climatechangegameapp.data.interfaces.ReportSubmitCallback;
import com.appengers.climatechangegameapp.data.model.CoordinateModel;
import com.appengers.climatechangegameapp.data.enums.HazardType;
import com.appengers.climatechangegameapp.data.model.ReportData;
import com.appengers.climatechangegameapp.data.model.ReportLocalPrecheck;
import com.appengers.climatechangegameapp.data.model.ReportLocation;
import com.appengers.climatechangegameapp.data.model.ReportQuestionnaire;
import com.appengers.climatechangegameapp.data.repository.GeoRepository;
import com.appengers.climatechangegameapp.services.location.LocationService;
import com.appengers.climatechangegameapp.services.ml.FloodMlDetector;
import com.appengers.climatechangegameapp.ui.others.ConfirmBottomFragment;
import com.appengers.climatechangegameapp.utils.CrashlyticsManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class ReportHazardFragment extends Fragment {
    private static final String TAG = "ReportHazardFragment";
    private static final long FRAME_SCAN_INTERVAL_MS = 900L;
    private static final long MIN_RECORDING_MS = 5_000L;
    private static final long MAX_RECORDING_MS = 15_000L;

    // um bounding box
    private static final double UM_MIN_LAT = 3.108;
    private static final double UM_MAX_LAT = 3.136;
    private static final double UM_MIN_LNG = 101.640;
    private static final double UM_MAX_LNG = 101.668;

    private enum Step {
        PERMISSIONS,
        CAMERA,
        REVIEW
    }

    private RadarViewModel radarViewModel;
    private LocationService locationService;
    private final GeoRepository geoRepository = GeoRepository.getInstance();

    private Step currentStep = Step.PERMISSIONS;
    @Nullable
    private volatile HazardType selectedHazardType = null;
    private MaterialButton btnClose;
    private TextView tvStepSubtitle;

    // step 1 permissions
    private NestedScrollView layoutStepPermissions;
    private TextView tvPermCameraStatus;
    private TextView tvPermLocationStatus;
    private MaterialButton btnGrantPermissions;

    // camera stuff
    private LinearLayout layoutStepCamera;
    private ChipGroup chipGroupHazardType;
    private TextureView textureCameraPreview;
    private View cardMlStatus;
    private TextView tvMlStatus;
    private TextView tvMlSubstatus;
    private TextView tvRecordingTimer;
    private MaterialButton btnRecordVideo;

    // step 3 review
    private NestedScrollView nsvReportReview;
    private MaterialCardView cardCapturedFootage;
    private ImageView ivCapturedSnapshot;
    private FrameLayout ivPlayOverlay;
    private TextView tvReviewHazardLabel;
    private TextView tvVideoSummary;
    private MaterialButton btnRetakeVideo;
    private TextView tvUmBoundsBadge;
    private MaterialButton btnRefreshGps;
    private TextView tvReviewPlace;
    private TextView tvReviewCoords;
    private TextInputLayout tilLocationName;
    private TextInputEditText etLocationName;
    private LinearLayout layoutQuestionWaterDepth;
    private ChipGroup chipGroupWaterDepth;
    private ChipGroup chipGroupRoutePassable;
    private ChipGroup chipGroupSeverity;
    private TextInputLayout tilReportDescription;
    private TextInputEditText etReportDescription;
    private ProgressBar progressSubmitting;
    private MaterialButton btnCreateReport;

    // camera2 recorder essentials.
    @Nullable
    private CameraDevice cameraDevice;
    @Nullable
    private CameraCaptureSession captureSession;
    @Nullable
    private CaptureRequest.Builder previewRequestBuilder;
    @Nullable
    private HandlerThread cameraThread;
    @Nullable
    private Handler cameraHandler;
    @Nullable
    private String backCameraId;
    @Nullable
    private Size previewSize;
    @Nullable
    private Size videoSize;
    private int sensorOrientation = 90;
    @Nullable
    private MediaRecorder mediaRecorder;
    private boolean isRecording = false;
    private long recordingStartMs = 0L;
    @Nullable
    private File snapshotFile;
    @Nullable
    private File videoFile;
    private long recordedDurationMs = 0L;
    private double resolvedLat = 0.0;
    private double resolvedLng = 0.0;
    @Nullable
    private String resolvedPlaceLabel;
    private boolean resolvedWithinUmBounds = false;
    private boolean locationRetrieved = false;
    private boolean pendingRecordAfterGps = false;

    // for ml
    private boolean eligibleForLocalMl = false;
    private double deviceRamGb = 0.0;
    @Nullable
    private volatile FloodMlDetector mlDetector;
    @Nullable
    private FloodMlDetector.Result lastMlResult;
    private boolean floodConfirmedForSession = false;
    @Nullable
    private ExecutorService mlExecutor;
    private final AtomicBoolean isAnalyzingFrame = new AtomicBoolean(false);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final Runnable mlScanRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isAdded() || currentStep != Step.CAMERA || !eligibleForLocalMl || selectedHazardType != HazardType.FLASH_FLOOD) {
                return;
            }
            if (cameraDevice != null && textureCameraPreview.isAvailable() && isAnalyzingFrame.compareAndSet(false, true)) {
                ensureMlDetectorInitialized();
                final FloodMlDetector detector = mlDetector;
                final ExecutorService executor = mlExecutor;
                Bitmap frame = (detector != null && executor != null && !executor.isShutdown())
                        ? textureViewBitmapForMl()
                        : null;
                if (frame != null) {
                    executor.execute(() -> runMlInference(detector, frame));
                } else {
                    isAnalyzingFrame.set(false);
                }
            }
            if (currentStep == Step.CAMERA && eligibleForLocalMl && selectedHazardType == HazardType.FLASH_FLOOD) {
                mainHandler.postDelayed(this, FRAME_SCAN_INTERVAL_MS);
            }
        }
    };

    private final Runnable recordingTimerRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isAdded() || !isRecording) return;
            long elapsedMs = System.currentTimeMillis() - recordingStartMs;
            int seconds = Math.min(15, (int) (elapsedMs / 1000L));
            if (elapsedMs < MIN_RECORDING_MS) {
                int remainingMinSec = Math.max(1, (int) Math.ceil((MIN_RECORDING_MS - elapsedMs) / 1000.0));
                tvRecordingTimer.setText(String.format(Locale.getDefault(), "REC 00:%02d / 00:15 (min 5s)", seconds));
                btnRecordVideo.setEnabled(false);
                btnRecordVideo.setAlpha(0.65f);
                btnRecordVideo.setText(String.format(Locale.getDefault(), "Keep Recording (%ds)", remainingMinSec));
            } else {
                tvRecordingTimer.setText(String.format(Locale.getDefault(), "REC 00:%02d / 00:15", seconds));
                btnRecordVideo.setEnabled(true);
                btnRecordVideo.setAlpha(1.0f);
                btnRecordVideo.setText("Stop & Continue");
            }
            if (elapsedMs >= MAX_RECORDING_MS) {
                stopRecordingAndProceed();
            } else {
                mainHandler.postDelayed(this, 250L);
            }
        }
    };

    private final TextureView.SurfaceTextureListener surfaceTextureListener =
            new TextureView.SurfaceTextureListener() {
                @Override
                public void onSurfaceTextureAvailable(@NonNull SurfaceTexture surface, int width, int height) {
                    if (currentStep == Step.CAMERA) {
                        openBackCamera();
                    }
                }

                @Override
                public void onSurfaceTextureSizeChanged(@NonNull SurfaceTexture surface, int width, int height) {
                    configureTransform(width, height);
                }

                @Override
                public boolean onSurfaceTextureDestroyed(@NonNull SurfaceTexture surface) {
                    return true;
                }

                @Override
                public void onSurfaceTextureUpdated(@NonNull SurfaceTexture surface) {}
            };

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (!isAdded()) return;
                updatePermissionUi();
                if (hasAllRequiredPermissions()) {
                    enterCameraStep();
                } else {
                    boolean canAskCamera = shouldShowRequestPermissionRationale(Manifest.permission.CAMERA);
                    boolean canAskLocation = shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION);
                    if (!canAskCamera && !hasCameraPermission() || !canAskLocation && !hasLocationPermission()) {
                        btnGrantPermissions.setText("Open Settings");
                        btnGrantPermissions.setOnClickListener(v -> openAppSettings());
                    }
                }
            });

    private final ActivityResultLauncher<Intent> settingsLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (!isAdded()) return;
                updatePermissionUi();
                if (hasAllRequiredPermissions()) {
                    enterCameraStep();
                }
            });

    public ReportHazardFragment() {

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report_hazard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        radarViewModel = new ViewModelProvider(requireActivity()).get(RadarViewModel.class);
        locationService = new LocationService(requireContext());
        deviceRamGb = FloodMlDetector.getTotalRamGb(requireContext());
        eligibleForLocalMl = FloodMlDetector.isDeviceEligibleForLocalMl(requireContext());

        bindViews(view);
        applyWindowInsets(view);
        setupListeners();
        observeViewModel();

        if (hasAllRequiredPermissions()) {
            enterCameraStep();
        } else {
            showPermissionsStep();
        }
    }

    private void bindViews(@NonNull View view) {
        btnClose = view.findViewById(R.id.btn_close);
        tvStepSubtitle = view.findViewById(R.id.tv_step_subtitle);

        layoutStepPermissions = view.findViewById(R.id.layout_step_permissions);
        tvPermCameraStatus = view.findViewById(R.id.tv_perm_camera_status);
        tvPermLocationStatus = view.findViewById(R.id.tv_perm_location_status);
        btnGrantPermissions = view.findViewById(R.id.btn_grant_permissions);

        layoutStepCamera = view.findViewById(R.id.layout_step_camera);
        chipGroupHazardType = view.findViewById(R.id.chip_group_hazard_type);
        textureCameraPreview = view.findViewById(R.id.texture_camera_preview);
        cardMlStatus = view.findViewById(R.id.card_ml_status);
        tvMlStatus = view.findViewById(R.id.tv_ml_status);
        tvMlSubstatus = view.findViewById(R.id.tv_ml_substatus);
        tvRecordingTimer = view.findViewById(R.id.tv_recording_timer);
        btnRecordVideo = view.findViewById(R.id.btn_record_video);

        nsvReportReview = view.findViewById(R.id.nsv_report_review);
        cardCapturedFootage = view.findViewById(R.id.card_captured_footage);
        ivCapturedSnapshot = view.findViewById(R.id.iv_captured_snapshot);
        ivPlayOverlay = view.findViewById(R.id.iv_play_overlay);
        tvReviewHazardLabel = view.findViewById(R.id.tv_review_hazard_label);
        tvVideoSummary = view.findViewById(R.id.tv_video_summary);
        btnRetakeVideo = view.findViewById(R.id.btn_retake_video);
        tvUmBoundsBadge = view.findViewById(R.id.tv_um_bounds_badge);
        btnRefreshGps = view.findViewById(R.id.btn_refresh_gps);
        tvReviewPlace = view.findViewById(R.id.tv_review_place);
        tvReviewCoords = view.findViewById(R.id.tv_review_coords);
        tilLocationName = view.findViewById(R.id.til_location_name);
        etLocationName = view.findViewById(R.id.et_location_name);
        layoutQuestionWaterDepth = view.findViewById(R.id.layout_question_water_depth);
        chipGroupWaterDepth = view.findViewById(R.id.chip_group_water_depth);
        chipGroupRoutePassable = view.findViewById(R.id.chip_group_route_passable);
        chipGroupSeverity = view.findViewById(R.id.chip_group_severity);
        tilReportDescription = view.findViewById(R.id.til_report_description);
        etReportDescription = view.findViewById(R.id.et_report_description);
        progressSubmitting = view.findViewById(R.id.progress_submitting);
        btnCreateReport = view.findViewById(R.id.btn_create_report);
    }

    private void applyWindowInsets(@NonNull View rootView) {
        final int baseRootBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets navInsets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets imeInsets = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomInset = Math.max(navInsets.bottom, imeInsets.bottom);

            v.setPadding(
                    v.getPaddingLeft(),
                    v.getPaddingTop(),
                    v.getPaddingRight(),
                    baseRootBottom + bottomInset
            );

            if (imeInsets.bottom > 0 && currentStep == Step.REVIEW && nsvReportReview != null) {
                nsvReportReview.post(this::scrollFocusedFieldAboveKeyboard);
            }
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

    private void scrollFocusedFieldAboveKeyboard() {
        if (nsvReportReview == null || nsvReportReview.getChildCount() == 0) return;
        View targetLayout = null;
        if (etReportDescription != null && etReportDescription.hasFocus()) {
            targetLayout = tilReportDescription;
        } else if (etLocationName != null && etLocationName.hasFocus()) {
            targetLayout = tilLocationName;
        }
        if (targetLayout == null) return;

        View scrollRoot = nsvReportReview.getChildAt(0);
        int topInContent = targetLayout.getTop();
        View current = targetLayout;
        while (current.getParent() instanceof View && current.getParent() != scrollRoot) {
            current = (View) current.getParent();
            topInContent += current.getTop();
        }
        int offset = Math.round(12 * getResources().getDisplayMetrics().density);
        nsvReportReview.smoothScrollTo(0, Math.max(0, topInContent - offset));
    }

    private void setupListeners() {
        btnClose.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        btnGrantPermissions.setOnClickListener(v -> requestCameraAndLocationPermissions());

        chipGroupHazardType.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedHazardType = null;
                lastMlResult = null;
                floodConfirmedForSession = false;
                syncMlScanningState();
                updateCameraMlStateUi();
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chip_hazard_blocked) {
                selectedHazardType = HazardType.BLOCKED_ROUTE;
            } else if (id == R.id.chip_hazard_tree) {
                selectedHazardType = HazardType.FALLEN_TREE;
            } else {
                selectedHazardType = HazardType.FLASH_FLOOD;
            }
            lastMlResult = null;
            floodConfirmedForSession = false;
            syncMlScanningState();
            updateCameraMlStateUi();
        });

        btnRecordVideo.setOnClickListener(v -> {
            if (isRecording) {
                long elapsedMs = System.currentTimeMillis() - recordingStartMs;
                if (elapsedMs < MIN_RECORDING_MS) {
                    Toast.makeText(requireContext(),
                            "Record at least 5 seconds of footage!", Toast.LENGTH_SHORT).show();
                    return;
                }
                stopRecordingAndProceed();
            } else {
                if (selectedHazardType == null) {
                    Toast.makeText(requireContext(),
                            "Select a hazard type first!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!locationRetrieved) {
                    pendingRecordAfterGps = true;
                    Toast.makeText(requireContext(),
                            "Checking GPS location...", Toast.LENGTH_SHORT).show();
                    fetchCurrentLocationForReport();
                    return;
                }
                if (!resolvedWithinUmBounds) {
                    showOutsideUmBoundsBottomSheet();
                    return;
                }
                startRecordingClip();
            }
        });

        btnRetakeVideo.setOnClickListener(v -> {
            deleteFileQuietly(snapshotFile);
            deleteFileQuietly(videoFile);
            snapshotFile = null;
            videoFile = null;
            lastMlResult = null;
            floodConfirmedForSession = false;
            enterCameraStep();
        });

        cardCapturedFootage.setOnClickListener(v -> showFootagePreviewDialog());

        btnRefreshGps.setOnClickListener(v -> fetchCurrentLocationForReport());

        if (etReportDescription != null) {
            etReportDescription.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus && nsvReportReview != null) {
                    nsvReportReview.postDelayed(this::scrollFocusedFieldAboveKeyboard, 120L);
                }
            });
        }
        if (etLocationName != null) {
            etLocationName.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus && nsvReportReview != null) {
                    nsvReportReview.postDelayed(this::scrollFocusedFieldAboveKeyboard, 120L);
                }
            });
        }

        btnCreateReport.setOnClickListener(v -> submitHazardReport());
    }

    private void observeViewModel() {
        radarViewModel.isSubmittingReport().observe(getViewLifecycleOwner(), submitting -> {
            boolean busy = Boolean.TRUE.equals(submitting);
            if (progressSubmitting != null) {
                progressSubmitting.setVisibility(busy ? View.VISIBLE : View.GONE);
            }
            updateCreateButtonState();
            if (btnRetakeVideo != null) {
                btnRetakeVideo.setEnabled(!busy);
            }
        });
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasLocationPermission() {
        return locationService != null && locationService.hasLocationPermission();
    }

    private boolean hasAllRequiredPermissions() {
        return hasCameraPermission() && hasLocationPermission();
    }

    private void showPermissionsStep() {
        currentStep = Step.PERMISSIONS;
        tvStepSubtitle.setText("Step 1 of 3 - Permissions");
        layoutStepPermissions.setVisibility(View.VISIBLE);
        layoutStepCamera.setVisibility(View.GONE);
        nsvReportReview.setVisibility(View.GONE);
        updatePermissionUi();
    }

    private void updatePermissionUi() {
        boolean camOk = hasCameraPermission();
        boolean locOk = hasLocationPermission();

        bindPermissionBadge(tvPermCameraStatus, camOk);
        bindPermissionBadge(tvPermLocationStatus, locOk);

        btnGrantPermissions.setText("Grant Permissions");
        btnGrantPermissions.setOnClickListener(v -> requestCameraAndLocationPermissions());
    }

    private void bindPermissionBadge(@NonNull TextView badge, boolean granted) {
        int bgColor = ContextCompat.getColor(requireContext(),
                granted ? R.color.secondary_container : R.color.tertiary_container);
        int textColor = ContextCompat.getColor(requireContext(),
                granted ? R.color.on_secondary_container : R.color.on_tertiary_container);
        badge.setText(granted ? "Granted" : "Required");
        badge.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        badge.setTextColor(textColor);
    }

    private void requestCameraAndLocationPermissions() {
        List<String> missing = new ArrayList<>();
        if (!hasCameraPermission()) {
            missing.add(Manifest.permission.CAMERA);
        }
        if (!hasLocationPermission()) {
            missing.add(Manifest.permission.ACCESS_FINE_LOCATION);
            missing.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (missing.isEmpty()) {
            enterCameraStep();
        } else {
            permissionLauncher.launch(missing.toArray(new String[0]));
        }
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(Uri.fromParts("package", requireContext().getPackageName(), null));
        settingsLauncher.launch(intent);
    }

    private void enterCameraStep() {
        currentStep = Step.CAMERA;
        tvStepSubtitle.setText("Step 2 of 3 - Record");
        layoutStepPermissions.setVisibility(View.GONE);
        layoutStepCamera.setVisibility(View.VISIBLE);
        nsvReportReview.setVisibility(View.GONE);

        setHazardChipsEnabled(true);
        updateCameraMlStateUi();
        startCameraThread();
        textureCameraPreview.setSurfaceTextureListener(surfaceTextureListener);
        if (textureCameraPreview.isAvailable()) {
            openBackCamera();
        }

        fetchCurrentLocationForReport();
        syncMlScanningState();
    }

    private void ensureMlDetectorInitialized() {
        if (!eligibleForLocalMl || selectedHazardType != HazardType.FLASH_FLOOD || !isAdded()) {
            return;
        }
        if (mlExecutor == null || mlExecutor.isShutdown()) {
            mlExecutor = Executors.newSingleThreadExecutor();
        }
        if (mlDetector == null) {
            final FloodMlDetector detector = new FloodMlDetector(requireContext().getApplicationContext());
            mlDetector = detector;
            mlExecutor.execute(detector::warmUp);
        }
    }

    private void syncMlScanningState() {
        mainHandler.removeCallbacks(mlScanRunnable);
        if (currentStep == Step.CAMERA && selectedHazardType == HazardType.FLASH_FLOOD && eligibleForLocalMl) {
            ensureMlDetectorInitialized();
            mainHandler.postDelayed(mlScanRunnable, FRAME_SCAN_INTERVAL_MS);
        }
    }

    private void setHazardChipsEnabled(boolean enabled) {
        if (chipGroupHazardType == null) return;
        for (int i = 0; i < chipGroupHazardType.getChildCount(); i++) {
            chipGroupHazardType.getChildAt(i).setEnabled(enabled);
        }
    }

    private void updateCameraMlStateUi() {
        if (selectedHazardType == null) {
            if (cardMlStatus != null) {
                cardMlStatus.setVisibility(View.VISIBLE);
            }
            tvMlStatus.setText("Select a hazard type above to record!");
            tvMlSubstatus.setVisibility(View.GONE);
            if (!isRecording) {
                setRecordButtonEnabled(false, "Select Hazard Type");
            }
            return;
        }

        if (selectedHazardType != HazardType.FLASH_FLOOD) {
            if (cardMlStatus != null) {
                cardMlStatus.setVisibility(View.GONE);
            }
            if (!isRecording) {
                setRecordButtonEnabled(true, "Record " + selectedHazardType.getDisplayName());
            }
            return;
        }

        if (cardMlStatus != null) {
            cardMlStatus.setVisibility(View.VISIBLE);
        }
        tvMlSubstatus.setVisibility(View.VISIBLE);

        if (!eligibleForLocalMl) {
            tvMlStatus.setText("Server flood check enabled");
            tvMlSubstatus.setText("Record 5–15s clearly showing the flooded area.");
            if (!isRecording) {
                setRecordButtonEnabled(true, "Record Flood");
            }
            return;
        }

        if (floodConfirmedForSession && lastMlResult != null && lastMlResult.floodDetected) {
            tvMlStatus.setText("Floodwater detected");
            tvMlSubstatus.setText(lastMlResult.guidanceMessage);
        } else {
            tvMlStatus.setText("Scanning for floodwater...");
            tvMlSubstatus.setText(lastMlResult != null
                    ? lastMlResult.guidanceMessage
                    : "Aim the camera at the flooded road or area!");
        }

        if (!isRecording) {
            setRecordButtonEnabled(true, "Record Flood");
        }
    }

    private void setRecordButtonEnabled(boolean enabled, @NonNull String label) {
        btnRecordVideo.setEnabled(enabled);
        btnRecordVideo.setText(label);
        btnRecordVideo.setAlpha(enabled ? 1.0f : 0.55f);
        btnRecordVideo.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.primary)));
        btnRecordVideo.setIconResource(R.drawable.ic_videocam);
    }

    @Nullable
    private Bitmap textureViewBitmapForMl() {
        if (textureCameraPreview == null || !textureCameraPreview.isAvailable()) return null;
        return textureCameraPreview.getBitmap(512, 512);
    }

    private void runMlInference(@NonNull FloodMlDetector detector, @NonNull Bitmap frame) {
        try {
            if (selectedHazardType != HazardType.FLASH_FLOOD || mlDetector != detector) {
                return;
            }
            FloodMlDetector.Result result = detector.analyzeFrame(frame);
            mainHandler.post(() -> {
                if (!isAdded() || currentStep != Step.CAMERA || selectedHazardType != HazardType.FLASH_FLOOD) {
                    return;
                }
                lastMlResult = result;
                if (result.floodDetected) {
                    floodConfirmedForSession = true;
                }
                updateCameraMlStateUi();
            });
        } finally {
            frame.recycle();
            isAnalyzingFrame.set(false);
        }
    }

    private void startCameraThread() {
        if (cameraThread == null) {
            cameraThread = new HandlerThread("ReportHazardCameraThread");
            cameraThread.start();
            cameraHandler = new Handler(cameraThread.getLooper());
        }
    }

    private void stopCameraThread() {
        if (cameraThread != null) {
            cameraThread.quitSafely();
            try {
                cameraThread.join(500L);
            } catch (InterruptedException ignored) {}
            cameraThread = null;
            cameraHandler = null;
        }
    }

    @SuppressLint("MissingPermission")
    private void openBackCamera() {
        if (!hasCameraPermission() || getContext() == null || cameraDevice != null) return;

        CameraManager manager = (CameraManager) requireContext().getSystemService(Context.CAMERA_SERVICE);
        if (manager == null) return;

        try {
            for (String cameraId : manager.getCameraIdList()) {
                CameraCharacteristics chars = manager.getCameraCharacteristics(cameraId);
                Integer facing = chars.get(CameraCharacteristics.LENS_FACING);
                if (facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) {
                    backCameraId = cameraId;
                    Integer orientation = chars.get(CameraCharacteristics.SENSOR_ORIENTATION);
                    if (orientation != null) {
                        sensorOrientation = orientation;
                    }
                    StreamConfigurationMap map = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
                    if (map != null) {
                        videoSize = chooseVideoSize(map.getOutputSizes(MediaRecorder.class));
                        previewSize = choosePreviewSize(
                                map.getOutputSizes(SurfaceTexture.class),
                                Math.max(textureCameraPreview.getWidth(), 720),
                                Math.max(textureCameraPreview.getHeight(), 1280),
                                videoSize);
                    }
                    break;
                }
            }
            if (backCameraId == null && manager.getCameraIdList().length > 0) {
                backCameraId = manager.getCameraIdList()[0];
            }
            if (backCameraId == null) {
                Toast.makeText(requireContext(), "No camera found on device", Toast.LENGTH_SHORT).show();
                return;
            }

            configureTransform(textureCameraPreview.getWidth(), textureCameraPreview.getHeight());
            manager.openCamera(backCameraId, new CameraDevice.StateCallback() {
                @Override
                public void onOpened(@NonNull CameraDevice camera) {
                    cameraDevice = camera;
                    startPreviewSession();
                }

                @Override
                public void onDisconnected(@NonNull CameraDevice camera) {
                    camera.close();
                    cameraDevice = null;
                }

                @Override
                public void onError(@NonNull CameraDevice camera, int error) {
                    camera.close();
                    cameraDevice = null;
                    mainHandler.post(() -> {
                        if (isAdded()) {
                            Toast.makeText(requireContext(), "Unable to open camera (error " + error + ")", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }, cameraHandler);
        } catch (CameraAccessException e) {
            CrashlyticsManager.logException(TAG, "Camera access exception", e);
        }
    }

    private void startPreviewSession() {
        if (cameraDevice == null || !textureCameraPreview.isAvailable()) return;
        closeCaptureSession();

        try {
            SurfaceTexture texture = textureCameraPreview.getSurfaceTexture();
            if (texture == null) return;
            if (previewSize != null) {
                texture.setDefaultBufferSize(previewSize.getWidth(), previewSize.getHeight());
            }
            Surface previewSurface = new Surface(texture);
            previewRequestBuilder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
            previewRequestBuilder.addTarget(previewSurface);

            cameraDevice.createCaptureSession(
                    Collections.singletonList(previewSurface),
                    new CameraCaptureSession.StateCallback() {
                        @Override
                        public void onConfigured(@NonNull CameraCaptureSession session) {
                            if (cameraDevice == null) return;
                            captureSession = session;
                            try {
                                previewRequestBuilder.set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO);
                                session.setRepeatingRequest(previewRequestBuilder.build(), null, cameraHandler);
                            } catch (CameraAccessException e) {
                                CrashlyticsManager.logException(TAG, "Preview update failed", e);
                            }
                        }

                        @Override
                        public void onConfigureFailed(@NonNull CameraCaptureSession session) {}
                    },
                    cameraHandler
            );
        } catch (CameraAccessException e) {
            CrashlyticsManager.logException(TAG, "Failed creating preview session :c", e);
        }
    }

    @SuppressLint("ThreadConstraint")
    private void startRecordingClip() {
        if (cameraDevice == null || !textureCameraPreview.isAvailable() || isRecording) return;

        setHazardChipsEnabled(false);
        saveSnapshotFromPreview();

        try {
            closeCaptureSession();
            setupMediaRecorder();

            SurfaceTexture texture = textureCameraPreview.getSurfaceTexture();
            if (texture == null) {
                setHazardChipsEnabled(true);
                return;
            }
            if (previewSize != null) {
                texture.setDefaultBufferSize(previewSize.getWidth(), previewSize.getHeight());
            }

            Surface previewSurface = new Surface(texture);
            Surface recorderSurface = mediaRecorder.getSurface();

            previewRequestBuilder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_RECORD);
            previewRequestBuilder.addTarget(previewSurface);
            previewRequestBuilder.addTarget(recorderSurface);

            cameraDevice.createCaptureSession(
                    Arrays.asList(previewSurface, recorderSurface),
                    new CameraCaptureSession.StateCallback() {
                        @Override
                        public void onConfigured(@NonNull CameraCaptureSession session) {
                            if (cameraDevice == null) {
                                mainHandler.post(() -> setHazardChipsEnabled(true));
                                return;
                            }
                            captureSession = session;
                            try {
                                previewRequestBuilder.set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO);
                                session.setRepeatingRequest(previewRequestBuilder.build(), null, cameraHandler);

                                mainHandler.post(() -> beginMediaRecorderStart());
                            } catch (CameraAccessException e) {
                                CrashlyticsManager.logException(TAG, "Record session repeating failed", e);
                                mainHandler.post(() -> setHazardChipsEnabled(true));
                            }
                        }

                        @Override
                        public void onConfigureFailed(@NonNull CameraCaptureSession session) {
                            mainHandler.post(() -> {
                                if (isAdded()) {
                                    Toast.makeText(requireContext(), "Failed to start video recorder", Toast.LENGTH_SHORT).show();
                                    releaseMediaRecorder();
                                    setHazardChipsEnabled(true);
                                    startPreviewSession();
                                }
                            });
                        }
                    },
                    cameraHandler
            );
        } catch (Exception e) {
            CrashlyticsManager.logException(TAG, "Failed preparing MediaRecorder", e);
            Toast.makeText(requireContext(), "Unable to start recording", Toast.LENGTH_SHORT).show();
            releaseMediaRecorder();
            setHazardChipsEnabled(true);
        }
    }

    private void beginMediaRecorderStart() {
        if (mediaRecorder == null || !isAdded()) return;
        try {
            mediaRecorder.start();
            isRecording = true;
            recordingStartMs = System.currentTimeMillis();
            setHazardChipsEnabled(false);

            tvRecordingTimer.setVisibility(View.VISIBLE);
            tvRecordingTimer.setText("REC 00:00 / 00:15 (min 5s)");
            btnRecordVideo.setEnabled(false);
            btnRecordVideo.setAlpha(0.65f);
            btnRecordVideo.setText("Keep Recording (5s)");
            btnRecordVideo.setIconResource(R.drawable.ic_stop);
            btnRecordVideo.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DC2626")));

            mainHandler.removeCallbacks(recordingTimerRunnable);
            mainHandler.postDelayed(recordingTimerRunnable, 250L);
        } catch (Exception e) {
            CrashlyticsManager.logException(TAG, "MediaRecorder start failed", e);
            releaseMediaRecorder();
            isRecording = false;
            setHazardChipsEnabled(true);
            startPreviewSession();
        }
    }

    private void stopRecordingAndProceed() {
        if (!isRecording) return;
        isRecording = false;
        setHazardChipsEnabled(true);
        mainHandler.removeCallbacks(recordingTimerRunnable);
        tvRecordingTimer.setVisibility(View.GONE);
        recordedDurationMs = Math.min(MAX_RECORDING_MS, Math.max(MIN_RECORDING_MS, System.currentTimeMillis() - recordingStartMs));

        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
            } catch (RuntimeException e) {
                deleteFileQuietly(videoFile);
                videoFile = null;
            }
            releaseMediaRecorder();
        }

        closeCamera();

        if (eligibleForLocalMl && selectedHazardType == HazardType.FLASH_FLOOD && !floodConfirmedForSession) {
            ConfirmBottomFragment confirmSheet = ConfirmBottomFragment.newInstance(
                    R.drawable.ic_warning,
                    "No Floodwater Detected",
                    "No floodwater was detected in your clip. Continue anyway?",
                    "Continue",
                    "Retake",
                    false
            );
            confirmSheet.setCallback(new ConfirmActionCallback() {
                @Override
                public void onConfirmed() {
                    if (isAdded()) {
                        showReviewStep();
                    }
                }

                @Override
                public void onCancelled() {
                    if (!isAdded()) return;
                    deleteFileQuietly(snapshotFile);
                    deleteFileQuietly(videoFile);
                    snapshotFile = null;
                    videoFile = null;
                    lastMlResult = null;
                    floodConfirmedForSession = false;
                    enterCameraStep();
                }
            });
            confirmSheet.show(getChildFragmentManager(), "NoFloodConfirmBottomSheet");
        } else {
            showReviewStep();
        }
    }

    @SuppressWarnings("deprecation")
    private void setupMediaRecorder() throws IOException {
        File cacheDir = requireContext().getCacheDir();
        videoFile = new File(cacheDir, "hazard_video_" + System.currentTimeMillis() + ".mp4");

        mediaRecorder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ? new MediaRecorder(requireContext())
                : new MediaRecorder();

        mediaRecorder.setVideoSource(MediaRecorder.VideoSource.SURFACE);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        mediaRecorder.setOutputFile(videoFile.getAbsolutePath());
        mediaRecorder.setVideoEncodingBitRate(1_800_000);
        mediaRecorder.setVideoFrameRate(30);
        if (videoSize != null) {
            mediaRecorder.setVideoSize(videoSize.getWidth(), videoSize.getHeight());
        } else {
            mediaRecorder.setVideoSize(1280, 720);
        }
        mediaRecorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
        mediaRecorder.setMaxDuration((int) MAX_RECORDING_MS);
        mediaRecorder.setOnInfoListener((mr, what, extra) -> {
            if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) {
                mainHandler.post(this::stopRecordingAndProceed);
            }
        });

        int rotation = requireActivity().getWindowManager().getDefaultDisplay().getRotation();
        int hint = computeOrientationHint(rotation);
        mediaRecorder.setOrientationHint(hint);
        mediaRecorder.prepare();
    }

    private int computeOrientationHint(int displayRotation) {
        int degrees = 0;
        switch (displayRotation) {
            case Surface.ROTATION_90:
                degrees = 90;
                break;
            case Surface.ROTATION_180:
                degrees = 180;
                break;
            case Surface.ROTATION_270:
                degrees = 270;
                break;
            case Surface.ROTATION_0:
            default:
                degrees = 0;
                break;
        }
        return (sensorOrientation - degrees + 360) % 360;
    }

    private void saveSnapshotFromPreview() {
        if (textureCameraPreview == null || !textureCameraPreview.isAvailable()) return;
        Bitmap rawSnap = textureCameraPreview.getBitmap();
        if (rawSnap == null) return;
        Bitmap scaledSnap = rawSnap;
        int w = rawSnap.getWidth();
        int h = rawSnap.getHeight();
        int maxDim = Math.max(w, h);
        if (maxDim > 1280) {
            float scale = 1280f / maxDim;
            int targetW = Math.max(1, Math.round(w * scale));
            int targetH = Math.max(1, Math.round(h * scale));
            scaledSnap = Bitmap.createScaledBitmap(rawSnap, targetW, targetH, true);
        }
        File out = new File(requireContext().getCacheDir(),
                "hazard_snapshot_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(out)) {
            scaledSnap.compress(Bitmap.CompressFormat.JPEG, 82, fos);
            snapshotFile = out;
        } catch (IOException e) {
            CrashlyticsManager.logException(TAG, "Failed saving camera snapshot :c", e);
        } finally {
            if (scaledSnap != rawSnap) {
                scaledSnap.recycle();
            }
            rawSnap.recycle();
        }
    }

    private void closeCaptureSession() {
        if (captureSession != null) {
            try {
                captureSession.close();
            } catch (Exception ignored) {}
            captureSession = null;
        }
    }

    private void releaseMediaRecorder() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.reset();
                mediaRecorder.release();
            } catch (Exception ignored) {}
            mediaRecorder = null;
        }
    }

    private void closeCamera() {
        mainHandler.removeCallbacks(mlScanRunnable);
        mainHandler.removeCallbacks(recordingTimerRunnable);
        if (isRecording) {
            isRecording = false;
            setHazardChipsEnabled(true);
            if (tvRecordingTimer != null) {
                tvRecordingTimer.setVisibility(View.GONE);
            }
            if (isAdded() && currentStep == Step.CAMERA) {
                updateCameraMlStateUi();
            }
        }
        closeCaptureSession();
        if (cameraDevice != null) {
            cameraDevice.close();
            cameraDevice = null;
        }
        releaseMediaRecorder();
        stopCameraThread();
    }

    private void configureTransform(int viewWidth, int viewHeight) {
        if (textureCameraPreview == null || previewSize == null || getActivity() == null) return;
        int rotation = getActivity().getWindowManager().getDefaultDisplay().getRotation();
        Matrix matrix = new Matrix();
        float centerX = viewWidth / 2f;
        float centerY = viewHeight / 2f;
        if (Surface.ROTATION_90 == rotation || Surface.ROTATION_270 == rotation) {
            float bufferHeight = previewSize.getWidth();
            float bufferWidth = previewSize.getHeight();
            float scale = Math.max(viewHeight / bufferHeight, viewWidth / bufferWidth);
            matrix.postScale(scale, scale, centerX, centerY);
            matrix.postRotate(90f * (rotation - 2), centerX, centerY);
        }
        textureCameraPreview.setTransform(matrix);
    }

    private static Size chooseVideoSize(Size[] choices) {
        if (choices == null || choices.length == 0) return new Size(1280, 720);
        Size best16x9 = null;
        Size bestAny720p = null;
        for (Size size : choices) {
            if (size.getWidth() == 1280 && size.getHeight() == 720) {
                return size;
            }
            if (size.getWidth() <= 1280 && size.getHeight() <= 720) {
                long area = (long) size.getWidth() * size.getHeight();
                if (size.getWidth() * 9 == size.getHeight() * 16) {
                    if (best16x9 == null || area > (long) best16x9.getWidth() * best16x9.getHeight()) {
                        best16x9 = size;
                    }
                }
                if (bestAny720p == null || area > (long) bestAny720p.getWidth() * bestAny720p.getHeight()) {
                    bestAny720p = size;
                }
            }
        }
        if (best16x9 != null) return best16x9;
        if (bestAny720p != null) return bestAny720p;
        return Collections.min(Arrays.asList(choices), Comparator.comparingLong(a -> (long) a.getWidth() * a.getHeight()));
    }

    private static Size choosePreviewSize(Size[] choices, int width, int height, @Nullable Size aspectRatio) {
        if (choices == null || choices.length == 0) return new Size(1280, 720);
        int targetW = aspectRatio != null ? aspectRatio.getWidth() : 16;
        int targetH = aspectRatio != null ? aspectRatio.getHeight() : 9;
        List<Size> matchingAspect = new ArrayList<>();
        List<Size> within720p = new ArrayList<>();
        for (Size option : choices) {
            if (option.getWidth() <= 1280 && option.getHeight() <= 720) {
                within720p.add(option);
                if (option.getHeight() == option.getWidth() * targetH / targetW) {
                    matchingAspect.add(option);
                }
            }
        }
        if (!matchingAspect.isEmpty()) {
            return Collections.max(matchingAspect, Comparator.comparingLong(a -> (long) a.getWidth() * a.getHeight()));
        }
        if (!within720p.isEmpty()) {
            return Collections.max(within720p, Comparator.comparingLong(a -> (long) a.getWidth() * a.getHeight()));
        }
        return aspectRatio != null ? aspectRatio : Collections.min(Arrays.asList(choices), Comparator.comparingLong(a -> (long) a.getWidth() * a.getHeight()));
    }

    private void showReviewStep() {
        currentStep = Step.REVIEW;
        tvStepSubtitle.setText("Step 3 of 3 - Details");
        layoutStepPermissions.setVisibility(View.GONE);
        layoutStepCamera.setVisibility(View.GONE);
        nsvReportReview.setVisibility(View.VISIBLE);

        String hazardLabel = selectedHazardType != null
                ? selectedHazardType.getDisplayName() : "Hazard";
        tvReviewHazardLabel.setText(hazardLabel);
        int secs = Math.max(1, (int) (recordedDurationMs / 1000L));
        boolean hasVideo = videoFile != null && videoFile.exists() && videoFile.length() > 0L;
        String clipInfo = hasVideo
                ? String.format(Locale.getDefault(), "%ds clip - Tap to preview", secs)
                : "Photo captured - Tap to preview";
        tvVideoSummary.setText(clipInfo);
        if (ivPlayOverlay != null) {
            ivPlayOverlay.setVisibility(hasVideo ? View.VISIBLE : View.GONE);
        }

        ivCapturedSnapshot.setImageDrawable(null);
        if (snapshotFile != null && snapshotFile.exists()) {
            Bitmap preview = BitmapFactory.decodeFile(snapshotFile.getAbsolutePath());
            if (preview != null) {
                ivCapturedSnapshot.setImageBitmap(preview);
            }
        }

        boolean isFlood = selectedHazardType == HazardType.FLASH_FLOOD;
        layoutQuestionWaterDepth.setVisibility(isFlood ? View.VISIBLE : View.GONE);

        if (!locationRetrieved) {
            updateCreateButtonState();
            fetchCurrentLocationForReport();
        } else {
            renderLocationStatusUi();
        }
    }

    private void showFootagePreviewDialog() {
        if (!isAdded()) return;
        boolean hasVideo = videoFile != null && videoFile.exists() && videoFile.length() > 0L;
        boolean hasPhoto = snapshotFile != null && snapshotFile.exists() && snapshotFile.length() > 0L;
        if (!hasVideo && !hasPhoto) {
            Toast.makeText(requireContext(), "No footage available to preview :c", Toast.LENGTH_SHORT).show();
            return;
        }

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_video_preview, null, false);
        dialog.setContentView(sheetView);

        VideoView videoView = sheetView.findViewById(R.id.video_view_preview);
        ImageView ivFallback = sheetView.findViewById(R.id.iv_preview_fallback);
        MaterialButton btnClosePreview = sheetView.findViewById(R.id.btn_preview_close);
        MaterialButton btnDonePreview = sheetView.findViewById(R.id.btn_preview_done);

        if (hasVideo) {
            ivFallback.setVisibility(View.GONE);
            videoView.setVisibility(View.VISIBLE);
            MediaController controller = new MediaController(requireContext());
            controller.setAnchorView(videoView);
            videoView.setMediaController(controller);
            videoView.setVideoURI(Uri.fromFile(videoFile));
            videoView.setOnPreparedListener(mp -> {
                mp.setLooping(true);
                videoView.start();
            });
            videoView.setOnErrorListener((mp, what, extra) -> {
                videoView.setVisibility(View.GONE);
                if (hasPhoto) {
                    Bitmap bmp = BitmapFactory.decodeFile(snapshotFile.getAbsolutePath());
                    if (bmp != null) {
                        ivFallback.setImageBitmap(bmp);
                        ivFallback.setVisibility(View.VISIBLE);
                    }
                }
                return true;
            });
        } else {
            videoView.setVisibility(View.GONE);
            Bitmap bmp = BitmapFactory.decodeFile(snapshotFile.getAbsolutePath());
            if (bmp != null) {
                ivFallback.setImageBitmap(bmp);
                ivFallback.setVisibility(View.VISIBLE);
            }
        }

        btnClosePreview.setOnClickListener(v -> dialog.dismiss());
        btnDonePreview.setOnClickListener(v -> dialog.dismiss());
        dialog.setOnDismissListener(d -> {
            try {
                videoView.stopPlayback();
            } catch (Exception ignored) {}
        });
        dialog.show();
    }

    private void fetchCurrentLocationForReport() {
        if (!hasLocationPermission()) return;
        if (tvUmBoundsBadge != null && isAdded()) {
            setLocationBadgeStyle(
                    "Checking GPS...",
                    ContextCompat.getColor(requireContext(), R.color.primary_container),
                    ContextCompat.getColor(requireContext(), R.color.on_primary_container));
        }
        locationService.getUserLocation(new LocationCallback() {
            @Override
            public void onLocationRetrieved(CoordinateModel location) {
                if (!isAdded()) return;
                resolvedLat = location.getLat();
                resolvedLng = location.getLng();
                resolvedWithinUmBounds = isWithinUmBounds(resolvedLat, resolvedLng);
                locationRetrieved = true;
                radarViewModel.setUserLocation(location);
                renderLocationStatusUi();

                if (pendingRecordAfterGps && currentStep == Step.CAMERA && !isRecording) {
                    pendingRecordAfterGps = false;
                    if (!resolvedWithinUmBounds) {
                        showOutsideUmBoundsBottomSheet();
                    } else if (selectedHazardType != null) {
                        startRecordingClip();
                    }
                }

                geoRepository.reverseGeocodeGPSLocation(resolvedLat, resolvedLng, (state, district, lat, lng, isGps) -> {
                            if (!isAdded()) return;
                            if (!TextUtils.isEmpty(district)) {
                                resolvedPlaceLabel = district + ", " + state;
                            } else {
                                resolvedPlaceLabel = state;
                            }
                            renderLocationStatusUi();
                        });
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                if (pendingRecordAfterGps) {
                    pendingRecordAfterGps = false;
                    Toast.makeText(requireContext(), "Unable to verify GPS location. Enable GPS and try again!", Toast.LENGTH_LONG).show();
                }
                if (tvUmBoundsBadge != null) {
                    setLocationBadgeStyle(
                            "GPS Unavailable",
                            ContextCompat.getColor(requireContext(), R.color.tertiary_container),
                            ContextCompat.getColor(requireContext(), R.color.on_tertiary_container));
                }
                if (tvReviewPlace != null) {
                    tvReviewPlace.setText(message);
                }
            }
        });
    }

    private void setLocationBadgeStyle(@NonNull String text, int bgColor, int textColor) {
        if (tvUmBoundsBadge == null) return;
        tvUmBoundsBadge.setText(text);
        tvUmBoundsBadge.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        tvUmBoundsBadge.setTextColor(textColor);
    }

    private void showOutsideUmBoundsBottomSheet() {
        if (!isAdded()) return;
        if (getChildFragmentManager().findFragmentByTag("OutsideUmBoundsBottomSheet") != null) {
            return;
        }
        ConfirmBottomFragment sheet = ConfirmBottomFragment.newInstance(
                R.drawable.ic_warning,
                "Outside UM Area",
                "You're outside the Universiti Malaya (UM) area. Campus hazard reports can only be recorded within UM bounds.",
                "Dismiss",
                null,
                true
        );
        sheet.setCallback(new ConfirmActionCallback() {
            @Override
            public void onConfirmed() {
                if (isAdded()) {
                    fetchCurrentLocationForReport();
                }
            }

            @Override
            public void onCancelled() {
                if (isAdded()) {
                    fetchCurrentLocationForReport();
                }
            }
        });
        sheet.show(getChildFragmentManager(), "OutsideUmBoundsBottomSheet");
    }

    private void renderLocationStatusUi() {
        if (tvReviewCoords == null) return;
        if (!locationRetrieved) {
            tvReviewPlace.setText("Fetching location...");
            tvReviewCoords.setText("-");
            updateCreateButtonState();
            return;
        }

        tvReviewCoords.setText(String.format(Locale.US, "%.5f, %.5f", resolvedLat, resolvedLng));
        tvReviewPlace.setText(!TextUtils.isEmpty(resolvedPlaceLabel)
                ? resolvedPlaceLabel : "Universiti Malaya Campus");

        if (resolvedWithinUmBounds) {
            setLocationBadgeStyle(
                    "Within UM",
                    ContextCompat.getColor(requireContext(), R.color.secondary_container),
                    ContextCompat.getColor(requireContext(), R.color.on_secondary_container));
        } else {
            setLocationBadgeStyle("Outside UM", Color.parseColor("#FEE2E2"), Color.parseColor("#991B1B"));
        }

        if (etLocationName.getText() == null || TextUtils.isEmpty(etLocationName.getText().toString().trim())) {
            String suggested = !TextUtils.isEmpty(resolvedPlaceLabel)
                    ? resolvedPlaceLabel
                    : (resolvedWithinUmBounds ? "UM Campus" : "");
            if (!TextUtils.isEmpty(suggested)) {
                etLocationName.setText(suggested);
            }
        }

        updateCreateButtonState();
    }

    private void updateCreateButtonState() {
        if (btnCreateReport == null) return;
        boolean busy = Boolean.TRUE.equals(radarViewModel.isSubmittingReport().getValue());
        boolean canSubmit = !busy && locationRetrieved && resolvedWithinUmBounds;
        btnCreateReport.setEnabled(canSubmit);
        btnCreateReport.setAlpha(canSubmit ? 1.0f : 0.55f);
        if (busy) {
            btnCreateReport.setText("Submitting...");
        } else if (locationRetrieved && !resolvedWithinUmBounds) {
            btnCreateReport.setText("Outside UM Bounds");
        } else {
            btnCreateReport.setText("Create");
        }
    }

    private static boolean isWithinUmBounds(double lat, double lng) {
        return lat >= UM_MIN_LAT && lat <= UM_MAX_LAT && lng >= UM_MIN_LNG && lng <= UM_MAX_LNG;
    }

    private void submitHazardReport() {
        if (!locationRetrieved) {
            Toast.makeText(requireContext(), "Waiting for GPS location before submitting.", Toast.LENGTH_SHORT).show();
            fetchCurrentLocationForReport();
            return;
        }

        if (!resolvedWithinUmBounds) {
            Toast.makeText(requireContext(), "Reports can only be submitted within Universiti Malaya campus bounds.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (selectedHazardType == null) {
            Toast.makeText(requireContext(), "Please select a hazard type.", Toast.LENGTH_SHORT).show();
            return;
        }

        String waterDepth = selectedHazardType == HazardType.FLASH_FLOOD
                ? getSelectedWaterDepth()
                : "not_applicable";
        if (selectedHazardType == HazardType.FLASH_FLOOD && waterDepth == null) {
            Toast.makeText(requireContext(), "Please select the estimated water depth.", Toast.LENGTH_SHORT).show();
            return;
        }

        String routePassable = getSelectedRoutePassability();
        if (routePassable == null) {
            Toast.makeText(requireContext(), "Please select whether the route is passable.", Toast.LENGTH_SHORT).show();
            return;
        }

        String severity = getSelectedSeverity();
        if (severity == null) {
            Toast.makeText(requireContext(), "Please select the hazard severity.", Toast.LENGTH_SHORT).show();
            return;
        }

        String locationName = etLocationName.getText() != null ? etLocationName.getText().toString().trim() : "";
        if (TextUtils.isEmpty(locationName)) {
            tilLocationName.setError("Enter road or campus landmark");
            return;
        }
        tilLocationName.setError(null);

        String description = etReportDescription.getText() != null ? etReportDescription.getText().toString().trim() : "";

        ReportLocation loc = new ReportLocation(
                resolvedLat,
                resolvedLng,
                locationName,
                resolvedWithinUmBounds ? "UM Campus" : resolvedPlaceLabel,
                resolvedWithinUmBounds
        );

        ReportQuestionnaire questionnaire = new ReportQuestionnaire(
                waterDepth,
                routePassable
        );

        ReportLocalPrecheck precheck = buildLocalPrecheck();

        ReportData report = new ReportData();
        report.setHazardTypeEnum(selectedHazardType);
        report.setSeverity(severity);
        report.setDescription(description);
        report.setLocation(loc);
        report.setQuestionnaire(questionnaire);
        report.setLocalPrecheck(precheck);

        radarViewModel.createHazardReport(report, snapshotFile, videoFile, new ReportSubmitCallback() {
            @Override
            public void onSuccess(@NonNull ReportData created) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Report submitted for AI prescreening.", Toast.LENGTH_LONG).show();
                if (getView() != null) {
                    Navigation.findNavController(getView()).navigateUp();
                }
            }

            @Override
            public void onError(@NonNull String message) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Nullable
    private ReportLocalPrecheck buildLocalPrecheck() {
        if (selectedHazardType != HazardType.FLASH_FLOOD) {
            return null;
        }
        ReportLocalPrecheck precheck = new ReportLocalPrecheck();
        precheck.setDeviceRamGb(Math.round(deviceRamGb * 100.0) / 100.0);

        if (!eligibleForLocalMl) {
            precheck.setRanLocally(false);
            precheck.setSkippedReason("device_ram_lt_4gb");
            return precheck;
        }

        precheck.setRanLocally(true);
        if (lastMlResult != null) {
            precheck.setSceneLabel(lastMlResult.sceneLabel);
            precheck.setSceneConfidence(lastMlResult.sceneConfidence);
            precheck.setWaterDetected(lastMlResult.waterDetected);
            precheck.setWaterConfidence(lastMlResult.waterConfidence);
            precheck.setWaterCoveragePercent(lastMlResult.waterCoveragePercent);
        }
        return precheck;
    }

    @Nullable
    private String getSelectedWaterDepth() {
        int id = chipGroupWaterDepth.getCheckedChipId();
        if (id == R.id.chip_depth_ankle) return "ankle";
        if (id == R.id.chip_depth_knee) return "knee";
        if (id == R.id.chip_depth_waist) return "waist_plus";
        if (id == R.id.chip_depth_na) return "not_applicable";
        return null;
    }

    @Nullable
    private String getSelectedRoutePassability() {
        int id = chipGroupRoutePassable.getCheckedChipId();
        if (id == R.id.chip_route_passable) return "passable";
        if (id == R.id.chip_route_partial) return "partially_blocked";
        if (id == R.id.chip_route_impassable) return "impassable";
        return null;
    }

    @Nullable
    private String getSelectedSeverity() {
        int id = chipGroupSeverity.getCheckedChipId();
        if (id == R.id.chip_severity_low) return "low";
        if (id == R.id.chip_severity_moderate) return "moderate";
        if (id == R.id.chip_severity_high) return "high";
        return null;
    }

    private static void deleteFileQuietly(@Nullable File file) {
        if (file != null && file.exists()) {
            file.delete();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (currentStep == Step.CAMERA && hasAllRequiredPermissions()) {
            startCameraThread();
            if (textureCameraPreview.isAvailable()) {
                openBackCamera();
            }
            syncMlScanningState();
        }
    }

    @Override
    public void onPause() {
        closeCamera();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        closeCamera();
        final FloodMlDetector toClose = mlDetector;
        mlDetector = null;
        final ExecutorService executor = mlExecutor;
        mlExecutor = null;
        if (toClose != null) {
            if (executor != null && !executor.isShutdown()) {
                executor.execute(toClose::close);
            } else {
                toClose.close();
            }
        }
        if (executor != null) {
            executor.shutdown();
        }
        super.onDestroyView();
    }
}
