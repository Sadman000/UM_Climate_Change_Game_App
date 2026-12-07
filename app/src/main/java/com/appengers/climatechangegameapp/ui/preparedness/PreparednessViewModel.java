package com.appengers.climatechangegameapp.ui.preparedness;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.appengers.climatechangegameapp.data.model.PreparednessContainerModel;
import com.appengers.climatechangegameapp.data.model.PreparednessItem;
import com.appengers.climatechangegameapp.data.repository.PreparednessRepository;

import java.util.List;

public class PreparednessViewModel extends AndroidViewModel {
    private final PreparednessRepository repository;
    private final MutableLiveData<String> selectedItemId = new MutableLiveData<>();
    private final MutableLiveData<String> selectedContainerId = new MutableLiveData<>();
    private final MediatorLiveData<PreparednessContainerModel> selectedContainer = new MediatorLiveData<>();
    private final MediatorLiveData<PreparednessItem> selectedItem = new MediatorLiveData<>();


    public PreparednessViewModel(@NonNull Application application) {
        super(application);
        repository = new PreparednessRepository(application.getApplicationContext());

        // so it listens to the change in selection, and the change in the container model
        selectedContainer.addSource(selectedContainerId, id -> resolveSelectedContainer(selectedContainerId.getValue(), repository.getContainerModel().getValue()));
        selectedContainer.addSource(repository.getContainerModel(), containers -> resolveSelectedContainer(selectedContainerId.getValue(), containers));

        // same here >.<
        selectedItem.addSource(selectedItemId, id -> resolveSelectedItem(selectedItemId.getValue(), selectedContainerId.getValue(), repository.getContainerModel().getValue()));
        selectedItem.addSource(repository.getContainerModel(), (containers) -> resolveSelectedItem(selectedItemId.getValue(), selectedContainerId.getValue(), containers));
    }

    public void refreshAndSync() {
        repository.loadStorage();
    }

    public void replaceLocalWithCloud() {
        repository.clearLocalAndSync();
    }

    public LiveData<List<PreparednessContainerModel>> getContainerModel() {
        return repository.getContainerModel();
    }

    public LiveData<String> getSyncError() {
        return repository.getSyncError();
    }

    public LiveData<PreparednessContainerModel> getSelectedContainer() {
        return selectedContainer;
    }

    public LiveData<PreparednessItem> getSelectedItem() {
        return selectedItem;
    }

    public void selectContainer(String containerId) {
        selectedContainerId.setValue(containerId);
    }

    public void selectItem(String containerId, String itemId) {
        selectedItemId.setValue(itemId);
        selectedContainerId.setValue(containerId);
    }

    public void upsertContainer(PreparednessContainerModel container) {
        repository.upsertContainer(container);
    }

    public void deleteContainer(String containerId) {
        repository.deleteContainer(containerId);
        if (containerId.equals(selectedContainerId.getValue())) {
            selectedContainerId.setValue(null);
            selectedItemId.setValue(null);
        }
    }

    public void upsertItem(PreparednessItem item) {
        repository.upsertItem(selectedContainerId.getValue(), item);
    }

    public void deleteItem(String bagId, String itemId) {
        repository.deleteItem(bagId, itemId);
        if (itemId.equals(selectedItemId.getValue())) {
            selectedItemId.setValue(null);
        }
    }

    public void markItemChecked(String containerId, String itemId) {
        repository.markItemChecked(containerId, itemId);
    }

    public void moveItem(String fromContainerId, String toContainerId, String itemId) {
        repository.moveItem(fromContainerId, toContainerId, itemId);
        if (itemId != null && itemId.equals(selectedItemId.getValue())) {
            selectedItemId.setValue(null);
        }
    }

    /**
     * To resolve, so it autoupdates the container~!
     * @param containerId
     * @param containers
     */
    private void resolveSelectedContainer(String containerId, List<PreparednessContainerModel> containers) {
        if (containerId == null || containers == null) {
            selectedContainer.setValue(null);
            return;
        }

        for (PreparednessContainerModel container : containers) {
            if (container.getId().equals(containerId)) {
                selectedContainer.setValue(container);
                return;
            }
        }

        selectedContainer.setValue(null);
    }

    /**
     * To resolve, so it autoupdates item >.<
     * @param itemId
     * @param bagId
     * @param containers
     */
    private void resolveSelectedItem(String itemId, String bagId, List<PreparednessContainerModel> containers) {
        if (itemId == null || bagId == null || containers == null) {
            selectedItem.setValue(null);
            return;
        }

        for (PreparednessContainerModel container : containers) {
            if (container.getId().equals(bagId)) {
                for (PreparednessItem item : container.getItems()) {
                    if (item.getId().equals(itemId)) {
                        selectedItem.setValue(item);
                        return;
                    }
                }
            }
        }
        selectedItem.setValue(null);
    }


}
