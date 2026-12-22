package com.appengers.climatechangegameapp.data.repository;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.appengers.climatechangegameapp.data.interfaces.DisputeStatusCallback;
import com.appengers.climatechangegameapp.data.interfaces.ReportActionCallback;
import com.appengers.climatechangegameapp.data.interfaces.ReportDetailCallback;
import com.appengers.climatechangegameapp.data.interfaces.ReportDisputesCallback;
import com.appengers.climatechangegameapp.data.interfaces.ReportSubmitCallback;
import com.appengers.climatechangegameapp.data.interfaces.StatusVotesCallback;
import com.appengers.climatechangegameapp.data.model.IncidentTimelineItem;
import com.appengers.climatechangegameapp.data.model.IncidentUpdate;
import com.appengers.climatechangegameapp.data.model.ReportData;
import com.appengers.climatechangegameapp.data.model.ReportDispute;
import com.appengers.climatechangegameapp.data.enums.ReportStatus;
import com.appengers.climatechangegameapp.data.model.ReportStatusVoteSummary;
import com.appengers.climatechangegameapp.utils.CrashlyticsManager;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageException;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

public class RadarRepository {
    private static final String TAG = "RadarRepository";
    private static final String FIRESTORE_DB_ID = "sgp-1";
    private static final String COLLECTION_FLOOD_REPORTS = "flood_reports";
    private static final String COLLECTION_USERS = "users";
    private static final String FIELD_CAN_UPDATE_REPORT = "can_update_report";
    private static final String SUBCOLLECTION_DISPUTES = "disputes";
    private static final String SUBCOLLECTION_STATUS_VOTES = "status_votes";
    private static final String DISPUTE_REASON_FLOOD_SUBSIDED = "flood_subsided";
    public static final String DISPUTE_REASON_APPEAL = "false_rejection_appeal";
    private static final Pattern UM_EMAIL_PATTERN = Pattern.compile("^[^@]+@(siswa\\.um\\.edu\\.my|um\\.edu\\.my)$", Pattern.CASE_INSENSITIVE);

    private static volatile RadarRepository instance;

    public static RadarRepository getInstance() {
        if (instance == null) {
            synchronized (RadarRepository.class) {
                if (instance == null) {
                    instance = new RadarRepository();
                }
            }
        }
        return instance;
    }

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final MutableLiveData<List<ReportData>> reportsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<ReportData>> reviewReportsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> canUpdateReportLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> submittingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    private volatile boolean canUpdateReportFlag = false;
    @Nullable
    private ListenerRegistration entitlementListener;
    @Nullable
    private String entitlementUid;

    private RadarRepository() {
        FirebaseAuth.getInstance().addAuthStateListener(auth -> refreshUserEntitlement());
        refreshUserEntitlement();
    }

    public LiveData<List<ReportData>> getReports() {
        return reportsLiveData;
    }

    public LiveData<List<ReportData>> getReviewReports() {
        return reviewReportsLiveData;
    }

    public LiveData<Boolean> getCanUpdateReport() {
        return canUpdateReportLiveData;
    }

    public boolean hasCanUpdateReportEntitlement() {
        return canUpdateReportFlag;
    }

    public LiveData<Boolean> isSubmitting() {
        return submittingLiveData;
    }

    public LiveData<String> getError() {
        return errorLiveData;
    }

    private FirebaseFirestore getDb() {
        return FirebaseFirestore.getInstance(FIRESTORE_DB_ID);
    }

    private FirebaseStorage getStorage() {
        return FirebaseStorage.getInstance();
    }

    public ListenerRegistration listenToReport(@NonNull String reportId, @NonNull ReportDetailCallback callback) {
        return getDb().collection(COLLECTION_FLOOD_REPORTS)
                .document(reportId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        CrashlyticsManager.logException(
                                TAG, "Report listener failed for " + reportId, error);
                        String msg = error.getMessage() != null
                                ? error.getMessage()
                                : "Unable to listen for report updates";
                        mainHandler.post(() -> callback.onError(msg));
                        return;
                    }
                    if (snapshot != null && snapshot.exists()) {
                        try {
                            ReportData data = snapshot.toObject(ReportData.class);
                            if (data != null && TextUtils.isEmpty(data.getId())) {
                                data.setId(snapshot.getId());
                            }
                            mainHandler.post(() -> callback.onReportUpdated(data));
                        } catch (Exception e) {
                            CrashlyticsManager.logException(
                                    TAG, "Parsing failed for report snapshot " + reportId, e);
                            String msg = e.getMessage() != null
                                    ? e.getMessage()
                                    : "Failed to parse report details";
                            mainHandler.post(() -> callback.onError(msg));
                        }
                    } else {
                        mainHandler.post(() -> callback.onReportUpdated(null));
                    }
                });
    }

    /**
     * check whether the user alr have dispute or nah
     * limit only 1 dispute/person/reportId
     * @param reportId
     * @param callback
     */
    public void checkUserDispute(@NonNull String reportId, @NonNull DisputeStatusCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            mainHandler.post(() -> callback.onResult(false, null));
            return;
        }
        getDb().collection(COLLECTION_FLOOD_REPORTS)
                .document(reportId)
                .collection(SUBCOLLECTION_DISPUTES)
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc != null && doc.exists()) {
                        String reason = doc.getString("reason");
                        mainHandler.post(() -> callback.onResult(true, reason));
                    } else {
                        mainHandler.post(() -> callback.onResult(false, null));
                    }
                })
                .addOnFailureListener(e -> mainHandler.post(() -> callback.onResult(false, null)));
    }

    /**
     * creates a dispute/appeal to be stored at flood_reports/{reportId}/disputes/{uid}
     * @param reportId
     * @param reason
     * @param note
     * @param callback
     */
    public void submitDispute(@NonNull String reportId,
                              @NonNull String reason,
                              @Nullable String note,
                              @NonNull ReportActionCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            mainHandler.post(() -> callback.onError(
                    "Please sign in with your account to submit a dispute."));
            return;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("uid", user.getUid());
        payload.put("reason", reason);
        if (!TextUtils.isEmpty(note) && !note.trim().isEmpty()) {
            payload.put("note", note.trim());
        }
        payload.put("created_at", new Date());

        getDb().collection(COLLECTION_FLOOD_REPORTS)
                .document(reportId)
                .collection(SUBCOLLECTION_DISPUTES)
                .document(user.getUid())
                .set(payload)
                .addOnSuccessListener(unused -> {
                    if (hasCanUpdateReportEntitlement()) {
                        loadReviewReports();
                    }
                    mainHandler.post(callback::onSuccess);
                })
                .addOnFailureListener(e -> {
                    CrashlyticsManager.logException(
                            TAG, "Failed submitting dispute for report " + reportId, e);
                    String msg = e.getMessage() != null
                            ? e.getMessage()
                            : "Failed to submit dispute";
                    mainHandler.post(() -> callback.onError(msg));
                });
    }

    /**
     * subscribe 2 flood_reports/{reportId}/status_votes.
     * @param reportId
     * @param callback
     * @return
     */
    public ListenerRegistration listenToStatusVotes(@NonNull String reportId,
                                                    @NonNull StatusVotesCallback callback) {
        if (TextUtils.isEmpty(reportId) || reportId.trim().isEmpty()) {
            ReportStatusVoteSummary empty = new ReportStatusVoteSummary(0, 0, null);
            mainHandler.post(() -> callback.onVotesUpdated(empty));
            return () -> {};
        }

        AtomicBoolean removed = new AtomicBoolean(false);
        AtomicBoolean fallbackTriggered = new AtomicBoolean(false);
        AtomicBoolean hasEmitted = new AtomicBoolean(false);

        ListenerRegistration registration = getDb().collection(COLLECTION_FLOOD_REPORTS)
                .document(reportId)
                .collection(SUBCOLLECTION_STATUS_VOTES)
                .addSnapshotListener((snapshot, error) -> {
                    if (removed.get()) {
                        return;
                    }
                    if (error != null) {
                        if (isPermissionDenied(error)) {
                            Log.w(TAG, "status_votes listener permission denied for " + reportId
                                    + "!! falling back to disputes summary");
                            if (fallbackTriggered.compareAndSet(false, true)) {
                                loadFallbackDisputeVotes(reportId, removed, callback);
                            }
                        } else {
                            Log.w(TAG, "status_votes listener error for " + reportId + ": "
                                    + error.getMessage());
                            if (hasEmitted.compareAndSet(false, true)) {
                                ReportStatusVoteSummary empty = new ReportStatusVoteSummary(0, 0, null);
                                dispatchStatusVotes(empty, removed, callback);
                            }
                        }
                        return;
                    }

                    int stillThereCount = 0;
                    int subsidedCount = 0;
                    String currentUserVote = null;
                    String currentUid = getSignedInUserUid();

                    if (snapshot != null) {
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            String vote = doc.getString("vote");
                            if (ReportStatusVoteSummary.VOTE_STILL_THERE.equals(vote)) {
                                stillThereCount++;
                            } else if (ReportStatusVoteSummary.VOTE_SUBSIDED.equals(vote)) {
                                subsidedCount++;
                            } else {
                                continue;
                            }

                            if (currentUid != null) {
                                String docUid = doc.getString("uid");
                                if (currentUid.equals(doc.getId()) || currentUid.equals(docUid)) {
                                    currentUserVote = vote;
                                }
                            }
                        }
                    }

                    hasEmitted.set(true);
                    ReportStatusVoteSummary summary = new ReportStatusVoteSummary(
                            stillThereCount, subsidedCount, currentUserVote);
                    dispatchStatusVotes(summary, removed, callback);
                });

        return () -> {
            if (removed.compareAndSet(false, true)) {
                registration.remove();
            }
        };
    }

    /**
     * basically to submit the status vote
     * @param reportId
     * @param vote
     * @param callback
     */
    public void submitStatusVote(@NonNull String reportId,
                                 @NonNull String vote,
                                 @NonNull ReportActionCallback callback) {
        if (TextUtils.isEmpty(reportId) || reportId.trim().isEmpty()) {
            mainHandler.post(() -> callback.onError("Invalid report reference."));
            return;
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            mainHandler.post(() -> callback.onError(
                    "Please sign in with your account to vote on report status."));
            return;
        }
        if (!ReportStatusVoteSummary.isValidVote(vote)) {
            mainHandler.post(() -> callback.onError("Invalid status vote selection."));
            return;
        }

        Date now = new Date();
        Map<String, Object> payload = new HashMap<>();
        payload.put("uid", user.getUid());
        payload.put("vote", vote);
        payload.put("created_at", now);

        getDb().collection(COLLECTION_FLOOD_REPORTS)
                .document(reportId)
                .collection(SUBCOLLECTION_STATUS_VOTES)
                .document(user.getUid())
                .set(payload)
                .addOnSuccessListener(unused -> {
                    if (hasCanUpdateReportEntitlement()) {
                        loadReviewReports();
                    }
                    mainHandler.post(callback::onSuccess);
                })
                .addOnFailureListener(e -> {
                    if (isPermissionDenied(e)) {
                        if (ReportStatusVoteSummary.VOTE_SUBSIDED.equals(vote)) {
                            submitFallbackSubsidedDispute(reportId, user.getUid(), now, callback);
                        } else {
                            mainHandler.post(() -> callback.onError("Unable to record a vote right now."));
                        }
                        return;
                    }
                    CrashlyticsManager.logException(TAG, "Failed submitting status vote for report " + reportId, e);
                    String msg = e.getMessage() != null
                            ? e.getMessage()
                            : "Failed to submit status vote";
                    mainHandler.post(() -> callback.onError(msg));
                });
    }

    private void loadFallbackDisputeVotes(@NonNull String reportId,
                                          @NonNull AtomicBoolean removed,
                                          @NonNull StatusVotesCallback callback) {
        getDb().collection(COLLECTION_FLOOD_REPORTS)
                .document(reportId)
                .collection(SUBCOLLECTION_DISPUTES)
                .get()
                .addOnSuccessListener(disputesSnapshot -> {
                    if (removed.get()) {
                        return;
                    }
                    int subsidedCount = 0;
                    String currentUserVote = null;
                    String currentUid = getSignedInUserUid();

                    if (disputesSnapshot != null) {
                        for (DocumentSnapshot doc : disputesSnapshot.getDocuments()) {
                            if (DISPUTE_REASON_FLOOD_SUBSIDED.equals(doc.getString("reason"))) {
                                subsidedCount++;
                                if (currentUid != null) {
                                    String docUid = doc.getString("uid");
                                    if (currentUid.equals(doc.getId()) || currentUid.equals(docUid)) {
                                        currentUserVote = ReportStatusVoteSummary.VOTE_SUBSIDED;
                                    }
                                }
                            }
                        }
                    }

                    ReportStatusVoteSummary summary = new ReportStatusVoteSummary(
                            0, subsidedCount, currentUserVote);
                    dispatchStatusVotes(summary, removed, callback);
                })
                .addOnFailureListener(fallbackErr -> {
                    if (removed.get()) {
                        return;
                    }
                    Log.w(TAG, "Fallback disputes read failed for " + reportId + ": "
                            + fallbackErr.getMessage());
                    String currentUid = getSignedInUserUid();
                    if (currentUid != null && isPermissionDenied(fallbackErr)) {
                        getDb().collection(COLLECTION_FLOOD_REPORTS)
                                .document(reportId)
                                .collection(SUBCOLLECTION_DISPUTES)
                                .document(currentUid)
                                .get()
                                .addOnSuccessListener(doc -> {
                                    if (removed.get()) {
                                        return;
                                    }
                                    boolean userSubsided = doc != null
                                            && doc.exists()
                                            && DISPUTE_REASON_FLOOD_SUBSIDED.equals(doc.getString("reason"));
                                    ReportStatusVoteSummary summary = userSubsided
                                            ? new ReportStatusVoteSummary(
                                                    0, 1, ReportStatusVoteSummary.VOTE_SUBSIDED)
                                            : new ReportStatusVoteSummary(0, 0, null);
                                    dispatchStatusVotes(summary, removed, callback);
                                })
                                .addOnFailureListener(singleDocErr -> {
                                    ReportStatusVoteSummary empty = new ReportStatusVoteSummary(0, 0, null);
                                    dispatchStatusVotes(empty, removed, callback);
                                });
                        return;
                    }
                    ReportStatusVoteSummary empty = new ReportStatusVoteSummary(0, 0, null);
                    dispatchStatusVotes(empty, removed, callback);
                });
    }

    private void submitFallbackSubsidedDispute(@NonNull String reportId,
                                               @NonNull String uid,
                                               @NonNull Date createdAt,
                                               @NonNull ReportActionCallback callback) {
        Map<String, Object> disputePayload = new HashMap<>();
        disputePayload.put("uid", uid);
        disputePayload.put("reason", DISPUTE_REASON_FLOOD_SUBSIDED);
        disputePayload.put("created_at", createdAt);

        getDb().collection(COLLECTION_FLOOD_REPORTS)
                .document(reportId)
                .collection(SUBCOLLECTION_DISPUTES)
                .document(uid)
                .set(disputePayload)
                .addOnSuccessListener(unused -> mainHandler.post(callback::onSuccess))
                .addOnFailureListener(fallbackErr -> {
                    if (isPermissionDenied(fallbackErr)) {
                        mainHandler.post(() -> callback.onError("Unable to record your vote right now."));
                    } else {
                        CrashlyticsManager.logException(TAG, "Failed fallback subsided status vote for report " + reportId, fallbackErr);
                        String msg = fallbackErr.getMessage() != null
                                ? fallbackErr.getMessage()
                                : "Failed to submit status vote";
                        mainHandler.post(() -> callback.onError(msg));
                    }
                });
    }

    private void dispatchStatusVotes(@NonNull ReportStatusVoteSummary summary,
                                     @NonNull AtomicBoolean removed,
                                     @NonNull StatusVotesCallback callback) {
        mainHandler.post(() -> {
            if (!removed.get()) {
                callback.onVotesUpdated(summary);
            }
        });
    }

    @Nullable
    private static String getSignedInUserUid() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            return null;
        }
        return user.getUid();
    }

    private static boolean isPermissionDenied(@Nullable Throwable error) {
        Throwable current = error;
        while (current != null) {
            if (current instanceof FirebaseFirestoreException) {
                return ((FirebaseFirestoreException) current).getCode()
                        == FirebaseFirestoreException.Code.PERMISSION_DENIED;
            }
            current = current.getCause();
        }
        return false;
    }

    public void refreshUserEntitlement() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            detachEntitlementListener();
            canUpdateReportFlag = false;
            canUpdateReportLiveData.postValue(false);
            reviewReportsLiveData.postValue(new ArrayList<>());
            return;
        }

        String uid = user.getUid();
        if (uid.equals(entitlementUid) && entitlementListener != null) {
            if (hasCanUpdateReportEntitlement()) {
                loadReviewReports();
            }
            return;
        }

        detachEntitlementListener();
        entitlementUid = uid;
        entitlementListener = getDb().collection(COLLECTION_USERS)
                .document(uid)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Unable to read user entitlement for " + uid + ": " + error.getMessage());
                        canUpdateReportFlag = false;
                        canUpdateReportLiveData.postValue(false);
                        reviewReportsLiveData.postValue(new ArrayList<>());
                        return;
                    }
                    boolean entitled = false;
                    if (snapshot != null && snapshot.exists()) {
                        try {
                            Boolean flag = snapshot.getBoolean(FIELD_CAN_UPDATE_REPORT);
                            entitled = Boolean.TRUE.equals(flag);
                        } catch (Exception ignored) {
                            entitled = false;
                        }
                    }
                    canUpdateReportFlag = entitled;
                    canUpdateReportLiveData.postValue(entitled);
                    if (entitled) {
                        loadReviewReports();
                    } else {
                        reviewReportsLiveData.postValue(new ArrayList<>());
                    }
                });
    }

    private void detachEntitlementListener() {
        if (entitlementListener != null) {
            entitlementListener.remove();
            entitlementListener = null;
        }
        entitlementUid = null;
    }

    /**
     * filter dispute by rejected pending dispute
     * @param report
     * @param disputes
     * @return
     */
    @NonNull
    public static List<ReportDispute> filterActionableDisputes(@NonNull ReportData report,
                                                               @NonNull List<ReportDispute> disputes) {
        List<ReportDispute> result = new ArrayList<>();
        ReportStatus status = report.getStatusEnum();
        if (disputes.isEmpty()
                || status == ReportStatus.RESOLVED
                || status == ReportStatus.PENDING_VERIFICATION) {
            return result;
        }

        if (status == ReportStatus.REJECTED) {
            boolean hasAuthorityRejectionDecision = false;
            Date latestDecisionAt = null;
            List<IncidentTimelineItem> timeline = report.getTimeline();
            if (timeline != null) {
                for (IncidentTimelineItem item : timeline) {
                    if (item == null) continue;
                    if (item.getStatusEnum() == ReportStatus.REJECTED
                            && "authority".equalsIgnoreCase(item.getActorRole())) {
                        hasAuthorityRejectionDecision = true;
                        Date ts = item.getTimestamp();
                        if (ts != null && (latestDecisionAt == null || ts.after(latestDecisionAt))) {
                            latestDecisionAt = ts;
                        }
                    }
                }
            }
            IncidentUpdate latest = report.getLatestUpdate();
            if (latest != null
                    && latest.getStatusEnum() == ReportStatus.REJECTED
                    && "authority".equalsIgnoreCase(latest.getUpdatedByRole())) {
                hasAuthorityRejectionDecision = true;
                Date ts = latest.getUpdatedAt();
                if (ts != null && (latestDecisionAt == null || ts.after(latestDecisionAt))) {
                    latestDecisionAt = ts;
                }
            }

            for (ReportDispute d : disputes) {
                if (d == null || !DISPUTE_REASON_APPEAL.equalsIgnoreCase(d.getReason())) {
                    continue;
                }
                if (!hasAuthorityRejectionDecision
                        || (latestDecisionAt != null && d.getCreatedAt() != null
                        && d.getCreatedAt().after(latestDecisionAt))) {
                    result.add(d);
                }
            }
            return result;
        }

        for (ReportDispute d : disputes) {
            if (d != null && !DISPUTE_REASON_APPEAL.equalsIgnoreCase(d.getReason())) {
                result.add(d);
            }
        }
        return result;
    }

    @NonNull
    private static List<ReportDispute> parseDisputesSnapshot(@Nullable QuerySnapshot snapshot) {
        List<ReportDispute> list = new ArrayList<>();
        if (snapshot != null) {
            for (DocumentSnapshot doc : snapshot.getDocuments()) {
                String uid = doc.getString("uid");
                if (TextUtils.isEmpty(uid)) uid = doc.getId();
                String reason = doc.getString("reason");
                String note = doc.getString("note");
                Date createdAt = null;
                try {
                    createdAt = doc.getDate("created_at");
                } catch (Exception ignored) {
                }
                list.add(new ReportDispute(uid, reason, note, createdAt));
            }
        }
        list.sort((a, b) -> {
            if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        });
        return list;
    }

    public void loadReviewReports() {
        if (!hasCanUpdateReportEntitlement()) {
            reviewReportsLiveData.postValue(new ArrayList<>());
            return;
        }

        FirebaseFirestore db = getDb();
        Task<QuerySnapshot> publicTask = db.collection(COLLECTION_FLOOD_REPORTS)
                .whereEqualTo("public_visible", true)
                .get();
        Task<QuerySnapshot> rejectedTask = db.collection(COLLECTION_FLOOD_REPORTS)
                .whereEqualTo("status", ReportStatus.REJECTED.getValue())
                .get();

        Tasks.whenAllComplete(publicTask, rejectedTask).addOnSuccessListener(tasks -> {
            Map<String, ReportData> merged = new LinkedHashMap<>();
            if (publicTask.isSuccessful() && publicTask.getResult() != null) {
                collectSnapshots(publicTask.getResult(), merged);
            }
            if (rejectedTask.isSuccessful() && rejectedTask.getResult() != null) {
                collectSnapshots(rejectedTask.getResult(), merged);
            }

            List<ReportData> candidates = new ArrayList<>();
            for (ReportData report : merged.values()) {
                ReportStatus status = report.getStatusEnum();
                if (status != ReportStatus.RESOLVED && status != ReportStatus.PENDING_VERIFICATION) {
                    candidates.add(report);
                }
            }
            if (candidates.isEmpty()) {
                reviewReportsLiveData.postValue(new ArrayList<>());
                return;
            }

            List<Task<QuerySnapshot>> disputeTasks = new ArrayList<>(candidates.size());
            for (ReportData report : candidates) {
                disputeTasks.add(db.collection(COLLECTION_FLOOD_REPORTS)
                        .document(report.getId())
                        .collection(SUBCOLLECTION_DISPUTES)
                        .get());
            }

            Tasks.whenAllComplete(disputeTasks).addOnSuccessListener(done -> {
                List<ReportData> reviewQueue = new ArrayList<>();
                for (int i = 0; i < candidates.size(); i++) {
                    ReportData report = candidates.get(i);
                    Task<QuerySnapshot> dTask = disputeTasks.get(i);
                    if (!dTask.isSuccessful() || dTask.getResult() == null) {
                        continue;
                    }
                    List<ReportDispute> parsed = parseDisputesSnapshot(dTask.getResult());
                    List<ReportDispute> actionable = filterActionableDisputes(report, parsed);
                    if (!actionable.isEmpty()) {
                        report.setDisputeCount(actionable.size());
                        reviewQueue.add(report);
                    }
                }
                reviewQueue.sort((a, b) -> {
                    Date da = a.getUpdatedAt() != null ? a.getUpdatedAt() : a.getCreatedAt();
                    Date dbDate = b.getUpdatedAt() != null ? b.getUpdatedAt() : b.getCreatedAt();
                    if (da == null && dbDate == null) return 0;
                    if (da == null) return 1;
                    if (dbDate == null) return -1;
                    return dbDate.compareTo(da);
                });
                reviewReportsLiveData.postValue(reviewQueue);
            }).addOnFailureListener(e -> {
                reviewReportsLiveData.postValue(new ArrayList<>());
            });
        }).addOnFailureListener(e -> {
            reviewReportsLiveData.postValue(new ArrayList<>());
        });
    }

    public void loadReportDisputes(@NonNull String reportId,
                                   @NonNull ReportDisputesCallback callback) {
        if (TextUtils.isEmpty(reportId)) {
            mainHandler.post(() -> callback.onDisputesLoaded(new ArrayList<>()));
            return;
        }
        getDb().collection(COLLECTION_FLOOD_REPORTS)
                .document(reportId)
                .collection(SUBCOLLECTION_DISPUTES)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<ReportDispute> list = parseDisputesSnapshot(snapshot);
                    mainHandler.post(() -> callback.onDisputesLoaded(list));
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Failed loading disputes for " + reportId + ": " + e.getMessage());
                    mainHandler.post(() -> callback.onDisputesLoaded(new ArrayList<>()));
                });
    }

    public void postReportUpdate(@NonNull String reportId,
                                 @NonNull ReportStatus newStatus,
                                 @Nullable String title,
                                 @NonNull String description,
                                 @NonNull String actorName,
                                 @NonNull String actorRole,
                                 @NonNull ReportActionCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            mainHandler.post(() -> callback.onError("Please sign in with your account to post updates!"));
            return;
        }
        if (!hasCanUpdateReportEntitlement()) {
            mainHandler.post(() -> callback.onError("Your account does not have permission to post updates!"));
            return;
        }
        String cleanDesc = description.trim();
        if (cleanDesc.isEmpty()) {
            mainHandler.post(() -> callback.onError("Please enter an update description!"));
            return;
        }
        String cleanActor = TextUtils.isEmpty(actorName) ? resolveDisplayName(user) : actorName.trim();
        String cleanRole = TextUtils.isEmpty(actorRole) ? "authority" : actorRole.trim();
        String resolvedTitle;
        if (!TextUtils.isEmpty(title) && !title.trim().isEmpty()) {
            resolvedTitle = title.trim();
        } else if (newStatus == ReportStatus.RESOLVED) {
            resolvedTitle = "Incident Resolved";
        } else if (newStatus == ReportStatus.SUBSIDING) {
            resolvedTitle = "Hazard Subsiding";
        } else {
            resolvedTitle = "Status Update";
        }

        DocumentReference docRef = getDb().collection(COLLECTION_FLOOD_REPORTS).document(reportId);
        Date now = new Date();

        getDb().runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(docRef);
            if (!snapshot.exists()) {
                throw new IllegalStateException("Report no longer exists.");
            }

            List<Map<String, Object>> timelineList = readTimelineCopy(snapshot);
            int prevUpdateNumber = readLatestUpdateNumber(snapshot);
            int nextUpdateNumber = prevUpdateNumber + 1;
            int nextStep = timelineList.size() + 1;

            Map<String, Object> timelineEntry = new HashMap<>();
            timelineEntry.put("step", nextStep);
            timelineEntry.put("status", newStatus.getValue());
            timelineEntry.put("title", resolvedTitle);
            timelineEntry.put("note", cleanDesc);
            timelineEntry.put("actor_name", cleanActor);
            timelineEntry.put("actor_role", cleanRole);
            timelineEntry.put("timestamp", now);
            timelineList.add(timelineEntry);

            Map<String, Object> latestUpdate = new HashMap<>();
            latestUpdate.put("report_id", reportId);
            latestUpdate.put("update_number", nextUpdateNumber);
            latestUpdate.put("updated_by_name", cleanActor);
            latestUpdate.put("updated_by_role", cleanRole);
            latestUpdate.put("status", newStatus.getValue());
            latestUpdate.put("message", cleanDesc);
            latestUpdate.put("updated_at", now);

            Map<String, Object> updates = new HashMap<>();
            updates.put("status", newStatus.getValue());
            updates.put("latest_update", latestUpdate);
            updates.put("timeline", timelineList);
            updates.put("updated_at", now);
            if (newStatus == ReportStatus.RESOLVED) {
                updates.put("resolved_at", now);
            }

            transaction.update(docRef, updates);
            return null;
        }).addOnSuccessListener(unused -> {
            loadReports();
            loadReviewReports();
            mainHandler.post(callback::onSuccess);
        }).addOnFailureListener(e -> {
            CrashlyticsManager.logException(TAG, "Failed posting report update for " + reportId, e);
            String msg = e.getMessage() != null ? e.getMessage() : "Failed to post report update.";
            mainHandler.post(() -> callback.onError(msg));
        });
    }

    public void reviewReportDecision(@NonNull String reportId,
                                     @NonNull ReportStatus targetStatus,
                                     boolean publicVisible,
                                     @NonNull String title,
                                     @NonNull String note,
                                     @Nullable String updatedSummary,
                                     @NonNull String reviewerName,
                                     @NonNull ReportActionCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            mainHandler.post(() -> callback.onError("Please sign in with your account to review reports."));
            return;
        }
        if (!hasCanUpdateReportEntitlement()) {
            mainHandler.post(() -> callback.onError("Your account does not have permission to review reports!!"));
            return;
        }
        String cleanReviewer = TextUtils.isEmpty(reviewerName) ? resolveDisplayName(user) : reviewerName.trim();
        String cleanNote = note.trim();
        String cleanSummary = !TextUtils.isEmpty(updatedSummary) ? updatedSummary.trim() : "";

        DocumentReference docRef = getDb().collection(COLLECTION_FLOOD_REPORTS).document(reportId);
        Date now = new Date();

        getDb().runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(docRef);
            if (!snapshot.exists()) {
                throw new IllegalStateException("Report no longer exists.");
            }

            List<Map<String, Object>> timelineList = readTimelineCopy(snapshot);
            int prevUpdateNumber = readLatestUpdateNumber(snapshot);
            int nextUpdateNumber = prevUpdateNumber + 1;
            int nextStep = timelineList.size() + 1;

            Map<String, Object> timelineEntry = new HashMap<>();
            timelineEntry.put("step", nextStep);
            timelineEntry.put("status", targetStatus.getValue());
            timelineEntry.put("title", title);
            timelineEntry.put("note", cleanNote);
            timelineEntry.put("actor_name", cleanReviewer);
            timelineEntry.put("actor_role", "authority");
            timelineEntry.put("timestamp", now);
            timelineList.add(timelineEntry);

            Map<String, Object> latestUpdate = new HashMap<>();
            latestUpdate.put("report_id", reportId);
            latestUpdate.put("update_number", nextUpdateNumber);
            latestUpdate.put("updated_by_name", cleanReviewer);
            latestUpdate.put("updated_by_role", "authority");
            latestUpdate.put("status", targetStatus.getValue());
            latestUpdate.put("message", cleanNote);
            latestUpdate.put("updated_at", now);

            Map<String, Object> updates = new HashMap<>();
            updates.put("status", targetStatus.getValue());
            updates.put("public_visible", publicVisible);
            updates.put("latest_update", latestUpdate);
            updates.put("timeline", timelineList);
            updates.put("updated_at", now);
            if (targetStatus == ReportStatus.RESOLVED) {
                updates.put("resolved_at", now);
            } else if (targetStatus == ReportStatus.VERIFIED) {
                Map<String, Object> verificationMap = readMapCopy(snapshot, "verification");
                String fallbackDesc = snapshot.getString("description");
                String resolvedSummary;
                if (!cleanSummary.isEmpty()) {
                    resolvedSummary = cleanSummary;
                } else if (!TextUtils.isEmpty(fallbackDesc) && !fallbackDesc.trim().isEmpty()) {
                    resolvedSummary = fallbackDesc.trim();
                } else {
                    resolvedSummary = cleanNote;
                }
                verificationMap.put("verified", true);
                verificationMap.put("overview", resolvedSummary);
                verificationMap.put("rejection_reason", null);
                verificationMap.put("verified_at", now);
                verificationMap.put("confidence_score", 0.0);
                verificationMap.put("model_version", "manual_review");
                updates.put("verification", verificationMap);
                updates.put("confidence_score", null);
                updates.put("resolved_at", null);
            }

            if (targetStatus != ReportStatus.VERIFIED && !cleanSummary.isEmpty()) {
                Map<String, Object> verificationMap = readMapCopy(snapshot, "verification");
                verificationMap.put("overview", cleanSummary);
                updates.put("verification", verificationMap);
            }

            transaction.update(docRef, updates);
            return null;
        }).addOnSuccessListener(unused -> {
            loadReports();
            loadReviewReports();
            mainHandler.post(callback::onSuccess);
        }).addOnFailureListener(e -> {
            CrashlyticsManager.logException(TAG, "Failed reviewing report " + reportId, e);
            String msg = e.getMessage() != null ? e.getMessage() : "Failed to save review decision.";
            mainHandler.post(() -> callback.onError(msg));
        });
    }

    public void updateReportSummary(@NonNull String reportId, @NonNull String newSummary, @Nullable String newSeverity, @NonNull ReportActionCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            mainHandler.post(() -> callback.onError("Please sign in with your account to edit summaries."));
            return;
        }
        if (!hasCanUpdateReportEntitlement()) {
            mainHandler.post(() -> callback.onError("Your account does not have permission to edit summaries."));
            return;
        }
        String cleanSummary = newSummary.trim();
        if (cleanSummary.isEmpty()) {
            mainHandler.post(() -> callback.onError("Please enter a summary."));
            return;
        }

        DocumentReference docRef = getDb().collection(COLLECTION_FLOOD_REPORTS).document(reportId);
        Date now = new Date();

        getDb().runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(docRef);
            if (!snapshot.exists()) {
                throw new IllegalStateException("Report no longer exists.");
            }

            Map<String, Object> verificationMap = readMapCopy(snapshot, "verification");
            verificationMap.put("overview", cleanSummary);
            verificationMap.put("verified", true);
            verificationMap.put("rejection_reason", null);
            verificationMap.put("verified_at", now);
            verificationMap.put("confidence_score", 0.0);
            verificationMap.put("model_version", "manual_review");

            Map<String, Object> updates = new HashMap<>();
            updates.put("verification", verificationMap);
            updates.put("confidence_score", null);
            updates.put("updated_at", now);
            if (!TextUtils.isEmpty(newSeverity) && !newSeverity.trim().isEmpty()) {
                updates.put("severity", newSeverity.trim().toLowerCase(Locale.US));
            }

            transaction.update(docRef, updates);
            return null;
        }).addOnSuccessListener(unused -> {
            loadReports();
            loadReviewReports();
            mainHandler.post(callback::onSuccess);
        }).addOnFailureListener(e -> {
            CrashlyticsManager.logException(TAG, "Failed updating summary for " + reportId, e);
            String msg = e.getMessage() != null ? e.getMessage() : "Failed to update summary.";
            mainHandler.post(() -> callback.onError(msg));
        });
    }

    @SuppressWarnings("unchecked")
    @NonNull
    private static Map<String, Object> readMapCopy(@NonNull DocumentSnapshot snapshot,
                                                   @NonNull String field) {
        Object raw = snapshot.get(field);
        if (raw instanceof Map) {
            return new HashMap<>((Map<String, Object>) raw);
        }
        return new HashMap<>();
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> readTimelineCopy(@NonNull DocumentSnapshot snapshot) {
        List<Map<String, Object>> result = new ArrayList<>();
        Object rawTimeline = snapshot.get("timeline");
        if (rawTimeline instanceof List) {
            for (Object item : (List<?>) rawTimeline) {
                if (item instanceof Map) {
                    result.add(new HashMap<>((Map<String, Object>) item));
                }
            }
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private static int readLatestUpdateNumber(@NonNull DocumentSnapshot snapshot) {
        Object rawLatest = snapshot.get("latest_update");
        if (rawLatest instanceof Map) {
            Object num = ((Map<String, Object>) rawLatest).get("update_number");
            if (num instanceof Number) {
                return ((Number) num).intValue();
            }
        }
        return 0;
    }

    public void loadReports() {
        FirebaseFirestore db = getDb();
        Task<QuerySnapshot> publicTask = db.collection(COLLECTION_FLOOD_REPORTS)
                .whereEqualTo("public_visible", true)
                .get();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && !user.isAnonymous()) {
            Task<QuerySnapshot> ownTask = db.collection(COLLECTION_FLOOD_REPORTS)
                    .whereEqualTo("reporter_uid", user.getUid())
                    .get();

            Tasks.whenAllComplete(publicTask, ownTask).addOnSuccessListener(tasks -> {
                Map<String, ReportData> merged = new LinkedHashMap<>();
                if (publicTask.isSuccessful() && publicTask.getResult() != null) {
                    collectSnapshots(publicTask.getResult(), merged);
                }
                if (ownTask.isSuccessful() && ownTask.getResult() != null) {
                    collectSnapshots(ownTask.getResult(), merged);
                }
                if (!publicTask.isSuccessful() && !ownTask.isSuccessful()) {
                    Exception err = publicTask.getException() != null
                            ? publicTask.getException() : ownTask.getException();
                    handleLoadError(err);
                    return;
                }
                errorLiveData.postValue(null);
                reportsLiveData.postValue(sortDescending(new ArrayList<>(merged.values())));
            }).addOnFailureListener(this::handleLoadError);
        } else {
            publicTask.addOnSuccessListener(snapshot -> {
                Map<String, ReportData> merged = new LinkedHashMap<>();
                collectSnapshots(snapshot, merged);
                errorLiveData.postValue(null);
                reportsLiveData.postValue(sortDescending(new ArrayList<>(merged.values())));
            }).addOnFailureListener(this::handleLoadError);
        }
    }

    public void createReport(@NonNull ReportData report,
                             @Nullable File snapshotFile,
                             @Nullable File videoFile,
                             @NonNull ReportSubmitCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            dispatchError("Please sign in with your UM account before reporting a hazard!", callback);
            return;
        }
        String email = user.getEmail();
        if (!user.isEmailVerified() || TextUtils.isEmpty(email) || !UM_EMAIL_PATTERN.matcher(email).matches()) {
            dispatchError("A verified @siswa.um.edu.my or @um.edu.my email is required to submit reports.", callback);
            return;
        }

        submittingLiveData.postValue(true);
        errorLiveData.postValue(null);

        Date now = new Date();
        report.setReporterUid(user.getUid());
        if (TextUtils.isEmpty(report.getReporterName())) {
            report.setReporterName(resolveDisplayName(user));
        }
        report.setStatusEnum(ReportStatus.PENDING_VERIFICATION);
        report.setPublicVisible(false);
        if (report.getCreatedAt() == null) {
            report.setCreatedAt(now);
        }
        report.setUpdatedAt(now);

        String reportId = report.getId();
        String photoPath = COLLECTION_FLOOD_REPORTS + "/" + reportId + "/photo.jpg";
        String videoPath = COLLECTION_FLOOD_REPORTS + "/" + reportId + "/video.mp4";

        Task<Uri> photoUploadTask = uploadMediaFile(snapshotFile, photoPath, "image/jpeg");
        Task<Uri> videoUploadTask = uploadMediaFile(videoFile, videoPath, "video/mp4");

        Tasks.whenAllComplete(photoUploadTask, videoUploadTask).addOnCompleteListener(allMediaTask -> {
            if (snapshotFile != null && snapshotFile.exists() && !photoUploadTask.isSuccessful()) {
                Exception err = photoUploadTask.getException();
                submittingLiveData.postValue(false);
                CrashlyticsManager.logException(TAG, "Photo upload failed for report " + reportId, err);
                dispatchError("Failed to upload snapshot photo: " + (err != null ? err.getMessage() : "Unknown error"), callback);
                return;
            }
            if (videoFile != null && videoFile.exists() && !videoUploadTask.isSuccessful()) {
                Exception err = videoUploadTask.getException();
                submittingLiveData.postValue(false);
                CrashlyticsManager.logException(TAG, "Video upload failed for report " + reportId, err);
                dispatchError("Failed to upload video clip: " + (err != null ? err.getMessage() : "Unknown error"), callback);
                return;
            }

            if (photoUploadTask.isSuccessful() && photoUploadTask.getResult() != null) {
                report.setPhotoUrl(photoUploadTask.getResult().toString());
                report.setPhotoStoragePath(photoPath);
            }
            if (videoUploadTask.isSuccessful() && videoUploadTask.getResult() != null) {
                report.setVideoUrl(videoUploadTask.getResult().toString());
                report.setVideoStoragePath(videoPath);
            }

            getDb().collection(COLLECTION_FLOOD_REPORTS)
                    .document(reportId)
                    .set(report.toFirestoreCreateMap())
                    .addOnSuccessListener(unused -> {
                        submittingLiveData.postValue(false);
                        errorLiveData.postValue(null);
                        deleteTempFileQuietly(snapshotFile);
                        deleteTempFileQuietly(videoFile);
                        loadReports();
                        mainHandler.post(() -> callback.onSuccess(report));
                    })
                    .addOnFailureListener(e -> {
                        submittingLiveData.postValue(false);
                        Log.e(TAG, "Firestore create failed for report " + reportId, e);
                        CrashlyticsManager.logException(TAG, "Firestore create failed for report " + reportId, e);
                        dispatchError("Failed to create report: " + e.getMessage(), callback);
                    });
        });
    }

    private Task<Uri> uploadMediaFile(@Nullable File file,
                                      @NonNull String storagePath,
                                      @NonNull String contentType) {
        if (file == null || !file.exists() || file.length() == 0L) {
            return Tasks.forResult(null);
        }

        FirebaseStorage primaryStorage = getStorage();
        return uploadToStorageInstance(primaryStorage, file, storagePath, contentType)
                .continueWithTask(task -> {
                    if (task.isSuccessful()) {
                        return task;
                    }
                    Exception e = task.getException();
                    if (e instanceof StorageException && ((StorageException) e).getErrorCode() == StorageException.ERROR_OBJECT_NOT_FOUND) {
                        String primaryBucket = primaryStorage.getReference().getBucket();
                        String fallbackUrl = resolveFallbackBucketUrl(primaryBucket);
                        if (fallbackUrl != null) {
                            Log.w(TAG, "Primary bucket '" + primaryBucket + "' returned 404; retrying with " + fallbackUrl);
                            return uploadToStorageInstance(
                                    FirebaseStorage.getInstance(fallbackUrl), file, storagePath, contentType)
                                    .continueWithTask(fallbackTask -> {
                                        if (fallbackTask.isSuccessful()) {
                                            return fallbackTask;
                                        }
                                        throw new IOException(
                                                "Firebase Storage bucket '" + primaryBucket + "' not found (404). ", fallbackTask.getException());
                                    });
                        }
                        throw new IOException(
                                "Firebase Storage bucket '" + primaryBucket + "' not found (404).");
                    }
                    throw e != null ? e : new IOException("Upload failed");
                });
    }

    private Task<Uri> uploadToStorageInstance(@NonNull FirebaseStorage storage,
                                                @NonNull File file,
                                                @NonNull String storagePath,
                                                @NonNull String contentType) {
        StorageReference ref = storage.getReference().child(storagePath);
        StorageMetadata metadata = new StorageMetadata.Builder()
                .setContentType(contentType)
                .build();

        UploadTask uploadTask;
        if (file.length() <= 2L * 1024L * 1024L) {
            try {
                byte[] bytes = readFileBytes(file);
                uploadTask = ref.putBytes(bytes, metadata);
            } catch (IOException e) {
                uploadTask = ref.putFile(Uri.fromFile(file), metadata);
            }
        } else {
            uploadTask = ref.putFile(Uri.fromFile(file), metadata);
        }

        return uploadTask.continueWithTask(task -> {
            if (!task.isSuccessful()) {
                Exception e = task.getException();
                throw e != null ? e : new IOException("Upload failed");
            }
            StorageReference uploadedRef = task.getResult() != null
                    ? task.getResult().getStorage() : ref;
            return uploadedRef.getDownloadUrl();
        });
    }

    @Nullable
    private static String resolveFallbackBucketUrl(@Nullable String bucket) {
        if (TextUtils.isEmpty(bucket)) return null;
        if (bucket.endsWith(".firebasestorage.app")) {
            return "gs://" + bucket.replace(".firebasestorage.app", ".appspot.com");
        }
        if (bucket.endsWith(".appspot.com")) {
            return "gs://" + bucket.replace(".appspot.com", ".firebasestorage.app");
        }
        return null;
    }

    private static byte[] readFileBytes(@NonNull File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                bos.write(buffer, 0, read);
            }
            return bos.toByteArray();
        }
    }

    private static void collectSnapshots(@NonNull QuerySnapshot snapshot,
                                         @NonNull Map<String, ReportData> merged) {
        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            try {
                ReportData data = doc.toObject(ReportData.class);
                if (data != null) {
                    if (TextUtils.isEmpty(data.getId())) {
                        data.setId(doc.getId());
                    }
                    merged.put(data.getId(), data);
                }
            } catch (Exception e) {
                CrashlyticsManager.logException(TAG, "Failed parsing report doc " + doc.getId(), e);
            }
        }
    }

    private static List<ReportData> sortDescending(@NonNull List<ReportData> list) {
        list.sort((a, b) -> {
            Date da = a.getCreatedAt() != null ? a.getCreatedAt() : a.getUpdatedAt();
            Date db = b.getCreatedAt() != null ? b.getCreatedAt() : b.getUpdatedAt();
            if (da == null && db == null) return 0;
            if (da == null) return 1;
            if (db == null) return -1;
            return db.compareTo(da);
        });
        return list;
    }

    private void handleLoadError(@Nullable Exception e) {
        String msg = e != null && e.getMessage() != null
                ? e.getMessage()
                : "Failed to load campus hazard reports";
        CrashlyticsManager.logException(TAG, "Failed to load flood reports from Firestore", e);
        errorLiveData.postValue(msg);
    }

    private void dispatchError(@NonNull String message, @NonNull ReportSubmitCallback callback) {
        errorLiveData.postValue(message);
        mainHandler.post(() -> callback.onError(message));
    }

    @NonNull
    private static String resolveDisplayName(@NonNull FirebaseUser user) {
        if (!TextUtils.isEmpty(user.getDisplayName())) {
            return user.getDisplayName();
        }
        String email = user.getEmail();
        if (!TextUtils.isEmpty(email) && email.contains("@")) {
            return email.substring(0, email.indexOf('@'));
        }
        return "UM Student/Staff";
    }

    private static void deleteTempFileQuietly(@Nullable File file) {
        if (file != null && file.exists()) {
            file.delete();
        }
    }
}
