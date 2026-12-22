package com.appengers.climatechangegameapp.data.model;

import com.appengers.climatechangegameapp.data.enums.PreparednessItemStatus;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.PropertyName;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PreparednessContainerModel {

    private String id = UUID.randomUUID().toString();
    private String name;
    private String locationNote;
    private List<PreparednessItem> items = new ArrayList<>();
    private Date lastUpdated;
    private boolean synced;

    public PreparednessContainerModel() {
        this.lastUpdated = new Date();
        this.synced = false;
    }

    public PreparednessContainerModel(String id, String name, String locationNote, List<PreparednessItem> items, Date lastUpdated, boolean synced) {
        this.id = id != null ? id : UUID.randomUUID().toString();
        this.name = name;
        this.locationNote = locationNote;
        this.items = items != null ? items : new ArrayList<>();
        this.lastUpdated = lastUpdated != null ? lastUpdated : new Date();
        this.synced = synced;
    }

    @Exclude
    public int getItemsCount() {
        return items != null ? items.size() : 0;
    }

    @Exclude
    public int getItemsReadyCount() {
        if (items == null) return 0;
        int count = 0;
        for (PreparednessItem item : items) {
            if (item.getStatus() == PreparednessItemStatus.STATUS_READY) {
                count++;
            }
        }
        return count;
    }

    @Exclude
    public int getItemsCheckedDueCount() {
        if (items == null) return 0;
        int count = 0;
        for (PreparednessItem item : items) {
            if (item.getStatus() == PreparednessItemStatus.STATUS_CHECKED_DUE) {
                count++;
            }
        }
        return count;
    }

    @Exclude
    public int getItemsExpiredCount() {
        if (items == null) return 0;
        int count = 0;
        for (PreparednessItem item : items) {
            if (item.getStatus() == PreparednessItemStatus.STATUS_EXPIRED) {
                count++;
            }
        }
        return count;
    }

    @Exclude
    public int getItemsExpiredSoonCount() {
        if (items == null) return 0;
        int count = 0;
        for (PreparednessItem item : items) {
            if (item.getStatus() == PreparednessItemStatus.STATUS_EXPIRED_SOON) {
                count++;
            }
        }
        return count;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("name", name != null ? name : "");
        obj.put("location_note", locationNote != null ? locationNote : "");
        obj.put("last_updated", lastUpdated != null ? lastUpdated.getTime() : System.currentTimeMillis());
        obj.put("synced", synced);

        JSONArray itemsArray = new JSONArray();
        if (items != null) {
            for (PreparednessItem item : items) {
                if (item != null) {
                    itemsArray.put(item.toJson());
                }
            }
        }
        obj.put("items", itemsArray);

        return obj;
    }

    public static PreparednessContainerModel fromJson(JSONObject obj) throws JSONException {
        if (obj == null) return null;
        PreparednessContainerModel container = new PreparednessContainerModel();
        container.setId(obj.optString("id", UUID.randomUUID().toString()));
        container.setName(obj.optString("name", ""));
        container.setLocationNote(obj.optString("location_note", ""));
        container.setLastUpdated(new Date(obj.optLong("last_updated", System.currentTimeMillis())));
        container.setSynced(obj.optBoolean("synced", false));

        List<PreparednessItem> parsedItems = new ArrayList<>();
        JSONArray itemsArray = obj.optJSONArray("items");
        if (itemsArray != null) {
            for (int i = 0; i < itemsArray.length(); i++) {
                PreparednessItem item = PreparednessItem.fromJson(itemsArray.optJSONObject(i));
                if (item != null) {
                    parsedItems.add(item);
                }
            }
        }
        container.setItems(parsedItems);
        return container;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("name", name != null ? name : "");
        map.put("location_note", locationNote != null ? locationNote : "");
        map.put("last_updated", lastUpdated != null ? lastUpdated : new Date());

        List<Map<String, Object>> itemsMap = new ArrayList<>();
        if (items != null) {
            for (PreparednessItem item : items) {
                if (item != null) {
                    itemsMap.add(item.toMap());
                }
            }
        }
        map.put("items", itemsMap);
        return map;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @PropertyName("location_note")
    public String getLocationNote() {
        return locationNote;
    }

    @PropertyName("location_note")
    public void setLocationNote(String locationNote) {
        this.locationNote = locationNote;
    }

    public List<PreparednessItem> getItems() {
        return items;
    }

    public void setItems(List<PreparednessItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    @PropertyName("last_updated")
    public Date getLastUpdated() {
        return lastUpdated;
    }

    @PropertyName("last_updated")
    public void setLastUpdated(Date lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public boolean isSynced() {
        return synced;
    }

    public void setSynced(boolean synced) {
        this.synced = synced;
    }
}
