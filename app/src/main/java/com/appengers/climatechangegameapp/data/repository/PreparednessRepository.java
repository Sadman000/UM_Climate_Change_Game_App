package com.appengers.climatechangegameapp.data.repository;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.appengers.climatechangegameapp.data.model.PreparednessContainerModel;
import com.appengers.climatechangegameapp.data.model.PreparednessItem;
import com.appengers.climatechangegameapp.services.notifications.PreparednessReminderScheduler;
import com.appengers.climatechangegameapp.utils.CrashlyticsManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONArray;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PreparednessRepository {
    private static final String TAG = "PreparednessRepository";
    private static final String FIRESTORE_DB_ID = "sgp-1";
    private static final String FILE_NAME = "preparedness_data.json";
    private static final Object FILE_LOCK = new Object();
    private final Context appContext;
    private final File storageFile;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final MutableLiveData<List<PreparednessContainerModel>> bagsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> syncErrorLiveData = new MutableLiveData<>();

    public PreparednessRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.storageFile = new File(appContext.getFilesDir(), FILE_NAME);
        loadStorage();
    }

    public LiveData<List<PreparednessContainerModel>> getContainerModel() {
        return bagsLiveData;
    }

    public LiveData<String> getSyncError() {
        return syncErrorLiveData;
    }

    public void loadStorage() {
        executorService.execute(() -> {
            List<PreparednessContainerModel> data = readFromLocalStorage();
            bagsLiveData.postValue(data);
            PreparednessReminderScheduler.ensureFutureItemsScheduled(appContext, data);
            syncContainerToFirebaseIfAvailable(data);
        });
    }

    public void clearLocalAndSync() {
        executorService.execute(() -> {
            synchronized (FILE_LOCK) {
                if (storageFile.exists()) {
                    storageFile.delete();
                }
            }
            PreparednessReminderScheduler.cancelAllItemReminders(appContext);
            List<PreparednessContainerModel> empty = new ArrayList<>();
            bagsLiveData.postValue(empty);
            syncContainerToFirebaseIfAvailable(empty);
        });
    }

    /**
     * Container operations~! >.<
     */

    /**
     * To upsert the container to local storage~
     * @param container -- the PreparednessContainerModel that needs to be upserted
     */
    public void upsertContainer(PreparednessContainerModel container) {
        executorService.execute(() -> {
            List<PreparednessContainerModel> data = readFromLocalStorage();
            container.setLastUpdated(new Date());
            container.setSynced(false);

            boolean isUpdateOperation = false;
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i).getId().equals(container.getId())) {
                    isUpdateOperation = true;
                    data.set(i, container);
                    break;
                }
            }
            if (!isUpdateOperation) {
                data.add(0, container);
            }

            writeLocalStorage(data);
            bagsLiveData.postValue(new ArrayList<>(data));
            upsertContainerToFirebase(container);
        });
    }

    /**
     * To upsert the item to local storage~
     * @param containerId
     * @param item
     */
    public void upsertItem(String containerId, PreparednessItem item) {
        executorService.execute(() -> {
            List<PreparednessContainerModel> data = readFromLocalStorage();

            for (PreparednessContainerModel container : data) {
                if (container.getId().equals(containerId)) {
                    item.setBagId(containerId);
                    item.setUpdatedAt(new Date());

                    boolean isUpdateOperation = false;
                    for (int i = 0; i < container.getItems().size(); i++) {
                        if (container.getItems().get(i).getId().equals(item.getId())) {
                            isUpdateOperation = true;
                            container.getItems().set(i, item);
                            break;
                        }
                    }
                    if (!isUpdateOperation) {
                        container.getItems().add(0, item);
                    }

                    container.setSynced(false);
                    container.setLastUpdated(new Date());

                    writeLocalStorage(data);
                    bagsLiveData.postValue(new ArrayList<>(data));
                    upsertContainerToFirebase(container);
                    PreparednessReminderScheduler.scheduleForItem(appContext, item);
                    return;
                }
            }
        });
    }

    public void moveItem(String fromContainerId, String toContainerId, String itemId) {
        if (fromContainerId == null || toContainerId == null || itemId == null
                || fromContainerId.equals(toContainerId)) {
            return;
        }
        executorService.execute(() -> {
            List<PreparednessContainerModel> data = readFromLocalStorage();
            PreparednessContainerModel source = null;
            PreparednessContainerModel target = null;
            for (PreparednessContainerModel c : data) {
                if (fromContainerId.equals(c.getId())) source = c;
                if (toContainerId.equals(c.getId())) target = c;
            }
            if (source == null || target == null) return;

            PreparednessItem movingItem = null;
            for (int i = 0; i < source.getItems().size(); i++) {
                if (itemId.equals(source.getItems().get(i).getId())) {
                    movingItem = source.getItems().remove(i);
                    break;
                }
            }
            if (movingItem == null) return;

            Date now = new Date();
            movingItem.setBagId(toContainerId);
            movingItem.setUpdatedAt(now);
            target.getItems().add(0, movingItem);

            source.setLastUpdated(now);
            source.setSynced(false);
            target.setLastUpdated(now);
            target.setSynced(false);

            writeLocalStorage(data);
            bagsLiveData.postValue(new ArrayList<>(data));
            upsertContainerToFirebase(source);
            upsertContainerToFirebase(target);
            PreparednessReminderScheduler.scheduleForItem(appContext, movingItem);
        });
    }

    /**
     * To delete the container >.<
     * @param containerId
     */
    public void deleteContainer(String containerId) {
        executorService.execute(() -> {
            List<PreparednessContainerModel> data = readFromLocalStorage();
            List<String> removedItemIds = new ArrayList<>();
            for (PreparednessContainerModel container : data) {
                if (container.getId().equals(containerId)) {
                    for (PreparednessItem item : container.getItems()) {
                        removedItemIds.add(item.getId());
                    }
                }
            }
            data.removeIf(container -> container.getId().equals(containerId));

            writeLocalStorage(data);
            bagsLiveData.postValue(new ArrayList<>(data));
            for (String itemId : removedItemIds) {
                PreparednessReminderScheduler.cancelForItem(appContext, itemId);
            }

            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null || user.isAnonymous()) return;
            FirebaseFirestore db = getDb();
            db.collection("users").document(user.getUid())
                    .collection("preparedness_data").document(containerId).delete()
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Firestore delete failed", e);
                        CrashlyticsManager.logException("PREPAREDNESS_FIRESTORE_DELETE", "Failed to delete container from Firestore", e);
                        syncErrorLiveData.postValue("Cloud delete failed: " + e.getMessage());
                    });

        });
    }

    /**
     * To delete the item inside the preparedness container!
     * @param containerId
     * @param itemId
     */
    public void deleteItem(String containerId, String itemId) {
        executorService.execute(() -> {
            List<PreparednessContainerModel> data = readFromLocalStorage();
            for (PreparednessContainerModel container : data) {
                if (container.getId().equals(containerId)) {
                    container.getItems().removeIf(item -> item.getId().equals(itemId));
                    container.setSynced(false);
                    container.setLastUpdated(new Date());

                    writeLocalStorage(data);
                    bagsLiveData.postValue(new ArrayList<>(data));
                    upsertContainerToFirebase(container);
                    PreparednessReminderScheduler.cancelForItem(appContext, itemId);
                    return;
                }
            }
        });
    }

    /**
     * To mark the item as checked
     * @param containerId
     * @param itemId
     */
    public void markItemChecked(String containerId, String itemId) {
        executorService.execute(() -> {
            List<PreparednessContainerModel> data = readFromLocalStorage();

            for (PreparednessContainerModel container : data) {
                if (container.getId().equals(containerId)) {
                    for (PreparednessItem item : container.getItems()) {
                        if (item.getId().equals(itemId)) {
                            item.markChecked();
                            container.setLastUpdated(new Date());
                            container.setSynced(false);

                            writeLocalStorage(data);
                            bagsLiveData.postValue(new ArrayList<>(data));
                            syncContainerToFirebaseIfAvailable(data);
                            PreparednessReminderScheduler.scheduleForItem(appContext, item);
                            break;
                        }
                    }
                }
            }
        });
    }

    /**
     * Firebase stuff here xd
     */

    private FirebaseFirestore getDb() {
        return FirebaseFirestore.getInstance(FIRESTORE_DB_ID);
    }

    /**
     * To upsert the container to firebase
     * @param container -- the PreparednessContainerModel that needs to be upserted
     */
    private void upsertContainerToFirebase(PreparednessContainerModel container) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) return;

        FirebaseFirestore db = getDb();
        db.collection("users").document(user.getUid())
                .collection("preparedness_data").document(container.getId())
                .set(container.toMap())
                .addOnSuccessListener(unused -> executorService.execute(() -> {
                    syncErrorLiveData.postValue(null);
                    List<PreparednessContainerModel> data = readFromLocalStorage();
                    for (PreparednessContainerModel localContainer : data) {
                        if (localContainer.getId().equals(container.getId())) {
                            localContainer.setSynced(true);
                            break;
                        }
                    }
                    writeLocalStorage(data);
                    bagsLiveData.postValue(new ArrayList<>(data));
                }))
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Firestore upsert failed for container " + container.getId(), e);
                    CrashlyticsManager.logException("PREPAREDNESS_FIRESTORE_UPSERT", "Failed to upsert container to Firestore", e);
                    syncErrorLiveData.postValue("Cloud sync failed: " + e.getMessage());
                });
    }


    /**
     * To sync the data with the firebase, and take whatever data is newer~
     * @param data List<PreparednessContainerModel> -- the data that needs to be synced!
     */
    private void syncContainerToFirebaseIfAvailable(List<PreparednessContainerModel> data) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) return;

        for (PreparednessContainerModel container : data) {
            if (!container.isSynced()) {
                upsertContainerToFirebase(container);
            }
        }

        FirebaseFirestore db = getDb();
        db.collection("users").document(user.getUid())
                .collection("preparedness_data").get()
                .addOnSuccessListener(queryDocumentSnapshots -> executorService.execute(() -> {
                   List<PreparednessContainerModel> latestLocalData = readFromLocalStorage();
                   Map<String, PreparednessContainerModel> mergedMap = new HashMap<>();
                   for (PreparednessContainerModel local : latestLocalData) {
                        mergedMap.put(local.getId(), local);
                   }

                   boolean changed = false;
                   for (DocumentSnapshot snapshot : queryDocumentSnapshots.getDocuments()) {
                        PreparednessContainerModel remote = snapshot.toObject(PreparednessContainerModel.class);
                        if (remote == null) continue;

                        remote.setId(snapshot.getId());
                        remote.setSynced(true);

                        PreparednessContainerModel local = mergedMap.get(remote.getId());
                        Date remoteUpdated = remote.getLastUpdated();
                        Date localUpdated = local != null ? local.getLastUpdated() : null;
                        if (local == null || (remoteUpdated != null && (localUpdated == null || remoteUpdated.after(localUpdated)))) {
                            if (remote.getLastUpdated() == null) {
                                remote.setLastUpdated(new Date());
                            }
                            mergedMap.put(remote.getId(), remote);
                            changed = true;
                        }
                   }
                   if (changed) {
                       List<PreparednessContainerModel> newData = new ArrayList<>(mergedMap.values());
                       // sort by last updated >.<
                       newData.sort((o1, o2) -> {
                           Date d1 = o1.getLastUpdated();
                           Date d2 = o2.getLastUpdated();
                           if (d1 == null && d2 == null) return 0;
                           if (d1 == null) return 1;
                           if (d2 == null) return -1;
                           return d2.compareTo(d1);
                       });
                       writeLocalStorage(newData);
                       bagsLiveData.postValue(new ArrayList<>(newData));
                       for (PreparednessContainerModel c : newData) {
                           for (PreparednessItem item : c.getItems()) {
                               PreparednessReminderScheduler.scheduleForItem(appContext, item);
                           }
                       }
                   }
                }))
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Firestore fetch failed", e);
                    CrashlyticsManager.logException("PREPAREDNESS_FIRESTORE_FETCH", "Failed to fetch containers from Firestore", e);
                    syncErrorLiveData.postValue("Cloud fetch failed: " + e.getMessage());
                });
    }

    /**
     * I/O stuff here~!
     */

    /**
     * snapshot reader (made this for background workers, the notification so it can read safely)
     */
    public static List<PreparednessContainerModel> readLocalContainersSnapshot(@NonNull Context context) {
        File file = new File(context.getApplicationContext().getFilesDir(), FILE_NAME);
        return readContainersFromFile(file);
    }

    /**
     * To load the data from local storage
     * @return List<PreparednessContainerModel> -- the local storage data >.<
     */
    private List<PreparednessContainerModel> readFromLocalStorage() {
        return readContainersFromFile(storageFile);
    }

    private static List<PreparednessContainerModel> readContainersFromFile(File file) {
        synchronized (FILE_LOCK) {
            List<PreparednessContainerModel> preparednessContainerModelList = new ArrayList<>();
            if (!file.exists()) return preparednessContainerModelList;

            try (FileInputStream fis = new FileInputStream(file)) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                JSONArray array = new JSONArray(sb.toString());
                for (int i = 0; i < array.length(); i++) {
                    preparednessContainerModelList.add(PreparednessContainerModel.fromJson(array.getJSONObject(i)));
                }
            } catch (Exception e) {
                CrashlyticsManager.logException("PREPAREDNESS_READ_LOCALSTORAGE", "Failed to read data from local storage" + e);
            }
            return preparednessContainerModelList;
        }
    }

    /**
     * To write the data to local storage
     * @param data - the PreparednessContainerModel data
     */
    private void writeLocalStorage(List<PreparednessContainerModel> data) {
        synchronized (FILE_LOCK) {
            try {
                JSONArray array = new JSONArray();
                for (PreparednessContainerModel container : data) {
                    array.put(container.toJson());
                }
                try (FileOutputStream fos = new FileOutputStream(storageFile, false)) {
                    fos.write(array.toString().getBytes(StandardCharsets.UTF_8));
                }
            } catch (Exception e) {
                CrashlyticsManager.logException("PREPAREDNESS_WRITE_LOCALSTORAGE", "Failed to write data to local storage" + e);
            }
        }
    }


}
