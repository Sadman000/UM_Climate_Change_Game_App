package com.appengers.climatechangegameapp.ui.radar;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.model.IncidentUpdate;
import com.appengers.climatechangegameapp.data.model.ReportData;
import com.appengers.climatechangegameapp.data.enums.ReportStatus;
import com.appengers.climatechangegameapp.data.model.ReportStatusVoteSummary;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class FloodReportAdapter extends RecyclerView.Adapter<FloodReportAdapter.ReportViewHolder> {

    public static final long INLINE_VOTE_THRESHOLD_MS = 8L * 60L * 60L * 1000L;

    public interface OnReportClickListener {
        void onReportClicked(@NonNull ReportData report);
    }

    public interface OnInlineVoteListener {
        void onInlineVoteClicked(@NonNull ReportData report, @NonNull String vote);
    }

    private final List<ReportData> items = new ArrayList<>();
    private final SimpleDateFormat shortDateFormat = new SimpleDateFormat("dd MMM", Locale.getDefault());
    private final Map<String, ReportStatusVoteSummary> voteSummaries = new HashMap<>();
    private final Set<String> submittingVoteIds = new HashSet<>();
    private boolean showInlineVoting = true;

    @Nullable
    private OnReportClickListener listener;
    @Nullable
    private OnInlineVoteListener voteListener;
    @Nullable
    private String currentUserUid;

    public static boolean isEligibleForInlineVote(@Nullable ReportData report) {
        if (report == null || TextUtils.isEmpty(report.getId())) {
            return false;
        }
        ReportStatus status = report.getStatusEnum();
        if (status != ReportStatus.VERIFIED && status != ReportStatus.SUBSIDING) {
            return false;
        }
        Date baseTime = report.getCreatedAt() != null
                ? report.getCreatedAt()
                : (report.getVerification() != null ? report.getVerification().getVerifiedAt() : null);
        if (baseTime == null) {
            return false;
        }
        return (System.currentTimeMillis() - baseTime.getTime()) >= INLINE_VOTE_THRESHOLD_MS;
    }

    public void setListener(@Nullable OnReportClickListener listener) {
        this.listener = listener;
    }

    public void setVoteListener(@Nullable OnInlineVoteListener listener) {
        this.voteListener = listener;
    }

    public void setShowInlineVoting(boolean show) {
        if (this.showInlineVoting != show) {
            this.showInlineVoting = show;
        }
    }

    public void setVoteState(@NonNull Map<String, ReportStatusVoteSummary> summaries,
                             @NonNull Set<String> submittingIds) {
        voteSummaries.clear();
        voteSummaries.putAll(summaries);
        submittingVoteIds.clear();
        submittingVoteIds.addAll(submittingIds);
    }

    public void updateVoteSummary(@NonNull String reportId,
                                  @NonNull ReportStatusVoteSummary summary) {
        voteSummaries.put(reportId, summary);
        notifyReportChanged(reportId);
    }

    public void setVoteSubmitting(@NonNull String reportId, boolean submitting) {
        if (submitting) {
            submittingVoteIds.add(reportId);
        } else {
            submittingVoteIds.remove(reportId);
        }
        notifyReportChanged(reportId);
    }

    public void updateVoteState(@NonNull String reportId,
                                @NonNull ReportStatusVoteSummary summary,
                                boolean submitting) {
        voteSummaries.put(reportId, summary);
        if (submitting) {
            submittingVoteIds.add(reportId);
        } else {
            submittingVoteIds.remove(reportId);
        }
        notifyReportChanged(reportId);
    }

    private void notifyReportChanged(@NonNull String reportId) {
        for (int i = 0; i < items.size(); i++) {
            ReportData item = items.get(i);
            if (item != null && reportId.equals(item.getId())) {
                notifyItemChanged(i);
                return;
            }
        }
    }

    public void setCurrentUserUid(@Nullable String uid) {
        this.currentUserUid = uid;
    }

    public void setItems(@Nullable List<ReportData> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_flood_report, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @Nullable
    private String formatElapsedShort(@Nullable Date date) {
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

    class ReportViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvHazardType;
        private final TextView tvReportTime;
        private final TextView tvLocation;
        private final TextView tvStatus;
        private final TextView tvDescription;
        private final TextView tvUpdater;
        private final TextView tvMineBadge;
        private final LinearLayout layoutVerifiedChip;
        private final TextView tvVerifiedCount;
        private final LinearLayout layoutInlineVote;
        private final TextView tvInlineVoteTally;
        private final LinearProgressIndicator progressInlineVoteSplit;
        private final MaterialButton btnInlineVoteStill;
        private final MaterialButton btnInlineVoteSubsided;
        private final TextView tvInlineVoteFeedback;

        ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHazardType = itemView.findViewById(R.id.tv_report_hazard_type);
            tvReportTime = itemView.findViewById(R.id.tv_report_time);
            tvLocation = itemView.findViewById(R.id.tv_report_location);
            tvStatus = itemView.findViewById(R.id.tv_report_status);
            tvDescription = itemView.findViewById(R.id.tv_report_description);
            tvUpdater = itemView.findViewById(R.id.tv_report_updater);
            tvMineBadge = itemView.findViewById(R.id.tv_report_mine_badge);
            layoutVerifiedChip = itemView.findViewById(R.id.layout_report_verified_chip);
            tvVerifiedCount = itemView.findViewById(R.id.tv_report_verified_count);
            layoutInlineVote = itemView.findViewById(R.id.layout_report_inline_vote);
            tvInlineVoteTally = itemView.findViewById(R.id.tv_inline_vote_tally);
            progressInlineVoteSplit = itemView.findViewById(R.id.progress_inline_vote_split);
            btnInlineVoteStill = itemView.findViewById(R.id.btn_inline_vote_still);
            btnInlineVoteSubsided = itemView.findViewById(R.id.btn_inline_vote_subsided);
            tvInlineVoteFeedback = itemView.findViewById(R.id.tv_inline_vote_feedback);
        }

        void bind(@NonNull ReportData report) {
            ReportStatus status = report.getStatusEnum();
            tvHazardType.setText(report.getHazardTypeEnum().getDisplayName());

            String elapsed = formatElapsedShort(report.getCreatedAt());
            if (!TextUtils.isEmpty(elapsed)) {
                tvReportTime.setText("- " + elapsed);
                tvReportTime.setVisibility(View.VISIBLE);
            } else {
                tvReportTime.setVisibility(View.GONE);
            }

            String locName = report.getLocation() != null && !TextUtils.isEmpty(report.getLocation().getLocationName())
                    ? report.getLocation().getLocationName()
                    : "UM Campus";
            tvLocation.setText(locName);

            bindStatusPill(report, status);

            String summary;
            if (status == ReportStatus.REJECTED
                    && report.getVerification() != null
                    && !TextUtils.isEmpty(report.getVerification().getRejectionReason())) {
                summary = report.getVerification().getRejectionReason();
            } else if (report.getVerification() != null
                    && !TextUtils.isEmpty(report.getVerification().getOverview())) {
                summary = report.getVerification().getOverview();
            } else {
                summary = report.getDescription();
            }

            if (!TextUtils.isEmpty(summary)) {
                tvDescription.setText(summary);
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }

            String updaterText;
            IncidentUpdate latest = report.getLatestUpdate();
            if (latest != null && !TextUtils.isEmpty(latest.getUpdatedByName())) {
                String updateAgo = formatElapsedShort(latest.getUpdatedAt());
                if (!TextUtils.isEmpty(updateAgo)) {
                    updaterText = "Updated by " + latest.getUpdatedByName() + " - " + updateAgo;
                } else {
                    updaterText = "Updated by " + latest.getUpdatedByName();
                }
            } else if (!TextUtils.isEmpty(report.getReporterName())) {
                updaterText = "Reported by " + report.getReporterName();
            } else {
                updaterText = "Reported by UM Member";
            }
            if (report.getDisputeCount() > 0) {
                int count = report.getDisputeCount();
                String label = status == ReportStatus.REJECTED
                        ? (count == 1 ? "appeal" : "appeals")
                        : (count == 1 ? "dispute" : "disputes");
                updaterText += " - " + count + " " + label;
            }
            tvUpdater.setText(updaterText);

            boolean isMine = currentUserUid != null && currentUserUid.equals(report.getReporterUid());
            tvMineBadge.setVisibility(isMine ? View.VISIBLE : View.GONE);

            boolean showConfirmCount = (status == ReportStatus.VERIFIED
                    || status == ReportStatus.SUBSIDING
                    || status == ReportStatus.RESOLVED)
                    && report.getVerificationCount() > 0;
            if (showConfirmCount) {
                layoutVerifiedChip.setVisibility(View.VISIBLE);
                tvVerifiedCount.setText(String.valueOf(report.getVerificationCount()));
            } else {
                layoutVerifiedChip.setVisibility(View.GONE);
            }

            boolean showVote = showInlineVoting && isEligibleForInlineVote(report);
            if (showVote) {
                layoutInlineVote.setVisibility(View.VISIBLE);
                bindInlineVote(report);
            } else {
                layoutInlineVote.setVisibility(View.GONE);
                btnInlineVoteStill.setOnClickListener(null);
                btnInlineVoteSubsided.setOnClickListener(null);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onReportClicked(report);
                }
            });
        }

        private void bindInlineVote(@NonNull ReportData report) {
            String reportId = report.getId();
            ReportStatusVoteSummary summary = reportId != null ? voteSummaries.get(reportId) : null;
            if (summary == null) {
                summary = new ReportStatusVoteSummary();
            }
            boolean isSubmitting = reportId != null && submittingVoteIds.contains(reportId);
            boolean isSignedIn = !TextUtils.isEmpty(currentUserUid);

            int stillCount = summary.getStillThereCount();
            int subsidedCount = summary.getSubsidedCount();
            int total = summary.getTotalVotes();

            btnInlineVoteStill.setText(stillCount > 0 ? "Still There (" + stillCount + ")" : "Still There");
            btnInlineVoteSubsided.setText(subsidedCount > 0 ? "Subsided (" + subsidedCount + ")" : "Subsided");

            if (total > 0) {
                int stillPct = (int) Math.round((stillCount * 100.0) / total);
                progressInlineVoteSplit.setProgress(stillPct);
                progressInlineVoteSplit.setVisibility(View.VISIBLE);
                tvInlineVoteTally.setText(stillPct + "% still - "
                        + total + (total == 1 ? " vote" : " votes"));
                tvInlineVoteTally.setVisibility(View.VISIBLE);
            } else {
                progressInlineVoteSplit.setVisibility(View.GONE);
                tvInlineVoteTally.setVisibility(View.GONE);
            }

            int surface = ContextCompat.getColor(itemView.getContext(), R.color.surface);
            int onSurface = ContextCompat.getColor(itemView.getContext(), R.color.on_surface);
            int onSurfaceVariant = ContextCompat.getColor(itemView.getContext(), R.color.on_surface_variant);
            int outline = ContextCompat.getColor(itemView.getContext(), R.color.outline_variant);

            if (isSubmitting) {
                applyVoteButtonStyle(btnInlineVoteStill, surface, onSurface, outline, false, 0.6f);
                applyVoteButtonStyle(btnInlineVoteSubsided, surface, onSurface, outline, false, 0.6f);
                tvInlineVoteFeedback.setText("Submitting your vote...");
                tvInlineVoteFeedback.setTextColor(onSurfaceVariant);
                tvInlineVoteFeedback.setVisibility(View.VISIBLE);
            } else if (!isSignedIn) {
                applyVoteButtonStyle(btnInlineVoteStill, surface, onSurface, outline, false, 0.55f);
                applyVoteButtonStyle(btnInlineVoteSubsided, surface, onSurface, outline, false, 0.55f);
                tvInlineVoteFeedback.setText("Sign in with your UM account to vote.");
                tvInlineVoteFeedback.setTextColor(onSurfaceVariant);
                tvInlineVoteFeedback.setVisibility(View.VISIBLE);
            } else if (summary.hasCurrentUserVoted()) {
                boolean votedStill = ReportStatusVoteSummary.VOTE_STILL_THERE.equals(summary.getCurrentUserVote());
                int selectedBg = ContextCompat.getColor(itemView.getContext(), R.color.primary_container);
                int selectedFg = ContextCompat.getColor(itemView.getContext(), R.color.on_primary_container);
                int selectedStroke = ContextCompat.getColor(itemView.getContext(), R.color.primary);
                if (votedStill) {
                    applyVoteButtonStyle(btnInlineVoteStill, selectedBg, selectedFg, selectedStroke, false, 1.0f);
                    applyVoteButtonStyle(btnInlineVoteSubsided, surface, onSurface, outline, false, 0.55f);
                    tvInlineVoteFeedback.setText("You voted: Still There");
                } else {
                    applyVoteButtonStyle(btnInlineVoteStill, surface, onSurface, outline, false, 0.55f);
                    applyVoteButtonStyle(btnInlineVoteSubsided, selectedBg, selectedFg, selectedStroke, false, 1.0f);
                    tvInlineVoteFeedback.setText("You voted: Subsided");
                }
                tvInlineVoteFeedback.setTextColor(onSurfaceVariant);
                tvInlineVoteFeedback.setVisibility(View.VISIBLE);
            } else {
                applyVoteButtonStyle(btnInlineVoteStill, surface, onSurface, outline, true, 1.0f);
                applyVoteButtonStyle(btnInlineVoteSubsided, surface, onSurface, outline, true, 1.0f);
                tvInlineVoteFeedback.setVisibility(View.GONE);
            }

            btnInlineVoteStill.setOnClickListener(v -> {
                if (voteListener != null) {
                    voteListener.onInlineVoteClicked(report, ReportStatusVoteSummary.VOTE_STILL_THERE);
                }
            });
            btnInlineVoteSubsided.setOnClickListener(v -> {
                if (voteListener != null) {
                    voteListener.onInlineVoteClicked(report, ReportStatusVoteSummary.VOTE_SUBSIDED);
                }
            });
        }

        private void applyVoteButtonStyle(@NonNull MaterialButton button, int bgColor, int textColor, int strokeColor, boolean enabled, float alpha) {
            button.setBackgroundTintList(ColorStateList.valueOf(bgColor));
            button.setTextColor(textColor);
            button.setStrokeColor(ColorStateList.valueOf(strokeColor));
            button.setEnabled(enabled);
            button.setAlpha(alpha);
        }

        private void bindStatusPill(@NonNull ReportData report, @NonNull ReportStatus status) {
            int bgColor;
            int textColor;
            if (status == ReportStatus.REJECTED) {
                bgColor = Color.parseColor("#FEE2E2");
                textColor = Color.parseColor("#991B1B");
            } else {
                bgColor = ContextCompat.getColor(itemView.getContext(), R.color.background);
                textColor = ContextCompat.getColor(itemView.getContext(), R.color.on_surface_variant);
            }
            boolean isManualVerified = status == ReportStatus.VERIFIED && report.getVerification() != null && report.getVerification().isManualReview();
            tvStatus.setText(isManualVerified ? "Manually Verified" : status.getDisplayName());
            tvStatus.setBackgroundTintList(ColorStateList.valueOf(bgColor));
            tvStatus.setTextColor(textColor);
        }
    }
}
