package com.appengers.climatechangegameapp.ui.radar;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.AccountConflictCallback;
import com.appengers.climatechangegameapp.data.interfaces.AuthCallback;
import com.appengers.climatechangegameapp.data.interfaces.DisputeStatusCallback;
import com.appengers.climatechangegameapp.data.interfaces.ReportActionCallback;
import com.appengers.climatechangegameapp.data.interfaces.ReportDetailCallback;
import com.appengers.climatechangegameapp.data.enums.HazardType;
import com.appengers.climatechangegameapp.data.model.IncidentTimelineItem;
import com.appengers.climatechangegameapp.data.model.IncidentUpdate;
import com.appengers.climatechangegameapp.data.model.ReportAiVerification;
import com.appengers.climatechangegameapp.data.model.ReportData;
import com.appengers.climatechangegameapp.data.model.ReportDispute;
import com.appengers.climatechangegameapp.data.model.ReportLocation;
import com.appengers.climatechangegameapp.data.model.ReportQuestionnaire;
import com.appengers.climatechangegameapp.data.enums.ReportStatus;
import com.appengers.climatechangegameapp.data.model.ReportStatusVoteSummary;
import com.appengers.climatechangegameapp.data.model.SafeSpot;
import com.appengers.climatechangegameapp.data.repository.AuthRepository;
import com.appengers.climatechangegameapp.data.repository.RadarRepository;
import com.appengers.climatechangegameapp.ui.others.AccountConflictBottomFragment;
import com.appengers.climatechangegameapp.ui.others.CrispIconDrawable;
import com.appengers.climatechangegameapp.ui.preparedness.PreparednessViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class ReportDetailFragment extends Fragment {

    public static final String ARG_REPORT_ID = "arg_report_id";
    public static final long STATUS_CHECK_DELAY_MS = 15L * 60L * 1000L;

    private static final int HERO_MEDIA_HEIGHT_DP = 380;
    private static final int HERO_MEDIA_OVERLAP_DP = 38;
    private static final int HERO_NO_MEDIA_HEIGHT_DP = 140;
    private static final int HERO_NO_MEDIA_OVERLAP_DP = 24;

    private RadarViewModel radarViewModel;
    private PreparednessViewModel preparednessViewModel;
    private final OkHttpClient httpClient = new OkHttpClient();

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
                            if (!isAdded()) return;
                            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                        }

                        @Override
                        public void onAccountCollision(@Nullable String email) {
                            if (!isAdded()) return;
                            showAccountConflictSheet(email);
                        }
                    });
                }
            });
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat timelineDateFormat = new SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault());
    private final SimpleDateFormat shortDateFormat = new SimpleDateFormat("dd MMM", Locale.getDefault());

    @Nullable
    private String reportId;
    @Nullable
    private ReportData currentReport;
    @Nullable
    private ListenerRegistration reportListener;
    @Nullable
    private ListenerRegistration statusVotesListener;
    @Nullable
    private String statusVotesReportId;
    @Nullable
    private Call activePhotoCall;
    @Nullable
    private String loadedPhotoUrl;
    @Nullable
    private Bitmap loadedPhotoBitmap;

    @Nullable
    private MediaPlayer inlineMediaPlayer;
    @Nullable
    private Surface inlineVideoSurface;
    @Nullable
    private String activeVideoUrl;
    private boolean isVideoMuted = true;
    private boolean isVideoPrepared = false;
    private boolean isVideoPreparing = false;
    private int lastVideoWidth = 0;
    private int lastVideoHeight = 0;
    private int statusBarTopPx = 0;
    @Nullable
    private BottomSheetDialog activeDisputeDialog;
    @Nullable
    private BottomSheetDialog activeUpdateDialog;
    @Nullable
    private BottomSheetDialog activeSummaryDialog;

    // for mod
    private boolean canUpdateReport = false;
    private final List<ReportDispute> loadedDisputes = new ArrayList<>();
    private boolean isSubmittingReviewAction = false;
    @Nullable
    private String reviewSummarySeededReportId;

    // vote & dispute state
    @NonNull
    private ReportStatusVoteSummary latestVoteSummary = new ReportStatusVoteSummary();
    private boolean isSubmittingStatusVote = false;
    private boolean hasUserDisputed = false;

    // top bar
    private LinearLayout layoutTopControls;
    private MaterialButton btnBack;
    private MaterialButton btnToggleMute;
    private MaterialButton btnRefreshDetail;

    // scrol & media hero
    private SwipeRefreshLayout swipeRefreshDetail;
    private FrameLayout layoutHeroMedia;
    private ImageView ivHeroPhoto;
    private TextureView textureHeroVideo;
    private View viewHeroTopScrim;
    private View viewHeroBottomScrim;
    private ProgressBar progressMediaLoading;
    private LinearLayout pillVideoIndicator;
    private View viewHeroTouchArea;
    private View viewContentBackdrop;
    private LinearLayout layoutDetailContent;

    // 1st card: the summary
    private TextView tvStatusPill;
    private LinearProgressIndicator progressPendingAi;
    private TextView tvHazardTitle;
    private LinearLayout layoutLocationRow;
    private ImageView ivLocationIcon;
    private TextView tvLocationSubtitle;
    private ImageView ivLocationChevron;
    private TextView tvReporterMeta;
    private TextView tvStatSeverity;
    private TextView tvStatRoute;
    private TextView tvStatThirdLabel;
    private TextView tvStatThirdValue;

    private LinearLayout layoutPrimaryBody;
    private TextView tvPendingNote;
    private LinearLayout layoutRejectedCallout;
    private TextView tvRejectedTitle;
    private TextView tvRejectedReason;
    private TextView tvRejectedAiMeta;
    private TextView tvRejectedAiDisclaimer;
    private MaterialButton btnAppealRejection;
    private TextView tvAiOverview;
    private ChipGroup chipGroupDetectedHazards;
    private TextView tvAiMeta;
    private TextView tvAiDisclaimer;
    private LinearLayout layoutReporterNotes;
    private TextView tvReporterNotes;

    // vote stuff
    private MaterialCardView cardStatusVote;
    private TextView tvVoteSubtitle;
    private MaterialButton btnVoteStillThere;
    private MaterialButton btnVoteSubsided;
    private LinearLayout layoutVoteSplit;
    private LinearProgressIndicator progressVoteSplit;
    private TextView tvVoteSplitStill;
    private TextView tvVoteSplitSubsided;
    private TextView tvVoteFeedback;
    private MaterialButton btnVoteSignIn;

    // 3rd card: safe spot
    private MaterialCardView cardSafeSpot;
    private TextView tvSafeSpotName;
    private TextView tvSafeSpotDistance;
    private TextView tvSafeSpotDirections;
    private MaterialButton btnNavigateSafeSpot;

    // mod review & dispute
    private MaterialCardView cardModeratorReview;
    private TextView tvReviewSummary;
    private LinearLayout layoutReviewDisputesContainer;
    private TextInputEditText etReviewSummary;
    private TextInputEditText etReviewNote;
    private MaterialButton btnReviewApprove;
    private MaterialButton btnReviewReject;

    // activity & update
    private LinearLayout layoutTimelineContainer;
    private MaterialButton btnPostReportUpdate;
    private MaterialButton btnEditReportSummary;
    private LinearLayout layoutDisputeFooter;
    private MaterialButton btnDisputeReport;

    private final Runnable videoRevealFallbackRunnable = () -> {
        if (isAdded() && this.textureHeroVideo != null && isVideoPrepared) {
            revealVideoTexture();
        }
    };

    private final TextureView.SurfaceTextureListener heroSurfaceListener = new TextureView.SurfaceTextureListener() {
                @Override
                public void onSurfaceTextureAvailable(@NonNull SurfaceTexture surface, int width, int height) {
                    if (!isAdded() || !isResumed()) return;
                    if (currentReport != null && !TextUtils.isEmpty(currentReport.getVideoUrl())) {
                        startInlineVideoIfReady(currentReport.getVideoUrl());
                    }
                }

                @Override
                public void onSurfaceTextureSizeChanged(@NonNull SurfaceTexture surface, int width, int height) {
                    applyVideoCenterCrop(lastVideoWidth, lastVideoHeight);
                }

                @Override
                public boolean onSurfaceTextureDestroyed(@NonNull SurfaceTexture surface) {
                    releaseInlineMediaPlayer();
                    return true;
                }

                @Override
                public void onSurfaceTextureUpdated(@NonNull SurfaceTexture surface) {
                }
            };

    public ReportDetailFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        radarViewModel = new ViewModelProvider(requireActivity()).get(RadarViewModel.class);
        preparednessViewModel = new ViewModelProvider(requireActivity()).get(PreparednessViewModel.class);
        bindViews(view);
        setupHeroControlsIcons();
        applyWindowInsets(view);
        setupListeners();
        observeEntitlement();
        resolveInitialReport();
        radarViewModel.refreshUserEntitlement();
    }

    private void observeEntitlement() {
        radarViewModel.canUpdateReport().observe(getViewLifecycleOwner(), entitled -> {
            canUpdateReport = Boolean.TRUE.equals(entitled);
            if (currentReport != null) {
                updateAuthorityControls(currentReport);
                if (canUpdateReport) {
                    refreshDisputesForReview();
                } else {
                    loadedDisputes.clear();
                }
            }
        });
    }

    private void bindViews(@NonNull View view) {
        layoutTopControls = view.findViewById(R.id.layout_top_controls);
        btnBack = view.findViewById(R.id.btn_back);
        btnToggleMute = view.findViewById(R.id.btn_toggle_mute);
        btnRefreshDetail = view.findViewById(R.id.btn_refresh_detail);

        swipeRefreshDetail = view.findViewById(R.id.swipe_refresh_detail);
        layoutHeroMedia = view.findViewById(R.id.layout_hero_media);
        ivHeroPhoto = view.findViewById(R.id.iv_hero_photo);
        textureHeroVideo = view.findViewById(R.id.texture_hero_video);
        viewHeroTopScrim = view.findViewById(R.id.view_hero_top_scrim);
        viewHeroBottomScrim = view.findViewById(R.id.view_hero_bottom_scrim);
        progressMediaLoading = view.findViewById(R.id.progress_media_loading);
        pillVideoIndicator = view.findViewById(R.id.pill_video_indicator);
        viewHeroTouchArea = view.findViewById(R.id.view_hero_touch_area);
        viewContentBackdrop = view.findViewById(R.id.view_content_backdrop);
        layoutDetailContent = view.findViewById(R.id.layout_detail_content);

        tvStatusPill = view.findViewById(R.id.tv_status_pill);
        progressPendingAi = view.findViewById(R.id.progress_pending_ai);
        tvHazardTitle = view.findViewById(R.id.tv_hazard_title);
        layoutLocationRow = view.findViewById(R.id.layout_location_row);
        ivLocationIcon = view.findViewById(R.id.iv_location_icon);
        tvLocationSubtitle = view.findViewById(R.id.tv_location_subtitle);
        ivLocationChevron = view.findViewById(R.id.iv_location_chevron);
        tvReporterMeta = view.findViewById(R.id.tv_reporter_meta);
        tvStatSeverity = view.findViewById(R.id.tv_stat_severity);
        tvStatRoute = view.findViewById(R.id.tv_stat_route);
        tvStatThirdLabel = view.findViewById(R.id.tv_stat_third_label);
        tvStatThirdValue = view.findViewById(R.id.tv_stat_third_value);

        layoutPrimaryBody = view.findViewById(R.id.layout_primary_body);
        tvPendingNote = view.findViewById(R.id.tv_pending_note);
        layoutRejectedCallout = view.findViewById(R.id.layout_rejected_callout);
        tvRejectedTitle = view.findViewById(R.id.tv_rejected_title);
        tvRejectedReason = view.findViewById(R.id.tv_rejected_reason);
        tvRejectedAiMeta = view.findViewById(R.id.tv_rejected_ai_meta);
        tvRejectedAiDisclaimer = view.findViewById(R.id.tv_rejected_ai_disclaimer);
        btnAppealRejection = view.findViewById(R.id.btn_appeal_rejection);
        tvAiOverview = view.findViewById(R.id.tv_ai_overview);
        chipGroupDetectedHazards = view.findViewById(R.id.chip_group_detected_hazards);
        tvAiMeta = view.findViewById(R.id.tv_ai_meta);
        tvAiDisclaimer = view.findViewById(R.id.tv_ai_disclaimer);
        layoutReporterNotes = view.findViewById(R.id.layout_reporter_notes);
        tvReporterNotes = view.findViewById(R.id.tv_reporter_notes);

        cardStatusVote = view.findViewById(R.id.card_status_vote);
        tvVoteSubtitle = view.findViewById(R.id.tv_vote_subtitle);
        btnVoteStillThere = view.findViewById(R.id.btn_vote_still_there);
        btnVoteSubsided = view.findViewById(R.id.btn_vote_subsided);
        layoutVoteSplit = view.findViewById(R.id.layout_vote_split);
        progressVoteSplit = view.findViewById(R.id.progress_vote_split);
        tvVoteSplitStill = view.findViewById(R.id.tv_vote_split_still);
        tvVoteSplitSubsided = view.findViewById(R.id.tv_vote_split_subsided);
        tvVoteFeedback = view.findViewById(R.id.tv_vote_feedback);
        btnVoteSignIn = view.findViewById(R.id.btn_vote_sign_in);

        cardSafeSpot = view.findViewById(R.id.card_safe_spot);
        tvSafeSpotName = view.findViewById(R.id.tv_safe_spot_name);
        tvSafeSpotDistance = view.findViewById(R.id.tv_safe_spot_distance);
        tvSafeSpotDirections = view.findViewById(R.id.tv_safe_spot_directions);
        btnNavigateSafeSpot = view.findViewById(R.id.btn_navigate_safe_spot);

        cardModeratorReview = view.findViewById(R.id.card_moderator_review);
        tvReviewSummary = view.findViewById(R.id.tv_review_summary);
        layoutReviewDisputesContainer = view.findViewById(R.id.layout_review_disputes_container);
        etReviewSummary = view.findViewById(R.id.et_review_summary);
        etReviewNote = view.findViewById(R.id.et_review_note);
        btnReviewApprove = view.findViewById(R.id.btn_review_approve);
        btnReviewReject = view.findViewById(R.id.btn_review_reject);

        layoutTimelineContainer = view.findViewById(R.id.layout_timeline_container);
        btnPostReportUpdate = view.findViewById(R.id.btn_post_report_update);
        btnEditReportSummary = view.findViewById(R.id.btn_edit_report_summary);
        layoutDisputeFooter = view.findViewById(R.id.layout_dispute_footer);
        btnDisputeReport = view.findViewById(R.id.btn_dispute_report);

        textureHeroVideo.setSurfaceTextureListener(heroSurfaceListener);
    }

    private void setupHeroControlsIcons() {
        updateMuteButtonIcon();
    }

    private void applyWindowInsets(@NonNull View rootView) {
        final int baseBottom = layoutDetailContent.getPaddingBottom();
        final int baseTopLeft = layoutTopControls.getPaddingLeft();
        final int baseTopRight = layoutTopControls.getPaddingRight();
        final int baseTopBottom = layoutTopControls.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());

            statusBarTopPx = sysInsets.top;
            layoutTopControls.setPadding(
                    baseTopLeft,
                    sysInsets.top + dpToPx(8),
                    baseTopRight,
                    baseTopBottom);

            if (swipeRefreshDetail != null) {
                swipeRefreshDetail.setProgressViewOffset(
                        false,
                        sysInsets.top + dpToPx(56),
                        sysInsets.top + dpToPx(104));
            }

            layoutDetailContent.setPadding(
                    layoutDetailContent.getPaddingLeft(),
                    layoutDetailContent.getPaddingTop(),
                    layoutDetailContent.getPaddingRight(),
                    baseBottom + sysInsets.bottom);

            if (currentReport != null) {
                updateHeroDimensionsForMedia(!TextUtils.isEmpty(currentReport.getVideoUrl()) || !TextUtils.isEmpty(currentReport.getPhotoUrl()));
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
                public void onViewDetachedFromWindow(@NonNull View v) {}
            });
        }
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        btnRefreshDetail.setOnClickListener(v -> refreshDetail());

        btnToggleMute.setOnClickListener(v -> toggleVideoMute());

        swipeRefreshDetail.setColorSchemeColors(ContextCompat.getColor(requireContext(), R.color.primary));
        swipeRefreshDetail.setOnRefreshListener(this::refreshDetail);

        btnVoteStillThere.setOnClickListener(v -> handleStatusVoteClick(ReportStatusVoteSummary.VOTE_STILL_THERE));
        btnVoteSubsided.setOnClickListener(v -> handleStatusVoteClick(ReportStatusVoteSummary.VOTE_SUBSIDED));
        btnVoteSignIn.setOnClickListener(v -> launchGoogleSignIn());

        btnPostReportUpdate.setOnClickListener(v -> {
            if (currentReport != null) {
                showPostUpdateBottomSheet(currentReport);
            }
        });
        btnEditReportSummary.setOnClickListener(v -> {
            if (currentReport != null) {
                showEditSummaryBottomSheet(currentReport);
            }
        });
        btnReviewApprove.setOnClickListener(v -> handleReviewDecision(true));
        btnReviewReject.setOnClickListener(v -> handleReviewDecision(false));

        btnDisputeReport.setOnClickListener(v -> {
            if (getSignedInUid() == null) {
                launchGoogleSignIn();
            } else {
                showDisputeBottomSheet(false);
            }
        });
        btnAppealRejection.setOnClickListener(v -> showDisputeBottomSheet(true));
    }

    private void resolveInitialReport() {
        Bundle args = getArguments();
        if (args != null) {
            reportId = args.getString(ARG_REPORT_ID);
        }

        ReportData preselected = radarViewModel.getSelectedReport().getValue();
        if (preselected != null) {
            if (TextUtils.isEmpty(reportId) || reportId.equals(preselected.getId())) {
                reportId = preselected.getId();
                renderReport(preselected);
            }
        }

        if (TextUtils.isEmpty(reportId)) {
            Toast.makeText(requireContext(), "Report not found.", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(requireView()).navigateUp();
            return;
        }

        startLiveReportListener();
        refreshUserDisputeStatus();
        if (canUpdateReport) {
            refreshDisputesForReview();
        }
    }

    private void refreshDetail() {
        if (TextUtils.isEmpty(reportId)) {
            if (swipeRefreshDetail != null) swipeRefreshDetail.setRefreshing(false);
            return;
        }
        if (swipeRefreshDetail != null) {
            swipeRefreshDetail.setRefreshing(true);
        }
        startLiveReportListener();
        refreshUserDisputeStatus();
        if (canUpdateReport) {
            refreshDisputesForReview();
        }
        if (currentReport != null && isStatusVoteEligible(currentReport, currentReport.getStatusEnum())) {
            startStatusVotesListener(true);
        }
        radarViewModel.loadReports();
    }

    private void refreshDisputesForReview() {
        if (!canUpdateReport || TextUtils.isEmpty(reportId)) return;
        radarViewModel.loadReportDisputes(reportId, disputes -> {
            if (!isAdded() || cardModeratorReview == null) return;
            loadedDisputes.clear();
            loadedDisputes.addAll(disputes);
            if (currentReport != null) {
                updateAuthorityControls(currentReport);
            }
        });
    }

    private void startLiveReportListener() {
        if (TextUtils.isEmpty(reportId)) return;
        if (reportListener != null) {
            reportListener.remove();
            reportListener = null;
        }
        reportListener = radarViewModel.listenToReport(reportId, new ReportDetailCallback() {
            @Override
            public void onReportUpdated(@Nullable ReportData report) {
                if (!isAdded() || getView() == null) return;
                if (swipeRefreshDetail != null) {
                    swipeRefreshDetail.setRefreshing(false);
                }
                if (report == null) {
                    Toast.makeText(requireContext(), "This report is no longer available.", Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(getView()).navigateUp();
                    return;
                }
                renderReport(report);
            }

            @Override
            public void onError(@NonNull String message) {
                if (!isAdded() || getView() == null) return;
                if (swipeRefreshDetail != null) {
                    swipeRefreshDetail.setRefreshing(false);
                }
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshUserDisputeStatus() {
        if (TextUtils.isEmpty(reportId)) return;
        radarViewModel.checkUserDispute(reportId, new DisputeStatusCallback() {
            @Override
            public void onResult(boolean hasDisputed, @Nullable String reason) {
                if (!isAdded() || getView() == null) return;
                hasUserDisputed = hasDisputed;
                if (currentReport != null) {
                    updateDisputeButtons(currentReport);
                }
            }
        });
    }

    private void renderReport(@NonNull ReportData report) {
        currentReport = report;
        if (layoutDetailContent == null || !isAdded()) return;

        ReportStatus status = report.getStatusEnum();
        String currentUid = getSignedInUid();
        boolean isMine = currentUid != null && currentUid.equals(report.getReporterUid());

        renderHeroMedia(report, status);
        renderPrimarySummaryCard(report, status, isMine);
        renderStatusVoteCard(report, status);
        renderSafeSpotCard(report, status);
        renderActivityCard(report, status);
        updateAuthorityControls(report);
        updateDisputeButtons(report);
    }

    private void renderHeroMedia(@NonNull ReportData report, @NonNull ReportStatus status) {
        String videoUrl = report.getVideoUrl();
        String photoUrl = report.getPhotoUrl();
        boolean hasVideo = !TextUtils.isEmpty(videoUrl);
        boolean hasPhoto = !TextUtils.isEmpty(photoUrl);
        boolean hasAnyMedia = hasVideo || hasPhoto;

        updateHeroDimensionsForMedia(hasAnyMedia);
        applyFloatingControlsTheme(hasAnyMedia);

        if (!hasAnyMedia) {
            releaseInlineMediaPlayer();
            textureHeroVideo.setVisibility(View.GONE);
            ivHeroPhoto.setImageDrawable(null);
            ivHeroPhoto.setVisibility(View.GONE);
            progressMediaLoading.setVisibility(View.GONE);
            viewHeroTopScrim.setVisibility(View.GONE);
            viewHeroBottomScrim.setVisibility(View.GONE);
            pillVideoIndicator.setVisibility(View.GONE);
            btnToggleMute.setVisibility(View.GONE);
            viewHeroTouchArea.setClickable(false);
            viewHeroTouchArea.setFocusable(false);
            viewHeroTouchArea.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            layoutHeroMedia.setBackgroundColor(resolveNoMediaBackdropColor(status));
            return;
        }

        viewHeroTouchArea.setClickable(false);
        viewHeroTouchArea.setFocusable(false);
        viewHeroTouchArea.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        layoutHeroMedia.setBackgroundColor(Color.parseColor("#0F172A"));
        ivHeroPhoto.setVisibility(View.VISIBLE);
        viewHeroTopScrim.setVisibility(View.VISIBLE);
        viewHeroBottomScrim.setVisibility(View.VISIBLE);
        if (!hasVideo) {
            btnToggleMute.setVisibility(View.GONE);
        }
        pillVideoIndicator.setVisibility(hasVideo ? View.VISIBLE : View.GONE);

        if (hasPhoto) {
            loadRemotePhoto(photoUrl);
        } else {
            ivHeroPhoto.setImageDrawable(null);
            if (!hasVideo) {
                progressMediaLoading.setVisibility(View.GONE);
            }
        }

        if (hasVideo) {
            textureHeroVideo.setVisibility(View.VISIBLE);
            if (isResumed() && textureHeroVideo.isAvailable()) {
                startInlineVideoIfReady(videoUrl);
            } else {
                activeVideoUrl = videoUrl;
            }
        } else {
            releaseInlineMediaPlayer();
            textureHeroVideo.setVisibility(View.GONE);
        }
    }

    private void updateHeroDimensionsForMedia(boolean hasAnyMedia) {
        if (layoutHeroMedia == null || viewHeroTouchArea == null || viewContentBackdrop == null) return;

        int targetHeroHeight = hasAnyMedia
                ? dpToPx(HERO_MEDIA_HEIGHT_DP)
                : Math.max(dpToPx(HERO_NO_MEDIA_HEIGHT_DP), statusBarTopPx + dpToPx(96));
        int targetOverlap = dpToPx(hasAnyMedia ? HERO_MEDIA_OVERLAP_DP : HERO_NO_MEDIA_OVERLAP_DP);
        int targetTouchHeight = Math.max(0, targetHeroHeight - targetOverlap);

        ViewGroup.LayoutParams heroLp = layoutHeroMedia.getLayoutParams();
        if (heroLp != null && heroLp.height != targetHeroHeight) {
            heroLp.height = targetHeroHeight;
            layoutHeroMedia.setLayoutParams(heroLp);
        }

        ViewGroup.LayoutParams touchLp = viewHeroTouchArea.getLayoutParams();
        if (touchLp != null && touchLp.height != targetTouchHeight) {
            touchLp.height = targetTouchHeight;
            viewHeroTouchArea.setLayoutParams(touchLp);
        }

        ViewGroup.MarginLayoutParams backdropLp = (ViewGroup.MarginLayoutParams) viewContentBackdrop.getLayoutParams();
        if (backdropLp != null && backdropLp.topMargin != targetOverlap) {
            backdropLp.topMargin = targetOverlap;
            viewContentBackdrop.setLayoutParams(backdropLp);
        }
    }

    private void applyFloatingControlsTheme(boolean overMedia) {
        int bgColor = overMedia
                ? Color.parseColor("#8C0F172A")
                : ContextCompat.getColor(requireContext(), R.color.surface);
        int iconColor = overMedia
                ? Color.WHITE
                : ContextCompat.getColor(requireContext(), R.color.on_surface);
        int strokeColor = overMedia
                ? Color.parseColor("#33FFFFFF")
                : ContextCompat.getColor(requireContext(), R.color.outline_variant);

        styleFloatingButton(btnBack, bgColor, iconColor, strokeColor);
        styleFloatingButton(btnToggleMute, bgColor, iconColor, strokeColor);
        styleFloatingButton(btnRefreshDetail, bgColor, iconColor, strokeColor);
    }

    private void styleFloatingButton(@NonNull MaterialButton button, int bgColor, int iconColor, int strokeColor) {
        button.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        button.setIconTint(ColorStateList.valueOf(iconColor));
        button.setStrokeColor(ColorStateList.valueOf(strokeColor));
    }

    private int resolveNoMediaBackdropColor(@NonNull ReportStatus status) {
        switch (status) {
            case REJECTED:
                return Color.parseColor("#FEE2E2");
            case SUBSIDING:
                return ContextCompat.getColor(requireContext(), R.color.primary_container);
            case VERIFIED:
            case RESOLVED:
                return ContextCompat.getColor(requireContext(), R.color.secondary_container);
            case PENDING_VERIFICATION:
            default:
                return ContextCompat.getColor(requireContext(), R.color.tertiary_container);
        }
    }

    private void startInlineVideoIfReady(@NonNull String videoUrl) {
        if (!isAdded() || textureHeroVideo == null || !textureHeroVideo.isAvailable()) return;

        if (videoUrl.equals(activeVideoUrl) && inlineMediaPlayer != null) {
            if (isVideoPrepared) {
                try {
                    inlineMediaPlayer.setLooping(true);
                    if (!inlineMediaPlayer.isPlaying()) {
                        inlineMediaPlayer.start();
                    }
                    revealVideoTexture();
                } catch (IllegalStateException ignored) {
                }
                return;
            }
            if (isVideoPreparing) {
                return;
            }
        }

        releaseInlineMediaPlayer();
        if (btnToggleMute != null) {
            btnToggleMute.setVisibility(View.GONE);
        }
        activeVideoUrl = videoUrl;
        isVideoPreparing = true;
        isVideoPrepared = false;
        textureHeroVideo.setAlpha(0f);

        if (loadedPhotoBitmap == null) {
            progressMediaLoading.setVisibility(View.VISIBLE);
        }

        SurfaceTexture surfaceTexture = textureHeroVideo.getSurfaceTexture();
        if (surfaceTexture == null) {
            isVideoPreparing = false;
            return;
        }

        final MediaPlayer player = new MediaPlayer();
        inlineMediaPlayer = player;
        inlineVideoSurface = new Surface(surfaceTexture);

        try {
            player.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                    .build());
            player.setSurface(inlineVideoSurface);
            player.setDataSource(requireContext(), Uri.parse(videoUrl));
            player.setLooping(true);

            player.setOnVideoSizeChangedListener((mp, width, height) -> {
                if (!isAdded() || mp != inlineMediaPlayer) return;
                lastVideoWidth = width;
                lastVideoHeight = height;
                applyVideoCenterCrop(width, height);
            });

            player.setOnInfoListener((mp, what, extra) -> {
                if (!isAdded() || mp != inlineMediaPlayer) return false;
                if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                    mainHandler.removeCallbacks(videoRevealFallbackRunnable);
                    revealVideoTexture();
                }
                return false;
            });

            player.setOnCompletionListener(mp -> {
                if (!isAdded() || mp != inlineMediaPlayer || !isResumed()) return;
                try {
                    mp.seekTo(0);
                    mp.start();
                } catch (IllegalStateException ignored) {
                    String url = activeVideoUrl;
                    if (!TextUtils.isEmpty(url)) {
                        releaseInlineMediaPlayer();
                        startInlineVideoIfReady(url);
                    }
                }
            });

            player.setOnPreparedListener(mp -> {
                if (!isAdded() || mp != inlineMediaPlayer || !isResumed()) {
                    releaseInlineMediaPlayer();
                    return;
                }
                isVideoPreparing = false;
                isVideoPrepared = true;
                lastVideoWidth = mp.getVideoWidth();
                lastVideoHeight = mp.getVideoHeight();
                applyVideoCenterCrop(lastVideoWidth, lastVideoHeight);

                float volume = isVideoMuted ? 0f : 1f;
                mp.setVolume(volume, volume);
                mp.setLooping(true);
                mp.start();
                boolean hasAudioTrack = false;
                try {
                    MediaPlayer.TrackInfo[] tracks = mp.getTrackInfo();
                    if (tracks != null) {
                        for (MediaPlayer.TrackInfo track : tracks) {
                            if (track != null
                                    && track.getTrackType() == MediaPlayer.TrackInfo.MEDIA_TRACK_TYPE_AUDIO) {
                                hasAudioTrack = true;
                                break;
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
                if (btnToggleMute != null) {
                    btnToggleMute.setVisibility(hasAudioTrack ? View.VISIBLE : View.GONE);
                }
                if (progressMediaLoading != null) {
                    progressMediaLoading.setVisibility(View.GONE);
                }
                mainHandler.removeCallbacks(videoRevealFallbackRunnable);
                mainHandler.postDelayed(videoRevealFallbackRunnable, 350L);
            });

            player.setOnErrorListener((mp, what, extra) -> {
                if (!isAdded() || mp != inlineMediaPlayer) return true;
                isVideoPreparing = false;
                isVideoPrepared = false;
                if (progressMediaLoading != null) {
                    progressMediaLoading.setVisibility(View.GONE);
                }
                releaseInlineMediaPlayer();
                if (btnToggleMute != null) {
                    btnToggleMute.setVisibility(View.GONE);
                }
                return true;
            });

            player.prepareAsync();
        } catch (Exception e) {
            isVideoPreparing = false;
            if (progressMediaLoading != null) {
                progressMediaLoading.setVisibility(View.GONE);
            }
            releaseInlineMediaPlayer();
        }
    }

    private void revealVideoTexture() {
        if (textureHeroVideo == null) return;
        if (progressMediaLoading != null) {
            progressMediaLoading.setVisibility(View.GONE);
        }
        if (textureHeroVideo.getAlpha() < 1f) {
            textureHeroVideo.animate().alpha(1f).setDuration(220L).start();
        }
    }

    private void applyVideoCenterCrop(int videoWidth, int videoHeight) {
        if (textureHeroVideo == null || videoWidth <= 0 || videoHeight <= 0) return;
        int viewWidth = textureHeroVideo.getWidth();
        int viewHeight = textureHeroVideo.getHeight();
        if (viewWidth <= 0 || viewHeight <= 0) return;

        float viewRatio = (float) viewWidth / viewHeight;
        float videoRatio = (float) videoWidth / videoHeight;

        float scaleX = 1f;
        float scaleY = 1f;
        if (videoRatio > viewRatio) {
            scaleX = videoRatio / viewRatio;
        } else {
            scaleY = viewRatio / videoRatio;
        }

        Matrix matrix = new Matrix();
        matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f);
        textureHeroVideo.setTransform(matrix);
    }

    private void toggleVideoMute() {
        isVideoMuted = !isVideoMuted;
        if (inlineMediaPlayer != null && isVideoPrepared) {
            try {
                float vol = isVideoMuted ? 0f : 1f;
                inlineMediaPlayer.setVolume(vol, vol);
            } catch (IllegalStateException ignored) {
            }
        }
        updateMuteButtonIcon();
    }

    private void updateMuteButtonIcon() {
        if (btnToggleMute == null) return;
        if (isVideoMuted) {
            btnToggleMute.setIcon(new CrispIconDrawable(dpToPx(20)));
        } else {
            btnToggleMute.setIconResource(R.drawable.ic_audio);
        }
    }

    private void releaseInlineMediaPlayer() {
        mainHandler.removeCallbacks(videoRevealFallbackRunnable);
        isVideoPrepared = false;
        isVideoPreparing = false;
        activeVideoUrl = null;

        if (inlineMediaPlayer != null) {
            try {
                inlineMediaPlayer.setOnPreparedListener(null);
                inlineMediaPlayer.setOnCompletionListener(null);
                inlineMediaPlayer.setOnInfoListener(null);
                inlineMediaPlayer.setOnErrorListener(null);
                inlineMediaPlayer.setOnVideoSizeChangedListener(null);
                if (inlineMediaPlayer.isPlaying()) {
                    inlineMediaPlayer.stop();
                }
            } catch (IllegalStateException ignored) {
            }
            try {
                inlineMediaPlayer.reset();
            } catch (Exception ignored) {
            }
            try {
                inlineMediaPlayer.release();
            } catch (Exception ignored) {
            }
            inlineMediaPlayer = null;
        }
        if (inlineVideoSurface != null) {
            inlineVideoSurface.release();
            inlineVideoSurface = null;
        }
        if (textureHeroVideo != null) {
            textureHeroVideo.animate().cancel();
            textureHeroVideo.setAlpha(0f);
        }
        if (btnToggleMute != null) {
            btnToggleMute.setVisibility(View.GONE);
        }
    }

    private void loadRemotePhoto(@NonNull String url) {
        if (url.equals(loadedPhotoUrl) && loadedPhotoBitmap != null) {
            ivHeroPhoto.setImageBitmap(loadedPhotoBitmap);
            progressMediaLoading.setVisibility(View.GONE);
            return;
        }
        if (url.equals(loadedPhotoUrl) && activePhotoCall != null && !activePhotoCall.isCanceled()) {
            return;
        }

        if (activePhotoCall != null) {
            activePhotoCall.cancel();
        }
        loadedPhotoUrl = url;
        loadedPhotoBitmap = null;
        ivHeroPhoto.setImageDrawable(null);
        progressMediaLoading.setVisibility(View.VISIBLE);

        Request request = new Request.Builder().url(url).build();
        activePhotoCall = httpClient.newCall(request);
        activePhotoCall.enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                if (call.isCanceled()) return;
                mainHandler.post(() -> {
                    if (!isAdded() || progressMediaLoading == null) return;
                    if (!isVideoPreparing) {
                        progressMediaLoading.setVisibility(View.GONE);
                    }
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                Bitmap decoded = null;
                try (ResponseBody body = response.body()) {
                    if (response.isSuccessful() && body != null) {
                        byte[] bytes = body.bytes();
                        decoded = decodeSampledBitmap(bytes, 1280);
                    }
                } catch (Exception ignored) {
                }
                final Bitmap result = decoded;
                mainHandler.post(() -> {
                    if (!isAdded() || ivHeroPhoto == null || progressMediaLoading == null) return;
                    if (result != null) {
                        loadedPhotoBitmap = result;
                        ivHeroPhoto.setImageBitmap(result);
                        progressMediaLoading.setVisibility(View.GONE);
                    } else if (!isVideoPreparing) {
                        progressMediaLoading.setVisibility(View.GONE);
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

    private void updateAuthorityControls(@NonNull ReportData report) {
        ReportStatus status = report.getStatusEnum();
        boolean canPostUpdate = canUpdateReport && (status == ReportStatus.VERIFIED || status == ReportStatus.SUBSIDING);
        if (btnPostReportUpdate != null) {
            btnPostReportUpdate.setVisibility(canPostUpdate ? View.VISIBLE : View.GONE);
        }

        boolean canEditSummary = canUpdateReport && (status == ReportStatus.VERIFIED || status == ReportStatus.SUBSIDING || status == ReportStatus.RESOLVED);
        if (btnEditReportSummary != null) {
            btnEditReportSummary.setVisibility(canEditSummary ? View.VISIBLE : View.GONE);
        }

        if (cardModeratorReview == null) return;
        List<ReportDispute> actionable = RadarRepository.filterActionableDisputes(report, loadedDisputes);
        boolean showReviewCard = canUpdateReport && !actionable.isEmpty();
        if (!showReviewCard) {
            cardModeratorReview.setVisibility(View.GONE);
            return;
        }

        cardModeratorReview.setVisibility(View.VISIBLE);
        if (etReviewSummary != null && report.getId() != null && !report.getId().equals(reviewSummarySeededReportId)) {
            reviewSummarySeededReportId = report.getId();
            if (status == ReportStatus.REJECTED) {
                etReviewSummary.setText(!TextUtils.isEmpty(report.getDescription()) ? report.getDescription().trim() : "");
            } else {
                String existingOverview = report.getVerification() != null ? report.getVerification().getOverview() : null;
                if (!TextUtils.isEmpty(existingOverview)) {
                    etReviewSummary.setText(existingOverview.trim());
                } else {
                    etReviewSummary.setText(!TextUtils.isEmpty(report.getDescription()) ? report.getDescription().trim() : "");
                }
            }
        }
        int disputeCount = actionable.size();
        if (status == ReportStatus.REJECTED) {
            tvReviewSummary.setText(disputeCount + (disputeCount == 1 ? " appeal" : " appeals") + " submitted for this rejected report.");
            btnReviewApprove.setText("Approve & Publish");
            btnReviewReject.setText("Keep Rejected");
        } else {
            tvReviewSummary.setText(disputeCount + (disputeCount == 1 ? " dispute" : " disputes") + " submitted for this report.");
            btnReviewApprove.setText("Mark Resolved");
            btnReviewReject.setText("Reject & Hide");
        }

        layoutReviewDisputesContainer.removeAllViews();
        layoutReviewDisputesContainer.setVisibility(View.VISIBLE);
        for (ReportDispute dispute : actionable) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.VERTICAL);
            row.setBackgroundResource(R.drawable.bg_dialog_rounded);
            row.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.background)));
            row.setPadding(dpToPx(12), dpToPx(10), dpToPx(12), dpToPx(10));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dpToPx(8);
            row.setLayoutParams(lp);

            TextView tvReason = new TextView(requireContext());
            tvReason.setText(dispute.getDisplayReason());
            tvReason.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
            tvReason.setTextSize(13f);
            tvReason.setTypeface(tvReason.getTypeface(), android.graphics.Typeface.BOLD);
            row.addView(tvReason);

            if (!TextUtils.isEmpty(dispute.getNote())) {
                TextView tvNote = new TextView(requireContext());
                tvNote.setText(dispute.getNote());
                tvNote.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface_variant));
                tvNote.setTextSize(12.5f);
                LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                noteLp.topMargin = dpToPx(2);
                tvNote.setLayoutParams(noteLp);
                row.addView(tvNote);
            }

            String ago = formatElapsedAgo(dispute.getCreatedAt());
            if (!TextUtils.isEmpty(ago)) {
                TextView tvTime = new TextView(requireContext());
                tvTime.setText("Submitted " + ago);
                tvTime.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface_variant));
                tvTime.setTextSize(11.5f);
                LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                timeLp.topMargin = dpToPx(3);
                tvTime.setLayoutParams(timeLp);
                row.addView(tvTime);
            }

            layoutReviewDisputesContainer.addView(row);
        }

        btnReviewApprove.setEnabled(!isSubmittingReviewAction);
        btnReviewReject.setEnabled(!isSubmittingReviewAction);
        btnReviewApprove.setAlpha(isSubmittingReviewAction ? 0.6f : 1.0f);
        btnReviewReject.setAlpha(isSubmittingReviewAction ? 0.6f : 1.0f);
    }

    private void showPostUpdateBottomSheet(@NonNull ReportData report) {
        if (!isAdded() || !canUpdateReport || TextUtils.isEmpty(reportId)) return;

        if (activeUpdateDialog != null) {
            activeUpdateDialog.dismiss();
            activeUpdateDialog = null;
        }
        if (activeSummaryDialog != null) {
            activeSummaryDialog.dismiss();
            activeSummaryDialog = null;
        }

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        activeUpdateDialog = dialog;
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_report_update, null, false);
        dialog.setContentView(sheetView);
        dialog.setOnDismissListener(d -> {
            if (activeUpdateDialog == dialog) {
                activeUpdateDialog = null;
            }
        });

        MaterialButton btnClose = sheetView.findViewById(R.id.btn_update_close);
        ChipGroup chipGroupStatus = sheetView.findViewById(R.id.chip_group_update_status);
        TextInputEditText etTitle = sheetView.findViewById(R.id.et_update_title);
        TextInputLayout tilDescription = sheetView.findViewById(R.id.til_update_description);
        TextInputEditText etDescription = sheetView.findViewById(R.id.et_update_description);
        TextInputEditText etActorName = sheetView.findViewById(R.id.et_update_actor_name);
        ChipGroup chipGroupRole = sheetView.findViewById(R.id.chip_group_update_role);
        MaterialButton btnSubmit = sheetView.findViewById(R.id.btn_submit_update);

        if (report.getStatusEnum() == ReportStatus.SUBSIDING) {
            chipGroupStatus.check(R.id.chip_update_subsiding);
        } else {
            chipGroupStatus.check(R.id.chip_update_verified);
        }

        String defaultName = resolveSignedInDisplayName();
        if (!TextUtils.isEmpty(defaultName)) {
            etActorName.setText(defaultName);
        }

        chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            boolean isResolved = checkedIds.contains(R.id.chip_update_resolved);
            btnSubmit.setText(isResolved ? "Mark as Resolved" : "Post Update");
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());
        btnSubmit.setOnClickListener(v -> {
            String desc = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
            if (desc.isEmpty()) {
                tilDescription.setError("Please describe the current situation");
                return;
            }
            tilDescription.setError(null);

            int statusChipId = chipGroupStatus.getCheckedChipId();
            ReportStatus targetStatus;
            if (statusChipId == R.id.chip_update_resolved) {
                targetStatus = ReportStatus.RESOLVED;
            } else if (statusChipId == R.id.chip_update_subsiding) {
                targetStatus = ReportStatus.SUBSIDING;
            } else {
                targetStatus = ReportStatus.VERIFIED;
            }

            int roleChipId = chipGroupRole.getCheckedChipId();
            String actorRole;
            if (roleChipId == R.id.chip_role_responder) {
                actorRole = "responder";
            } else if (roleChipId == R.id.chip_role_community) {
                actorRole = "community";
            } else {
                actorRole = "authority";
            }

            String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
            String actorName = etActorName.getText() != null ? etActorName.getText().toString().trim() : "";
            if (actorName.isEmpty()) {
                actorName = !TextUtils.isEmpty(defaultName) ? defaultName : "UM Responder";
            }

            btnSubmit.setEnabled(false);
            btnSubmit.setText("Posting...");

            radarViewModel.postReportUpdate(
                    reportId,
                    targetStatus,
                    title,
                    desc,
                    actorName,
                    actorRole,
                    new ReportActionCallback() {
                        @Override
                        public void onSuccess() {
                            if (!isAdded() || getView() == null) return;
                            Toast.makeText(requireContext(),
                                    targetStatus == ReportStatus.RESOLVED
                                            ? "Incident marked as resolved."
                                            : "Activity update posted.",
                                    Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        }

                        @Override
                        public void onError(@NonNull String message) {
                            if (!isAdded() || getView() == null) return;
                            btnSubmit.setEnabled(true);
                            btnSubmit.setText(targetStatus == ReportStatus.RESOLVED
                                    ? "Mark as Resolved" : "Post Update");
                            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                        }
                    });
        });

        dialog.show();
    }

    private void handleReviewDecision(boolean approve) {
        if (!isAdded() || !canUpdateReport || currentReport == null || TextUtils.isEmpty(reportId) || isSubmittingReviewAction) {
            return;
        }

        ReportStatus currentStatus = currentReport.getStatusEnum();
        String note = etReviewNote != null && etReviewNote.getText() != null ? etReviewNote.getText().toString().trim() : "";
        String reviewerName = resolveSignedInDisplayName();
        if (TextUtils.isEmpty(reviewerName)) {
            reviewerName = "UM Reviewer";
        }

        ReportStatus targetStatus;
        boolean publicVisible;
        String title;
        String resolvedNote;

        if (currentStatus == ReportStatus.REJECTED) {
            if (approve) {
                targetStatus = ReportStatus.VERIFIED;
                publicVisible = true;
                title = "Approved on Review";
                resolvedNote = !note.isEmpty() ? note : "Report approved after manual review.";
            } else {
                targetStatus = ReportStatus.REJECTED;
                publicVisible = false;
                title = "Rejection Upheld";
                resolvedNote = !note.isEmpty() ? note : "Rejection upheld after manual review.";
            }
        } else {
            if (approve) {
                targetStatus = ReportStatus.RESOLVED;
                publicVisible = true;
                title = "Resolved After Review";
                resolvedNote = !note.isEmpty() ? note : "Hazard marked resolved after dispute review.";
            } else {
                targetStatus = ReportStatus.REJECTED;
                publicVisible = false;
                title = "Hidden After Dispute Review";
                resolvedNote = !note.isEmpty() ? note : "Report hidden following dispute review.";
            }
        }

        String updatedSummary = etReviewSummary != null && etReviewSummary.getText() != null ? etReviewSummary.getText().toString().trim() : "";

        isSubmittingReviewAction = true;
        updateAuthorityControls(currentReport);

        radarViewModel.reviewReportDecision(
                reportId,
                targetStatus,
                publicVisible,
                title,
                resolvedNote,
                updatedSummary,
                reviewerName,
                new ReportActionCallback() {
                    @Override
                    public void onSuccess() {
                        if (!isAdded() || getView() == null) return;
                        isSubmittingReviewAction = false;
                        if (etReviewSummary != null) {
                            etReviewSummary.setText("");
                        }
                        if (etReviewNote != null) {
                            etReviewNote.setText("");
                        }
                        reviewSummarySeededReportId = null;
                        if (currentReport != null) {
                            updateAuthorityControls(currentReport);
                        }
                        Toast.makeText(requireContext(), "Review saved!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(@NonNull String message) {
                        if (!isAdded() || getView() == null) return;
                        isSubmittingReviewAction = false;
                        if (currentReport != null) {
                            updateAuthorityControls(currentReport);
                        }
                        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void showEditSummaryBottomSheet(@NonNull ReportData report) {
        if (!isAdded() || !canUpdateReport || TextUtils.isEmpty(reportId)) return;

        if (activeSummaryDialog != null) {
            activeSummaryDialog.dismiss();
            activeSummaryDialog = null;
        }

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        activeSummaryDialog = dialog;
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_report_summary_edit, null, false);
        dialog.setContentView(sheetView);
        dialog.setOnDismissListener(d -> {
            if (activeSummaryDialog == dialog) {
                activeSummaryDialog = null;
            }
        });

        MaterialButton btnClose = sheetView.findViewById(R.id.btn_summary_close);
        TextInputLayout tilSummary = sheetView.findViewById(R.id.til_edit_summary);
        TextInputEditText etSummary = sheetView.findViewById(R.id.et_edit_summary);
        ChipGroup chipGroupSeverity = sheetView.findViewById(R.id.chip_group_edit_severity);
        MaterialButton btnSave = sheetView.findViewById(R.id.btn_save_summary);

        String existingOverview = report.getVerification() != null ? report.getVerification().getOverview() : null;
        if (!TextUtils.isEmpty(existingOverview)) {
            etSummary.setText(existingOverview.trim());
        } else if (!TextUtils.isEmpty(report.getDescription())) {
            etSummary.setText(report.getDescription().trim());
        }

        String sev = report.getSeverity() != null ? report.getSeverity().trim().toLowerCase(Locale.US) : "moderate";
        if ("high".equals(sev)) {
            chipGroupSeverity.check(R.id.chip_edit_severity_high);
        } else if ("low".equals(sev)) {
            chipGroupSeverity.check(R.id.chip_edit_severity_low);
        } else {
            chipGroupSeverity.check(R.id.chip_edit_severity_moderate);
        }

        btnClose.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String summaryText = etSummary.getText() != null ? etSummary.getText().toString().trim() : "";
            if (summaryText.isEmpty()) {
                tilSummary.setError("Please enter a summary");
                return;
            }
            tilSummary.setError(null);

            int sevChipId = chipGroupSeverity.getCheckedChipId();
            String selectedSeverity;
            if (sevChipId == R.id.chip_edit_severity_high) {
                selectedSeverity = "high";
            } else if (sevChipId == R.id.chip_edit_severity_low) {
                selectedSeverity = "low";
            } else {
                selectedSeverity = "moderate";
            }

            btnSave.setEnabled(false);
            btnSave.setText("Saving...");

            radarViewModel.updateReportSummary(
                    reportId,
                    summaryText,
                    selectedSeverity,
                    new ReportActionCallback() {
                        @Override
                        public void onSuccess() {
                            if (!isAdded() || getView() == null) return;
                            Toast.makeText(requireContext(), "Summary updated.", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        }

                        @Override
                        public void onError(@NonNull String message) {
                            if (!isAdded() || getView() == null) return;
                            btnSave.setEnabled(true);
                            btnSave.setText("Save Summary");
                            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                        }
                    });
        });

        dialog.show();
    }

    @NonNull
    private String resolveSignedInDisplayName() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            return "";
        }
        if (!TextUtils.isEmpty(user.getDisplayName())) {
            return user.getDisplayName().trim();
        }
        String email = user.getEmail();
        if (!TextUtils.isEmpty(email) && email.contains("@")) {
            return email.substring(0, email.indexOf('@'));
        }
        return "UM Responder";
    }

    private void renderPrimarySummaryCard(@NonNull ReportData report, @NonNull ReportStatus status, boolean isMine) {
        bindStatusHeader(report, status);

        tvHazardTitle.setText(report.getHazardTypeEnum().getDisplayName());

        ReportLocation loc = report.getLocation();
        String locationLabel = formatLocationSubtitle(loc);
        tvLocationSubtitle.setText(locationLabel);

        boolean hasCoords = loc != null && (loc.getLatitude() != 0.0 || loc.getLongitude() != 0.0);
        if (hasCoords) {
            int iconColor = ContextCompat.getColor(requireContext(), R.color.on_surface_variant);
            int textColor = ContextCompat.getColor(requireContext(), R.color.on_surface);
            ivLocationIcon.setImageTintList(ColorStateList.valueOf(iconColor));
            tvLocationSubtitle.setTextColor(textColor);
            ivLocationChevron.setVisibility(View.VISIBLE);
            layoutLocationRow.setClickable(true);
            String mapLabel = !TextUtils.isEmpty(loc.getLocationName()) ? loc.getLocationName() : "UM Campus Hazard";
            layoutLocationRow.setOnClickListener(v -> openCoordinatesInMaps(loc.getLatitude(), loc.getLongitude(), mapLabel));
        } else {
            int muted = ContextCompat.getColor(requireContext(), R.color.on_surface_variant);
            ivLocationIcon.setImageTintList(ColorStateList.valueOf(muted));
            tvLocationSubtitle.setTextColor(muted);
            ivLocationChevron.setVisibility(View.GONE);
            layoutLocationRow.setClickable(false);
            layoutLocationRow.setOnClickListener(null);
        }

        List<String> metaParts = new ArrayList<>();
        String reporterName = !TextUtils.isEmpty(report.getReporterName()) ? report.getReporterName().trim() : "UM Member";
        metaParts.add("Reported by " + reporterName);
        String elapsed = formatElapsedAgo(report.getCreatedAt());
        if (!TextUtils.isEmpty(elapsed)) {
            metaParts.add(elapsed);
        }
        if (!TextUtils.isEmpty(report.getReportNumber())) {
            metaParts.add(report.getReportNumber().trim());
        }
        tvReporterMeta.setText(TextUtils.join(" - ", metaParts));

        // da sev | route | depth (flash flood) | confirmed
        bindSeverityStat(report.getSeverity());
        ReportQuestionnaire q = report.getQuestionnaire();
        tvStatRoute.setText(formatRoutePassable(q != null ? q.getRoutePassable() : null));

        if (report.getHazardTypeEnum() == HazardType.FLASH_FLOOD) {
            tvStatThirdLabel.setText("Depth");
            tvStatThirdValue.setText(formatWaterDepth(q != null ? q.getWaterDepth() : null));
        } else {
            tvStatThirdLabel.setText("Confirmed");
            tvStatThirdValue.setText(String.valueOf(report.getVerificationCount()));
        }

        renderPrimaryCardBody(report, status, isMine);
    }

    private void bindStatusHeader(@NonNull ReportData report, @NonNull ReportStatus status) {
        int bg;
        int fg;
        if (status == ReportStatus.REJECTED) {
            bg = Color.parseColor("#FEE2E2");
            fg = Color.parseColor("#991B1B");
        } else {
            bg = ContextCompat.getColor(requireContext(), R.color.background);
            fg = ContextCompat.getColor(requireContext(), R.color.on_surface_variant);
        }
        progressPendingAi.setVisibility(status == ReportStatus.PENDING_VERIFICATION ? View.VISIBLE : View.GONE);
        boolean isManualVerified = status == ReportStatus.VERIFIED && report.getVerification() != null && report.getVerification().isManualReview();
        tvStatusPill.setText(isManualVerified ? "Manually Verified" : status.getDisplayName());
        tvStatusPill.setBackgroundTintList(ColorStateList.valueOf(bg));
        tvStatusPill.setTextColor(fg);
    }

    private void bindSeverityStat(@Nullable String rawSeverity) {
        String norm = rawSeverity != null ? rawSeverity.trim().toLowerCase(Locale.US) : "moderate";
        switch (norm) {
            case "high":
                tvStatSeverity.setText("High");
                break;
            case "low":
                tvStatSeverity.setText("Low");
                break;
            case "moderate":
            default:
                tvStatSeverity.setText("Moderate");
                break;
        }
        tvStatSeverity.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
    }

    private void renderPrimaryCardBody(@NonNull ReportData report, @NonNull ReportStatus status, boolean isMine) {
        tvPendingNote.setVisibility(View.GONE);
        layoutRejectedCallout.setVisibility(View.GONE);
        btnAppealRejection.setVisibility(View.GONE);
        tvAiOverview.setVisibility(View.GONE);
        chipGroupDetectedHazards.setVisibility(View.GONE);
        chipGroupDetectedHazards.removeAllViews();
        tvAiMeta.setVisibility(View.GONE);
        tvAiDisclaimer.setVisibility(View.GONE);
        tvRejectedAiDisclaimer.setVisibility(View.GONE);
        layoutReporterNotes.setVisibility(View.GONE);

        ReportAiVerification verification = report.getVerification();
        boolean isManualReview = verification != null && verification.isManualReview();
        String description = report.getDescription() != null ? report.getDescription().trim() : "";
        boolean hasBody = false;

        if (status == ReportStatus.PENDING_VERIFICATION) {
            tvPendingNote.setVisibility(View.VISIBLE);
            hasBody = true;
            if (!description.isEmpty()) {
                tvReporterNotes.setText(description);
                layoutReporterNotes.setVisibility(View.VISIBLE);
            }
        } else if (status == ReportStatus.REJECTED) {
            layoutRejectedCallout.setVisibility(View.VISIBLE);
            hasBody = true;
            tvRejectedTitle.setText(isManualReview ? "Rejected after manual review" : "Not passed by AI prescreening");

            String reason = verification != null && !TextUtils.isEmpty(verification.getRejectionReason()) ? verification.getRejectionReason().trim() : "";
            String overview = verification != null && !TextUtils.isEmpty(verification.getOverview()) ? verification.getOverview().trim() : "";

            String combinedReason;
            if (!reason.isEmpty() && !overview.isEmpty() && !reason.equalsIgnoreCase(overview)) {
                combinedReason = reason + "\n\n" + overview;
            } else if (!reason.isEmpty()) {
                combinedReason = reason;
            } else if (!overview.isEmpty()) {
                combinedReason = overview;
            } else {
                combinedReason = "AI prescreening could not confirm a hazard from the submitted footage.";
            }
            tvRejectedReason.setText(combinedReason);

            String aiMeta = buildAiMetaLine(report, verification);
            if (!TextUtils.isEmpty(aiMeta)) {
                tvRejectedAiMeta.setText(aiMeta);
                tvRejectedAiMeta.setVisibility(View.VISIBLE);
            } else {
                tvRejectedAiMeta.setVisibility(View.GONE);
            }
            tvRejectedAiDisclaimer.setVisibility(isManualReview ? View.GONE : View.VISIBLE);

            if (isMine) {
                btnAppealRejection.setVisibility(View.VISIBLE);
            }

            if (!description.isEmpty() && !description.equalsIgnoreCase(reason) && !description.equalsIgnoreCase(overview)) {
                tvReporterNotes.setText(description);
                layoutReporterNotes.setVisibility(View.VISIBLE);
            }
        } else {
            // three status: verified, subsiding, resolved
            String overview = verification != null && !TextUtils.isEmpty(verification.getOverview()) ? verification.getOverview().trim() : "";
            if (!overview.isEmpty()) {
                tvAiOverview.setText(overview);
                tvAiOverview.setVisibility(View.VISIBLE);
                hasBody = true;
            }

            List<String> hazards = verification != null ? verification.getDetectedHazards() : null;
            if (hazards != null && !hazards.isEmpty()) {
                int bg = ContextCompat.getColor(requireContext(), R.color.background);
                int stroke = ContextCompat.getColor(requireContext(), R.color.outline_variant);
                int fg = ContextCompat.getColor(requireContext(), R.color.on_surface_variant);
                int added = 0;
                for (String label : hazards) {
                    if (TextUtils.isEmpty(label)) continue;
                    Chip chip = new Chip(requireContext());
                    chip.setText(label.trim());
                    chip.setClickable(false);
                    chip.setCheckable(false);
                    chip.setEnsureMinTouchTargetSize(false);
                    chip.setChipStrokeWidth(dpToPx(1));
                    chip.setChipStrokeColor(ColorStateList.valueOf(stroke));
                    chip.setChipCornerRadius(dpToPx(16));
                    chip.setChipBackgroundColor(ColorStateList.valueOf(bg));
                    chip.setTextColor(fg);
                    chip.setTextSize(11.5f);
                    chipGroupDetectedHazards.addView(chip);
                    added++;
                }
                if (added > 0) {
                    chipGroupDetectedHazards.setVisibility(View.VISIBLE);
                    hasBody = true;
                }
            }

            String aiMeta = buildAiMetaLine(report, verification);
            if (!TextUtils.isEmpty(aiMeta)) {
                tvAiMeta.setText(aiMeta);
                tvAiMeta.setVisibility(View.VISIBLE);
                hasBody = true;
            }

            if (!isManualReview) {
                tvAiDisclaimer.setVisibility(View.VISIBLE);
                hasBody = true;
            }

            if (!description.isEmpty() && !description.equalsIgnoreCase(overview)) {
                tvReporterNotes.setText(description);
                layoutReporterNotes.setVisibility(View.VISIBLE);
                hasBody = true;
            }
        }

        layoutPrimaryBody.setVisibility(hasBody ? View.VISIBLE : View.GONE);
    }

    @Nullable
    private String buildAiMetaLine(@NonNull ReportData report, @Nullable ReportAiVerification verification) {
        Double topScore = report.getConfidenceScore();
        double rawScore = topScore != null
                ? topScore
                : (verification != null ? verification.getConfidenceScore() : 0.0);
        Date verifiedAt = verification != null ? verification.getVerifiedAt() : null;

        List<String> parts = new ArrayList<>();
        boolean isManualReview = verification != null && verification.isManualReview();
        if (isManualReview) {
            parts.add("Manually verified by reviewer");
        } else if (rawScore > 0.0) {
            int pct = (int) Math.round(rawScore <= 1.0 ? rawScore * 100.0 : rawScore);
            parts.add("AI-prescreened (" + pct + "% confidence)");
        } else if (verifiedAt != null) {
            parts.add("AI-prescreened");
        }
        if (verifiedAt != null) {
            String ago = formatElapsedAgo(verifiedAt);
            parts.add("Checked " + (!TextUtils.isEmpty(ago) ? ago : timelineDateFormat.format(verifiedAt)));
        }
        return parts.isEmpty() ? null : TextUtils.join(" - ", parts);
    }

    private boolean isStatusVoteEligible(@NonNull ReportData report, @NonNull ReportStatus status) {
        if (status != ReportStatus.VERIFIED && status != ReportStatus.SUBSIDING) {
            return false;
        }
        Date baseTime = getStatusCheckBaseTime(report);
        if (baseTime == null) {
            return false;
        }
        long elapsedMs = System.currentTimeMillis() - baseTime.getTime();
        return elapsedMs >= STATUS_CHECK_DELAY_MS;
    }

    @Nullable
    private Date getStatusCheckBaseTime(@NonNull ReportData report) {
        if (report.getVerification() != null && report.getVerification().getVerifiedAt() != null) {
            return report.getVerification().getVerifiedAt();
        }
        return report.getCreatedAt();
    }

    private void renderStatusVoteCard(@NonNull ReportData report, @NonNull ReportStatus status) {
        if (!isStatusVoteEligible(report, status)) {
            cardStatusVote.setVisibility(View.GONE);
            removeStatusVotesListener();
            return;
        }

        cardStatusVote.setVisibility(View.VISIBLE);
        Date displayTime = report.getCreatedAt() != null
                ? report.getCreatedAt()
                : getStatusCheckBaseTime(report);
        String ago = formatElapsedAgo(displayTime);
        if (!TextUtils.isEmpty(ago)) {
            tvVoteSubtitle.setText("Reported " + ago + " — help others on campus by voting on current conditions.");
        } else {
            tvVoteSubtitle.setText("Help others on campus by voting on current conditions.");
        }

        startStatusVotesListener(false);
        bindStatusVoteSummary(latestVoteSummary);
    }

    private void startStatusVotesListener(boolean forceRestart) {
        if (TextUtils.isEmpty(reportId)) return;
        if (!forceRestart && statusVotesListener != null && reportId.equals(statusVotesReportId)) {
            return;
        }
        removeStatusVotesListener();
        statusVotesReportId = reportId;
        statusVotesListener = radarViewModel.listenToStatusVotes(reportId, summary -> {
            if (!isAdded() || cardStatusVote == null) return;
            latestVoteSummary = summary;
            bindStatusVoteSummary(summary);
        });
    }

    private void removeStatusVotesListener() {
        if (statusVotesListener != null) {
            statusVotesListener.remove();
            statusVotesListener = null;
        }
        statusVotesReportId = null;
    }

    private void bindStatusVoteSummary(@NonNull ReportStatusVoteSummary summary) {
        if (cardStatusVote == null || !isAdded()) return;

        int stillCount = summary.getStillThereCount();
        int subsidedCount = summary.getSubsidedCount();
        int total = summary.getTotalVotes();

        btnVoteStillThere.setText(stillCount > 0 ? "Still There (" + stillCount + ")" : "Still There");
        btnVoteSubsided.setText(subsidedCount > 0 ? "Subsided (" + subsidedCount + ")" : "Subsided");

        if (total > 0) {
            int stillPct = (int) Math.round((stillCount * 100.0) / total);
            int subsidedPct = 100 - stillPct;
            progressVoteSplit.setProgress(stillPct);
            tvVoteSplitStill.setText(stillPct + "% Still there");
            tvVoteSplitSubsided.setText(subsidedPct + "% Subsided - " + total + (total == 1 ? " vote" : " votes"));
            layoutVoteSplit.setVisibility(View.VISIBLE);
        } else {
            layoutVoteSplit.setVisibility(View.GONE);
        }

        boolean isSignedIn = getSignedInUid() != null;
        boolean hasVoted = summary.hasCurrentUserVoted();
        String userVote = summary.getCurrentUserVote();

        int surface = ContextCompat.getColor(requireContext(), R.color.surface);
        int onSurface = ContextCompat.getColor(requireContext(), R.color.on_surface);
        int outline = ContextCompat.getColor(requireContext(), R.color.outline_variant);

        if (isSubmittingStatusVote) {
            applyVoteButtonStyle(btnVoteStillThere, surface, onSurface, outline, false, 0.6f);
            applyVoteButtonStyle(btnVoteSubsided, surface, onSurface, outline, false, 0.6f);
            tvVoteFeedback.setText("Submitting your vote...");
            tvVoteFeedback.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface_variant));
            tvVoteFeedback.setVisibility(View.VISIBLE);
            btnVoteSignIn.setVisibility(View.GONE);
            return;
        }

        if (!isSignedIn) {
            applyVoteButtonStyle(btnVoteStillThere, surface, onSurface, outline, false, 0.55f);
            applyVoteButtonStyle(btnVoteSubsided, surface, onSurface, outline, false, 0.55f);
            tvVoteFeedback.setText("Sign in with your UM account to vote.");
            tvVoteFeedback.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface_variant));
            tvVoteFeedback.setVisibility(View.VISIBLE);
            btnVoteSignIn.setVisibility(View.VISIBLE);
            return;
        }

        btnVoteSignIn.setVisibility(View.GONE);

        if (hasVoted) {
            boolean votedStill = ReportStatusVoteSummary.VOTE_STILL_THERE.equals(userVote);
            int selectedBg = ContextCompat.getColor(requireContext(), R.color.primary_container);
            int selectedFg = ContextCompat.getColor(requireContext(), R.color.on_primary_container);
            int selectedStroke = ContextCompat.getColor(requireContext(), R.color.primary);
            int neutralFg = ContextCompat.getColor(requireContext(), R.color.on_surface_variant);
            if (votedStill) {
                applyVoteButtonStyle(btnVoteStillThere, selectedBg, selectedFg, selectedStroke, false, 1.0f);
                applyVoteButtonStyle(btnVoteSubsided, surface, onSurface, outline, false, 0.55f);
                tvVoteFeedback.setText("You voted: Still There");
            } else {
                applyVoteButtonStyle(btnVoteStillThere, surface, onSurface, outline, false, 0.55f);
                applyVoteButtonStyle(btnVoteSubsided, selectedBg, selectedFg, selectedStroke, false, 1.0f);
                tvVoteFeedback.setText("You voted: Subsided");
            }
            tvVoteFeedback.setTextColor(neutralFg);
            tvVoteFeedback.setVisibility(View.VISIBLE);
        } else {
            applyVoteButtonStyle(btnVoteStillThere, surface, onSurface, outline, true, 1.0f);
            applyVoteButtonStyle(btnVoteSubsided, surface, onSurface, outline, true, 1.0f);
            tvVoteFeedback.setVisibility(View.GONE);
        }
    }

    private void applyVoteButtonStyle(@NonNull MaterialButton button, int bgColor, int textColor, int strokeColor, boolean enabled, float alpha) {
        button.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        button.setTextColor(textColor);
        button.setStrokeColor(ColorStateList.valueOf(strokeColor));
        button.setEnabled(enabled);
        button.setAlpha(alpha);
    }

    private void handleStatusVoteClick(@NonNull String vote) {
        if (!isAdded() || TextUtils.isEmpty(reportId) || isSubmittingStatusVote) return;
        if (getSignedInUid() == null) {
            Toast.makeText(requireContext(), "Sign in with your UM account to vote.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (latestVoteSummary.hasCurrentUserVoted()) {
            return;
        }

        isSubmittingStatusVote = true;
        bindStatusVoteSummary(latestVoteSummary);

        radarViewModel.submitStatusVote(reportId, vote, new ReportActionCallback() {
            @Override
            public void onSuccess() {
                if (!isAdded() || getView() == null) return;
                isSubmittingStatusVote = false;

                if (!latestVoteSummary.hasCurrentUserVoted()) {
                    int nextStill = latestVoteSummary.getStillThereCount() + (ReportStatusVoteSummary.VOTE_STILL_THERE.equals(vote) ? 1 : 0);
                    int nextSubsided = latestVoteSummary.getSubsidedCount() + (ReportStatusVoteSummary.VOTE_SUBSIDED.equals(vote) ? 1 : 0);
                    latestVoteSummary = new ReportStatusVoteSummary(nextStill, nextSubsided, vote);
                    startStatusVotesListener(true);
                }
                bindStatusVoteSummary(latestVoteSummary);
                refreshUserDisputeStatus();
            }

            @Override
            public void onError(@NonNull String message) {
                if (!isAdded() || getView() == null) return;
                isSubmittingStatusVote = false;
                bindStatusVoteSummary(latestVoteSummary);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void renderSafeSpotCard(@NonNull ReportData report, @NonNull ReportStatus status) {
        if (status != ReportStatus.VERIFIED && status != ReportStatus.SUBSIDING) {
            cardSafeSpot.setVisibility(View.GONE);
            return;
        }
        SafeSpot spot = report.getNearestSafeSpot();
        if (spot == null || TextUtils.isEmpty(spot.getName())) {
            cardSafeSpot.setVisibility(View.GONE);
            return;
        }

        cardSafeSpot.setVisibility(View.VISIBLE);
        tvSafeSpotName.setText(spot.getName());

        int walkMinutes = spot.getWalkingMinutes();
        if (walkMinutes <= 0 && spot.getDistanceMeters() > 0) {
            walkMinutes = Math.max(1, Math.round(spot.getDistanceMeters() / 80.0f));
        }
        if (walkMinutes > 0) {
            tvSafeSpotDistance.setText(walkMinutes + " min walk");
            tvSafeSpotDistance.setVisibility(View.VISIBLE);
        } else {
            tvSafeSpotDistance.setVisibility(View.GONE);
        }

        if (!TextUtils.isEmpty(spot.getDirectionsNote())) {
            tvSafeSpotDirections.setText(spot.getDirectionsNote());
            tvSafeSpotDirections.setVisibility(View.VISIBLE);
        } else {
            tvSafeSpotDirections.setVisibility(View.GONE);
        }

        boolean hasCoords = spot.getLatitude() != 0.0 || spot.getLongitude() != 0.0;
        btnNavigateSafeSpot.setVisibility(hasCoords ? View.VISIBLE : View.GONE);
        if (hasCoords) {
            btnNavigateSafeSpot.setOnClickListener(v -> openCoordinatesInMaps(spot.getLatitude(), spot.getLongitude(), spot.getName()));
        }
    }

    private void renderActivityCard(@NonNull ReportData report, @NonNull ReportStatus currentStatus) {
        layoutTimelineContainer.removeAllViews();

        List<IncidentTimelineItem> items = buildUnifiedTimeline(report, currentStatus);
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int bottomSpacing = dpToPx(14);

        for (int i = 0; i < items.size(); i++) {
            IncidentTimelineItem item = items.get(i);
            View row = inflater.inflate(R.layout.item_incident_timeline, layoutTimelineContainer, false);

            View dot = row.findViewById(R.id.view_timeline_dot);
            View line = row.findViewById(R.id.view_timeline_line);
            LinearLayout contentCol = row.findViewById(R.id.layout_timeline_content);
            TextView tvTitle = row.findViewById(R.id.tv_timeline_title);
            TextView tvStatus = row.findViewById(R.id.tv_timeline_status);
            TextView tvMeta = row.findViewById(R.id.tv_timeline_meta);
            TextView tvNote = row.findViewById(R.id.tv_timeline_note);

            ReportStatus itemStatus = item.getStatusEnum();
            bindTimelineStyle(dot, tvStatus, itemStatus, item.getActorRole());

            String title = normalizeAiTimelineLabel(item.getTitle());
            tvTitle.setText(!TextUtils.isEmpty(title) ? title : itemStatus.getDisplayName());

            List<String> metaParts = new ArrayList<>();
            String actorName = normalizeAiTimelineLabel(item.getActorName());
            if (!TextUtils.isEmpty(actorName)) {
                metaParts.add(actorName);
            }
            if (item.getTimestamp() != null) {
                metaParts.add(timelineDateFormat.format(item.getTimestamp()));
            }
            if (metaParts.isEmpty()) {
                tvMeta.setVisibility(View.GONE);
            } else {
                tvMeta.setText(TextUtils.join(" - ", metaParts));
                tvMeta.setVisibility(View.VISIBLE);
            }

            if (!TextUtils.isEmpty(item.getNote())) {
                tvNote.setText(item.getNote());
                tvNote.setVisibility(View.VISIBLE);
            } else {
                tvNote.setVisibility(View.GONE);
            }

            boolean isLast = i == items.size() - 1;
            line.setVisibility(isLast ? View.GONE : View.VISIBLE);
            contentCol.setPadding(
                    contentCol.getPaddingLeft(),
                    contentCol.getPaddingTop(),
                    contentCol.getPaddingRight(),
                    isLast ? 0 : bottomSpacing);

            layoutTimelineContainer.addView(row);
        }

        boolean showDispute = currentStatus == ReportStatus.VERIFIED || currentStatus == ReportStatus.SUBSIDING || currentStatus == ReportStatus.RESOLVED;
        layoutDisputeFooter.setVisibility(showDispute ? View.VISIBLE : View.GONE);
    }

    @NonNull
    private List<IncidentTimelineItem> buildUnifiedTimeline(@NonNull ReportData report, @NonNull ReportStatus currentStatus) {
        List<IncidentTimelineItem> raw = report.getTimeline();
        List<IncidentTimelineItem> source = (raw != null && !raw.isEmpty())
                ? raw
                : buildFallbackTimeline(report, currentStatus);

        List<IncidentTimelineItem> unified = new ArrayList<>();
        for (IncidentTimelineItem candidate : source) {
            if (candidate == null) continue;
            if (!containsDuplicateTimelineItem(unified, candidate)) {
                unified.add(candidate);
            }
        }

        boolean includeLatest = currentStatus != ReportStatus.PENDING_VERIFICATION && currentStatus != ReportStatus.REJECTED;
        IncidentUpdate latest = report.getLatestUpdate();
        if (includeLatest && latest != null && !isLatestUpdateAlreadyInTimeline(unified, latest)) {
            IncidentTimelineItem updateItem = new IncidentTimelineItem();
            updateItem.setStep(unified.size() + 1);
            updateItem.setStatus(latest.getStatus());
            updateItem.setTitle("Update #" + Math.max(1, latest.getUpdateNumber()));
            updateItem.setActorName(!TextUtils.isEmpty(latest.getUpdatedByName()) ? latest.getUpdatedByName() : "Campus Update");
            updateItem.setNote(latest.getMessage());
            updateItem.setTimestamp(latest.getUpdatedAt());
            unified.add(updateItem);
        }

        return unified;
    }

    private boolean containsDuplicateTimelineItem(@NonNull List<IncidentTimelineItem> list, @NonNull IncidentTimelineItem candidate) {
        String candTitle = normalizeText(candidate.getTitle());
        String candNote = normalizeText(candidate.getNote());
        ReportStatus candStatus = candidate.getStatusEnum();
        Date candTime = candidate.getTimestamp();

        for (IncidentTimelineItem existing : list) {
            if (existing.getStatusEnum() != candStatus) continue;
            boolean sameTitle = candTitle.equals(normalizeText(existing.getTitle()));
            boolean sameNote = candNote.equals(normalizeText(existing.getNote()));
            boolean closeTime = areTimestampsClose(existing.getTimestamp(), candTime, 10_000L);
            if (sameTitle && sameNote && closeTime) {
                return true;
            }
        }
        return false;
    }

    private boolean isLatestUpdateAlreadyInTimeline(@NonNull List<IncidentTimelineItem> timeline, @NonNull IncidentUpdate latest) {
        String latestMsg = normalizeText(latest.getMessage());
        String updateTag = "update #" + Math.max(1, latest.getUpdateNumber());
        ReportStatus latestStatus = latest.getStatusEnum();
        Date latestTime = latest.getUpdatedAt();

        for (IncidentTimelineItem item : timeline) {
            String itemNote = normalizeText(item.getNote());
            String itemTitle = normalizeText(item.getTitle());
            if (!latestMsg.isEmpty() && latestMsg.equals(itemNote)) {
                return true;
            }
            if (itemTitle.contains(updateTag)) {
                return true;
            }
            if (item.getStatusEnum() == latestStatus && latestTime != null && item.getTimestamp() != null && areTimestampsClose(item.getTimestamp(), latestTime, 60_000L)) {
                return true;
            }
        }
        return false;
    }

    @NonNull
    private List<IncidentTimelineItem> buildFallbackTimeline(@NonNull ReportData report, @NonNull ReportStatus status) {
        List<IncidentTimelineItem> list = new ArrayList<>();

        IncidentTimelineItem submitted = new IncidentTimelineItem();
        submitted.setStep(1);
        submitted.setStatus(ReportStatus.PENDING_VERIFICATION.getValue());
        submitted.setTitle("Report Submitted");
        submitted.setActorName(!TextUtils.isEmpty(report.getReporterName()) ? report.getReporterName() : "UM Reporter");
        submitted.setTimestamp(report.getCreatedAt());
        list.add(submitted);

        if (status != ReportStatus.PENDING_VERIFICATION) {
            IncidentTimelineItem checked = new IncidentTimelineItem();
            checked.setStep(2);
            checked.setStatus(status.getValue());
            boolean isManualReview = report.getVerification() != null && report.getVerification().isManualReview();
            Date checkedTime = report.getVerification() != null && report.getVerification().getVerifiedAt() != null
                    ? report.getVerification().getVerifiedAt()
                    : report.getUpdatedAt();
            checked.setTimestamp(checkedTime);
            if (isManualReview) {
                checked.setActorName("UM Reviewer");
                checked.setActorRole("authority");
                if (status == ReportStatus.REJECTED) {
                    checked.setTitle("Rejected After Manual Review");
                } else if (status == ReportStatus.SUBSIDING) {
                    checked.setTitle("Marked as Subsiding");
                } else if (status == ReportStatus.RESOLVED) {
                    checked.setTitle("Incident Resolved");
                } else {
                    checked.setTitle("Manually Verified");
                }
            } else {
                checked.setActorName("Automated AI Prescreener");
                checked.setActorRole("ai");
                if (status == ReportStatus.REJECTED) {
                    checked.setTitle("Rejected by AI Prescreening");
                } else if (status == ReportStatus.SUBSIDING) {
                    checked.setTitle("Marked as Subsiding");
                } else if (status == ReportStatus.RESOLVED) {
                    checked.setTitle("Incident Resolved");
                } else {
                    checked.setTitle("AI-Prescreened");
                }
            }
            list.add(checked);
        }
        return list;
    }

    @Nullable
    private static String normalizeAiTimelineLabel(@Nullable String text) {
        if (text == null) return null;
        String normalized = text;
        normalized = normalized.replaceAll("(?i)\\bRejected by AI Verification\\b", "Rejected by AI Prescreening");
        normalized = normalized.replaceAll("(?i)\\bVerified by AI\\b", "AI-Prescreened");
        normalized = normalized.replaceAll("(?i)\\bAI[- ]Verified\\b", "AI-Prescreened");
        normalized = normalized.replaceAll("(?i)\\bAutomated AI Verifier\\b", "Automated AI Prescreener");
        normalized = normalized.replaceAll("(?i)\\bAI Verification\\b", "AI Prescreening");
        return normalized;
    }

    private void bindTimelineStyle(@NonNull View dot, @NonNull TextView tvStatus, @NonNull ReportStatus status, @Nullable String actorRole) {
        int bgColor;
        int textColor;
        int dotColor;
        if (status == ReportStatus.REJECTED) {
            bgColor = Color.parseColor("#FEE2E2");
            textColor = Color.parseColor("#991B1B");
            dotColor = Color.parseColor("#DC2626");
        } else {
            bgColor = ContextCompat.getColor(requireContext(), R.color.background);
            textColor = ContextCompat.getColor(requireContext(), R.color.on_surface_variant);
            dotColor = ContextCompat.getColor(requireContext(), R.color.outline);
        }
        dot.setBackgroundTintList(ColorStateList.valueOf(dotColor));
        boolean isManualVerified = status == ReportStatus.VERIFIED && "authority".equalsIgnoreCase(actorRole);
        tvStatus.setText(isManualVerified ? "Manually Verified" : status.getDisplayName());
        tvStatus.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        tvStatus.setTextColor(textColor);
    }

    private void updateDisputeButtons(@NonNull ReportData report) {
        ReportStatus status = report.getStatusEnum();
        String currentUid = getSignedInUid();
        boolean isSignedIn = currentUid != null;
        boolean isMine = isSignedIn && currentUid.equals(report.getReporterUid());

        if (status == ReportStatus.REJECTED) {
            btnAppealRejection.setVisibility(isMine ? View.VISIBLE : View.GONE);
            if (isMine) {
                if (hasUserDisputed) {
                    btnAppealRejection.setEnabled(false);
                    btnAppealRejection.setAlpha(0.6f);
                    btnAppealRejection.setText("Appeal Submitted");
                } else {
                    btnAppealRejection.setEnabled(true);
                    btnAppealRejection.setAlpha(1.0f);
                    btnAppealRejection.setText("Appeal False Rejection");
                }
            }
        } else {
            btnAppealRejection.setVisibility(View.GONE);
        }

        if (status == ReportStatus.RESOLVED) {
            btnDisputeReport.setEnabled(false);
            btnDisputeReport.setAlpha(0.65f);
            btnDisputeReport.setText("Incident Resolved");
        } else if (status == ReportStatus.VERIFIED || status == ReportStatus.SUBSIDING) {
            if (!isSignedIn) {
                btnDisputeReport.setEnabled(true);
                btnDisputeReport.setAlpha(1.0f);
                btnDisputeReport.setText("Sign in to Flag / Dispute");
            } else if (hasUserDisputed) {
                btnDisputeReport.setEnabled(false);
                btnDisputeReport.setAlpha(0.6f);
                btnDisputeReport.setText("Dispute Submitted");
            } else {
                btnDisputeReport.setEnabled(true);
                btnDisputeReport.setAlpha(1.0f);
                btnDisputeReport.setText("Flag / Dispute");
            }
        }
    }

    private void launchGoogleSignIn() {
        if (getContext() == null) return;
        Intent signInIntent = AuthRepository.getInstance().getGoogleSignInIntent(requireContext());
        googleSignInLauncher.launch(signInIntent);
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
                if (!isAdded()) return;
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void onGoogleSignInCompleted(@NonNull FirebaseUser user, boolean replaceLocalData) {
        if (!isAdded()) return;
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
        refreshUserDisputeStatus();
        if (currentReport != null) {
            if (isStatusVoteEligible(currentReport, currentReport.getStatusEnum())) {
                startStatusVotesListener(true);
            }
            renderReport(currentReport);
        }
    }

    private void showDisputeBottomSheet(boolean isAppealMode) {
        if (!isAdded() || TextUtils.isEmpty(reportId)) return;

        if (activeDisputeDialog != null) {
            activeDisputeDialog.dismiss();
            activeDisputeDialog = null;
        }
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        activeDisputeDialog = dialog;
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_report_dispute, null, false);
        dialog.setContentView(sheetView);
        dialog.setOnDismissListener(d -> {
            if (activeDisputeDialog == dialog) {
                activeDisputeDialog = null;
            }
        });

        TextView tvTitle = sheetView.findViewById(R.id.tv_dispute_title);
        TextView tvSubtitle = sheetView.findViewById(R.id.tv_dispute_subtitle);
        MaterialButton btnClose = sheetView.findViewById(R.id.btn_dispute_close);
        ChipGroup chipGroupReason = sheetView.findViewById(R.id.chip_group_dispute_reason);
        TextView tvAppealBadge = sheetView.findViewById(R.id.tv_appeal_reason_badge);
        TextInputEditText etNote = sheetView.findViewById(R.id.et_dispute_note);
        MaterialButton btnSubmit = sheetView.findViewById(R.id.btn_submit_dispute);

        if (isAppealMode) {
            tvTitle.setText("Appeal False Rejection");
            tvSubtitle.setText("AI may make mistakes!-- tell us why this report is valid for a manual check. Each UM account can submit one appeal.");
            chipGroupReason.setVisibility(View.GONE);
            tvAppealBadge.setVisibility(View.VISIBLE);
            btnSubmit.setText("Submit Appeal");
        } else {
            tvTitle.setText("Flag or Dispute Report");
            tvSubtitle.setText("AI may make mistakes!-- flag this report for a manual check by our team. Each UM account can submit one dispute per report.");
            chipGroupReason.setVisibility(View.VISIBLE);
            tvAppealBadge.setVisibility(View.GONE);
            btnSubmit.setText("Submit Dispute");
        }

        btnClose.setOnClickListener(v -> dialog.dismiss());
        btnSubmit.setOnClickListener(v -> {
            String reason = isAppealMode
                    ? "false_rejection_appeal"
                    : resolveSelectedDisputeReason(chipGroupReason.getCheckedChipId());
            String note = etNote.getText() != null ? etNote.getText().toString().trim() : "";

            btnSubmit.setEnabled(false);
            btnSubmit.setText("Submitting...");

            radarViewModel.submitDispute(reportId, reason, note, new ReportActionCallback() {
                @Override
                public void onSuccess() {
                    if (!isAdded() || getView() == null) return;
                    hasUserDisputed = true;
                    if (currentReport != null) {
                        updateDisputeButtons(currentReport);
                    }
                    if (canUpdateReport) {
                        refreshDisputesForReview();
                    }
                    Toast.makeText(requireContext(),
                            isAppealMode
                                    ? "Appeal submitted for review."
                                    : "Dispute submitted. Thank you for helping keep reports accurate.",
                            Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                }

                @Override
                public void onError(@NonNull String message) {
                    if (!isAdded() || getView() == null) return;
                    btnSubmit.setEnabled(true);
                    btnSubmit.setText(isAppealMode ? "Submit Appeal" : "Submit Dispute");
                    Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                }
            });
        });

        dialog.show();
    }

    @NonNull
    private static String resolveSelectedDisputeReason(int checkedId) {
        if (checkedId == R.id.chip_reason_old_photo) {
            return "old_photo_repost";
        }
        if (checkedId == R.id.chip_reason_wrong_location) {
            return "wrong_location";
        }
        if (checkedId == R.id.chip_reason_subsided) {
            return "flood_subsided";
        }
        return "not_a_flood";
    }

    private void openCoordinatesInMaps(double lat, double lng, @NonNull String label) {
        String uriStr = String.format(Locale.US, "geo:%.6f,%.6f?q=%.6f,%.6f(%s)",
                lat, lng, lat, lng, Uri.encode(label));
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            String webUrl = String.format(Locale.US,
                    "https://www.openstreetmap.org/?mlat=%.6f&mlon=%.6f#map=17/%.6f/%.6f",
                    lat, lng, lat, lng);
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)));
            } catch (ActivityNotFoundException ignored) {
                Toast.makeText(requireContext(),
                        "No maps or browser app found.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @NonNull
    private static String formatLocationSubtitle(@Nullable ReportLocation loc) {
        if (loc == null) return "Universiti Malaya Campus";
        String name = loc.getLocationName() != null ? loc.getLocationName().trim() : "";
        String zone = loc.getCampusZone() != null ? loc.getCampusZone().trim() : "";
        if (!name.isEmpty() && !zone.isEmpty() && !name.toLowerCase(Locale.US).contains(zone.toLowerCase(Locale.US))) {
            return name + " - " + zone;
        }
        if (!name.isEmpty()) return name;
        if (!zone.isEmpty()) return zone;
        return "Universiti Malaya Campus";
    }

    @Nullable
    private String formatElapsedAgo(@Nullable Date date) {
        if (date == null) return null;
        long diffMs = Math.max(0L, System.currentTimeMillis() - date.getTime());
        long minutes = diffMs / (60L * 1000L);
        if (minutes < 1L) return "Just now";
        if (minutes < 60L) return minutes + "m ago";
        long hours = minutes / 60L;
        if (hours < 24L) return hours + "h ago";
        long days = hours / 24L;
        if (days < 7L) return days + "d ago";
        return shortDateFormat.format(date);
    }

    @Nullable
    private static String getSignedInUid() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) return null;
        return user.getUid();
    }

    @NonNull
    private static String formatWaterDepth(@Nullable String raw) {
        if (raw == null) return "Unknown";
        switch (raw.trim().toLowerCase(Locale.US)) {
            case "ankle":
                return "Ankle Deep";
            case "knee":
                return "Knee Deep";
            case "waist_plus":
                return "Waist+ Deep";
            case "not_applicable":
                return "N/A";
            default:
                return raw;
        }
    }

    @NonNull
    private static String formatRoutePassable(@Nullable String raw) {
        if (raw == null) return "Unknown";
        switch (raw.trim().toLowerCase(Locale.US)) {
            case "passable":
                return "Passable";
            case "partially_blocked":
                return "Partially Blocked";
            case "impassable":
                return "Impassable";
            default:
                return raw;
        }
    }

    @NonNull
    private static String normalizeText(@Nullable String text) {
        return text == null ? "" : text.trim().toLowerCase(Locale.US);
    }

    private static boolean areTimestampsClose(@Nullable Date a, @Nullable Date b, long thresholdMs) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return Math.abs(a.getTime() - b.getTime()) <= thresholdMs;
    }

    private int dpToPx(int dp) {
        Context ctx = getContext();
        float density = ctx != null ? ctx.getResources().getDisplayMetrics().density : 2.75f;
        return Math.round(dp * density);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (radarViewModel != null) {
            radarViewModel.refreshUserEntitlement();
        }
        if (currentReport != null
                && !TextUtils.isEmpty(currentReport.getVideoUrl())
                && textureHeroVideo != null
                && textureHeroVideo.isAvailable()) {
            startInlineVideoIfReady(currentReport.getVideoUrl());
        }
    }

    @Override
    public void onPause() {
        releaseInlineMediaPlayer();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        if (activeDisputeDialog != null) {
            activeDisputeDialog.dismiss();
            activeDisputeDialog = null;
        }
        if (activeUpdateDialog != null) {
            activeUpdateDialog.dismiss();
            activeUpdateDialog = null;
        }
        if (activeSummaryDialog != null) {
            activeSummaryDialog.dismiss();
            activeSummaryDialog = null;
        }
        releaseInlineMediaPlayer();
        if (textureHeroVideo != null) {
            textureHeroVideo.setSurfaceTextureListener(null);
            textureHeroVideo = null;
        }
        if (reportListener != null) {
            reportListener.remove();
            reportListener = null;
        }
        removeStatusVotesListener();
        if (activePhotoCall != null) {
            activePhotoCall.cancel();
            activePhotoCall = null;
        }
        layoutDetailContent = null;
        viewHeroTouchArea = null;
        viewContentBackdrop = null;
        swipeRefreshDetail = null;
        ivHeroPhoto = null;
        progressMediaLoading = null;
        btnToggleMute = null;
        cardStatusVote = null;
        cardModeratorReview = null;
        btnPostReportUpdate = null;
        btnEditReportSummary = null;
        super.onDestroyView();
    }
}