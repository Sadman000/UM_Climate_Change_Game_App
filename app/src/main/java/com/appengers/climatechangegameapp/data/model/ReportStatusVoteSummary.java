package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.Nullable;

public class ReportStatusVoteSummary {

    public static final String VOTE_STILL_THERE = "still_there";
    public static final String VOTE_SUBSIDED = "subsided";

    private final int stillThereCount;
    private final int subsidedCount;
    @Nullable
    private final String currentUserVote;

    public ReportStatusVoteSummary() {
        this(0, 0, null);
    }

    public ReportStatusVoteSummary(int stillThereCount,
                                   int subsidedCount,
                                   @Nullable String currentUserVote) {
        this.stillThereCount = Math.max(0, stillThereCount);
        this.subsidedCount = Math.max(0, subsidedCount);
        this.currentUserVote = normalizeVote(currentUserVote);
    }

    public int getStillThereCount() {
        return stillThereCount;
    }

    public int getSubsidedCount() {
        return subsidedCount;
    }

    @Nullable
    public String getCurrentUserVote() {
        return currentUserVote;
    }

    public int getTotalVotes() {
        return stillThereCount + subsidedCount;
    }

    public boolean hasCurrentUserVoted() {
        return currentUserVote != null;
    }

    public static boolean isValidVote(@Nullable String vote) {
        return VOTE_STILL_THERE.equals(vote) || VOTE_SUBSIDED.equals(vote);
    }

    @Nullable
    private static String normalizeVote(@Nullable String vote) {
        if (VOTE_STILL_THERE.equals(vote)) {
            return VOTE_STILL_THERE;
        }
        if (VOTE_SUBSIDED.equals(vote)) {
            return VOTE_SUBSIDED;
        }
        return null;
    }
}
