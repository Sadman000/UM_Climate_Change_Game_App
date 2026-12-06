package com.appengers.climatechangegameapp.data.model;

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
    private List<PreparednessItem> items;
    private Date lastUpdated;
    private boolean synced;

    public PreparednessContainerModel() {
        this.lastUpdated = new Date();
        this.synced = false;
    }

    public PreparednessContainerModel(String id, String name, String locationNote, List<PreparednessItem> items, Date lastUpdated, boolean synced) {
        this.id = id;
        this.name = name;
        this.locationNote = locationNote;
        this.items = items;
        this.lastUpdated = lastUpdated;
        this.synced = synced;
    }

    public int getItemsCount() {
        return items.size();
    }

    public int getItemsReadyCount() {
        int count = 0;
        for (PreparednessItem item : items) {
            if (item.getStatus() == PreparednessItemStatus.STATUS_READY) {
                count++;
            }
        }
        return count;
    }

    public int getItemsCheckedDueCount() {
        int count = 0;
        for (PreparednessItem item : items) {
            if (item.getStatus() == PreparednessItemStatus.STATUS_CHECKED_DUE) {
                count++;
            }
        }
        return count;
    }

    public int getItemsExpiredCount() {
        int count = 0;
        for (PreparednessItem item : items) {
            if (item.getStatus() == PreparednessItemStatus.STATUS_EXPIRED) {
                count++;
            }
        }
        return count;
    }

    public int getItemsExpiredSoonCount() {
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
        obj.put("name", name);
        obj.put("location_note", locationNote);
        obj.put("last_updated", lastUpdated.getTime());
        obj.put("synced", synced);

        JSONArray itemsArray = new JSONArray();
        for (PreparednessItem item : items) {
            itemsArray.put(item.toJson());
        }
        obj.put("items", itemsArray);

        return obj;
    }

    public static PreparednessContainerModel fromJson(JSONObject obj) throws JSONException {
        if (obj == null) return null;
        PreparednessContainerModel container = new PreparednessContainerModel();
        container.setId(obj.getString("id"));
        container.setName(obj.getString("name"));
        container.setLocationNote(obj.getString("location_note"));
        container.setLastUpdated(new Date(obj.getLong("last_updated")));
        container.setSynced(obj.getBoolean("synced"));

        container.setItems(new ArrayList<>());
        if (obj.has("items")) {
            JSONArray itemsArray = obj.getJSONArray("items");
            for (int i = 0; i < itemsArray.length(); i++) {
                container.items.add(PreparednessItem.fromJson(itemsArray.getJSONObject(i)));
            }
        }
        return container;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("name", name);
        map.put("location_note", locationNote);
        map.put("last_updated", lastUpdated);

        List itemsMap = new ArrayList();
        for (PreparednessItem item : items) {
            itemsMap.add(item.toMap());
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

    public String getLocationNote() {
        return locationNote;
    }

    public void setLocationNote(String locationNote) {
        this.locationNote = locationNote;
    }

    public List<PreparednessItem> getItems() {
        return items;
    }

    public void setItems(List<PreparednessItem> items) {
        this.items = items;
    }

    public Date getLastUpdated() {
        return lastUpdated;
    }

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
