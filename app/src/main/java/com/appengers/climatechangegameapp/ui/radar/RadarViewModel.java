package com.appengers.climatechangegameapp.ui.radar;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.appengers.climatechangegameapp.data.interfaces.DisputeStatusCallback;
import com.appengers.climatechangegameapp.data.interfaces.QuakeCallback;
import com.appengers.climatechangegameapp.data.interfaces.QuakeDetailCallback;
import com.appengers.climatechangegameapp.data.interfaces.ReportActionCallback;
import com.appengers.climatechangegameapp.data.interfaces.ReportDetailCallback;
import com.appengers.climatechangegameapp.data.interfaces.ReportDisputesCallback;
import com.appengers.climatechangegameapp.data.interfaces.ReportSubmitCallback;
import com.appengers.climatechangegameapp.data.interfaces.StatusVotesCallback;
import com.appengers.climatechangegameapp.data.model.CoordinateModel;
import com.appengers.climatechangegameapp.data.model.QuakeEventModel;
import com.appengers.climatechangegameapp.data.model.QuakeFeedModel;
import com.appengers.climatechangegameapp.data.model.ReportData;
import com.appengers.climatechangegameapp.data.enums.ReportStatus;
import com.appengers.climatechangegameapp.data.repository.QuakeRepository;
import com.appengers.climatechangegameapp.data.repository.RadarRepository;
import com.google.firebase.firestore.ListenerRegistration;

import java.io.File;
import java.util.List;

public class RadarViewModel extends AndroidViewModel {

    public enum RadarTab {
        FLOOD_REPORTING,
        QUAKES
    }

    public enum ReportSubFilter {
        ALL_CAMPUS,
        YOUR_REPORTS,
        REVIEWS
    }

    private final QuakeRepository quakeRepository = QuakeRepository.getInstance();
    private final RadarRepository radarRepository = RadarRepository.getInstance();

    private final MutableLiveData<RadarTab> activeTab = new MutableLiveData<>(RadarTab.FLOOD_REPORTING);
    private final MutableLiveData<ReportSubFilter> reportSubFilter = new MutableLiveData<>(ReportSubFilter.ALL_CAMPUS);
    private final MutableLiveData<ReportData> selectedReport = new MutableLiveData<>();
    private final MutableLiveData<QuakeFeedModel> quakeFeed = new MutableLiveData<>();
    private final MutableLiveData<QuakeEventModel> selectedQuakeDetail = new MutableLiveData<>();
    private final MutableLiveData<String> quakeScope = new MutableLiveData<>(QuakeRepository.SCOPE_REGIONAL);
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> quakeDetailLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> quakeDetailError = new MutableLiveData<>();

    @Nullable
    private CoordinateModel userLocation;

    public RadarViewModel(@NonNull Application application) {
        super(application);
        radarRepository.loadReports();
    }

    public LiveData<RadarTab> getActiveTab() {
        return activeTab;
    }

    public LiveData<ReportSubFilter> getReportSubFilter() {
        return reportSubFilter;
    }

    public LiveData<QuakeFeedModel> getQuakeFeed() {
        return quakeFeed;
    }

    public LiveData<QuakeEventModel> getSelectedQuakeDetail() {
        return selectedQuakeDetail;
    }

    public LiveData<String> getQuakeScope() {
        return quakeScope;
    }

    public LiveData<Boolean> isQuakeDetailLoading() {
        return quakeDetailLoading;
    }

    public LiveData<String> getQuakeDetailError() {
        return quakeDetailError;
    }

    public void selectQuakePreview(@Nullable QuakeEventModel preview) {
        selectedQuakeDetail.setValue(preview);
        quakeDetailError.setValue(null);
    }

    public LiveData<List<ReportData>> getFloodReports() {
        return radarRepository.getReports();
    }

    public LiveData<List<ReportData>> getReviewReports() {
        return radarRepository.getReviewReports();
    }

    public LiveData<Boolean> canUpdateReport() {
        return radarRepository.getCanUpdateReport();
    }

    public boolean hasCanUpdateReportEntitlement() {
        return radarRepository.hasCanUpdateReportEntitlement();
    }

    public void refreshUserEntitlement() {
        radarRepository.refreshUserEntitlement();
    }

    public void loadReviewReports() {
        radarRepository.loadReviewReports();
    }

    public void loadReportDisputes(@NonNull String reportId,
                                   @NonNull ReportDisputesCallback callback) {
        radarRepository.loadReportDisputes(reportId, callback);
    }

    public void postReportUpdate(@NonNull String reportId,
                                 @NonNull ReportStatus newStatus,
                                 @Nullable String title,
                                 @NonNull String description,
                                 @NonNull String actorName,
                                 @NonNull String actorRole,
                                 @NonNull ReportActionCallback callback) {
        radarRepository.postReportUpdate(reportId, newStatus, title, description, actorName, actorRole, callback);
    }

    public void reviewReportDecision(@NonNull String reportId,
                                     @NonNull ReportStatus targetStatus,
                                     boolean publicVisible,
                                     @NonNull String title,
                                     @NonNull String note,
                                     @Nullable String updatedSummary,
                                     @NonNull String reviewerName,
                                     @NonNull ReportActionCallback callback) {
        radarRepository.reviewReportDecision(
                reportId, targetStatus, publicVisible, title, note, updatedSummary, reviewerName, callback);
    }

    public void updateReportSummary(@NonNull String reportId, @NonNull String newSummary, @Nullable String newSeverity, @NonNull ReportActionCallback callback) {
        radarRepository.updateReportSummary(reportId, newSummary, newSeverity, callback);
    }

    public LiveData<ReportData> getSelectedReport() {
        return selectedReport;
    }

    public void selectReport(@Nullable ReportData report) {
        selectedReport.setValue(report);
    }

    public ListenerRegistration listenToReport(@NonNull String reportId,
                                               @NonNull ReportDetailCallback callback) {
        return radarRepository.listenToReport(reportId, callback);
    }

    public ListenerRegistration listenToStatusVotes(@NonNull String reportId,
                                                    @NonNull StatusVotesCallback callback) {
        return radarRepository.listenToStatusVotes(reportId, callback);
    }

    public void submitStatusVote(@NonNull String reportId,
                                 @NonNull String vote,
                                 @NonNull ReportActionCallback callback) {
        radarRepository.submitStatusVote(reportId, vote, callback);
    }

    public void checkUserDispute(@NonNull String reportId,
                                 @NonNull DisputeStatusCallback callback) {
        radarRepository.checkUserDispute(reportId, callback);
    }

    public void submitDispute(@NonNull String reportId,
                              @NonNull String reason,
                              @Nullable String note,
                              @NonNull ReportActionCallback callback) {
        radarRepository.submitDispute(reportId, reason, note, callback);
    }

    public LiveData<Boolean> isSubmittingReport() {
        return radarRepository.isSubmitting();
    }

    public LiveData<String> getReportError() {
        return radarRepository.getError();
    }

    public LiveData<Boolean> isLoading() {
        return loading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void setActiveTab(@NonNull RadarTab tab) {
        if (activeTab.getValue() == tab) return;
        activeTab.setValue(tab);
        if (tab == RadarTab.QUAKES && quakeFeed.getValue() == null) {
            loadQuakes();
        }
    }

    public void setReportSubFilter(@NonNull ReportSubFilter filter) {
        if (reportSubFilter.getValue() == filter) return;
        reportSubFilter.setValue(filter);
    }

    public void setUserLocation(@Nullable CoordinateModel location) {
        this.userLocation = location;
    }

    @Nullable
    public CoordinateModel getUserLocation() {
        return userLocation;
    }

    public void setQuakeScope(@NonNull String scope) {
        if (scope.equals(quakeScope.getValue())) return;
        quakeScope.setValue(scope);
        loadQuakes();
    }

    public void loadReports() {
        radarRepository.loadReports();
        radarRepository.refreshUserEntitlement();
        if (radarRepository.hasCanUpdateReportEntitlement()) {
            radarRepository.loadReviewReports();
        }
    }

    public void createHazardReport(@NonNull ReportData report,
                                   @Nullable File snapshotFile,
                                   @Nullable File videoFile,
                                   @NonNull ReportSubmitCallback callback) {
        radarRepository.createReport(report, snapshotFile, videoFile, callback);
    }

    public void loadQuakes() {
        loading.setValue(true);
        errorMessage.setValue(null);

        String scope = quakeScope.getValue() != null
                ? quakeScope.getValue()
                : QuakeRepository.SCOPE_REGIONAL;

        quakeRepository.fetchQuakes(scope, null, userLocation, new QuakeCallback() {
            @Override
            public void onSuccess(QuakeFeedModel feed) {
                loading.setValue(false);
                errorMessage.setValue(null);
                quakeFeed.setValue(feed);
            }

            @Override
            public void onError(String message) {
                loading.setValue(false);
                errorMessage.setValue(message != null ? message : "Failed to load earthquakes");
            }
        });
    }

    public void loadQuakeDetail(@NonNull String quakeId) {
        quakeDetailLoading.setValue(true);
        quakeDetailError.setValue(null);

        quakeRepository.fetchQuakeDetail(quakeId, userLocation, new QuakeDetailCallback() {
            @Override
            public void onSuccess(QuakeEventModel quake) {
                quakeDetailLoading.setValue(false);
                quakeDetailError.setValue(null);
                selectedQuakeDetail.setValue(quake);
            }

            @Override
            public void onError(String message) {
                quakeDetailLoading.setValue(false);
                quakeDetailError.setValue(message != null ? message : "Failed to load earthquake details");
            }
        });
    }

    public void clearSelectedQuakeDetail() {
        selectedQuakeDetail.setValue(null);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        quakeRepository.cancelInflight();
    }
}
