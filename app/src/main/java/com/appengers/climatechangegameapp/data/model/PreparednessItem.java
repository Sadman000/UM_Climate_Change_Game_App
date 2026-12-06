package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PreparednessItem {

    private String id = UUID.randomUUID().toString();
    private String bagId;
    private String name;
    private PreparednessCategory category;
    private int quantity;
    private String unit;
    private int checkIntervalDays; // 30,90 <- the maintenance cycle
    private String notes;
    @Nullable
    private Date updatedAt;

    @Nullable
    private Date expiresAt;

    @Nullable
    private Date lastCheckedAt;
    @Nullable
    private Date nextCheckAt;

    public PreparednessItem() {
        this.updatedAt = new Date();
    }

    public PreparednessItem(String id, String bagId, String name, PreparednessCategory category, int quantity, String unit, int checkIntervalDays, String notes, @Nullable Date updatedAt, @Nullable Date expiresAt, @Nullable Date lastCheckedAt, @Nullable Date nextCheckAt) {
        this.id = id;
        this.bagId = bagId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.unit = unit;
        this.checkIntervalDays = checkIntervalDays;
        this.notes = notes;
        this.updatedAt = updatedAt;
        this.expiresAt = expiresAt;
        this.lastCheckedAt = lastCheckedAt;
        this.nextCheckAt = nextCheckAt;
    }

    /**
     * To mark the item when it is checked for functionality!
     */
    public void markChecked() {
        if (checkIntervalDays <= 0) return;
        this.lastCheckedAt = new Date();
        this.nextCheckAt = new Date(this.lastCheckedAt.getTime() + this.checkIntervalDays * 24 * 60 * 60 * 1000);
    }


    public PreparednessItemStatus getStatus() {
        Date now = new Date();

        // 1. check if expired
        if (expiresAt != null && expiresAt.before(now))
            return PreparednessItemStatus.STATUS_EXPIRED;

        // 2. expire soon~ (within 15 days)
        if (expiresAt != null) {
            long diff = expiresAt.getTime() - now.getTime();
            long days = diff / (24 * 60 * 60 * 1000);

            if (days <= 15)
                return PreparednessItemStatus.STATUS_EXPIRED_SOON;
        }

        // 3. check soon (80% of the check interval has elapsed)
        if (lastCheckedAt != null && checkIntervalDays > 0) {
            long diff = now.getTime() - lastCheckedAt.getTime();
            long days = diff / (24 * 60 * 60 * 1000);

            if (days >= checkIntervalDays * 80)
                return PreparednessItemStatus.STATUS_CHECK_SOON;
        }

        // 4. check is due
        if (nextCheckAt != null && nextCheckAt.before(now))
            return PreparednessItemStatus.STATUS_CHECKED_DUE;

        // 5. ready
        return PreparednessItemStatus.STATUS_READY;
    }


    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("bag_id", bagId);
        obj.put("name", name);
        obj.put("category", category.getCategory());
        obj.put("quantity", quantity);
        obj.put("unit", unit);
        obj.put("check_interval_days", checkIntervalDays);
        obj.put("notes", notes);
        if (updatedAt != null) {
            obj.put("updated_at", updatedAt.getTime());
        }
        if (expiresAt != null) {
            obj.put("expires_at", expiresAt.getTime());
        }
        if (lastCheckedAt != null) {
            obj.put("last_checked_at", lastCheckedAt.getTime());
        }
        if (nextCheckAt != null) {
            obj.put("next_check_at", nextCheckAt.getTime());
        }
        return obj;
    }

    public static PreparednessItem fromJson(JSONObject obj) throws JSONException {
        if (obj == null) return null;
        String id = obj.getString("id");
        String bagId = obj.getString("bag_id");
        String name = obj.getString("name");
        PreparednessCategory category = PreparednessCategory.valueOf(obj.getString("category"));
        int quantity = obj.getInt("quantity");
        String unit = obj.getString("unit");
        int checkIntervalDays = obj.getInt("check_interval_days");
        String notes = obj.getString("notes");
        Date updatedAt = obj.has("updated_at") ? new Date(obj.getLong("updated_at")) : null;
        Date expiresAt = obj.has("expires_at") ? new Date(obj.getLong("expires_at")) : null;
        Date lastCheckedAt = obj.has("last_checked_at") ? new Date(obj.getLong("last_checked_at")) : null;
        Date nextCheckAt = obj.has("next_check_at") ? new Date(obj.getLong("next_check_at")) : null;

        return new PreparednessItem(id, bagId, name, category, quantity, unit, checkIntervalDays, notes, updatedAt, expiresAt, lastCheckedAt, nextCheckAt);
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("bag_id", bagId);
        map.put("name", name);
        map.put("category", category.getCategory());
        map.put("quantity", quantity);
        map.put("unit", unit);
        map.put("check_interval_days", checkIntervalDays);
        map.put("notes", notes);
        map.put("updated_at", updatedAt);
        map.put("expires_at", expiresAt);
        map.put("last_checked_at", lastCheckedAt);
        map.put("next_check_at", nextCheckAt);
        return map;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBagId() {
        return bagId;
    }

    public void setBagId(String bagId) {
        this.bagId = bagId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PreparednessCategory getCategory() {
        return category;
    }

    public void setCategory(PreparednessCategory category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public int getCheckIntervalDays() {
        return checkIntervalDays;
    }

    public void setCheckIntervalDays(int checkIntervalDays) {
        this.checkIntervalDays = checkIntervalDays;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Nullable
    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(@Nullable Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Nullable
    public Date getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(@Nullable Date expiresAt) {
        this.expiresAt = expiresAt;
    }

    @Nullable
    public Date getLastCheckedAt() {
        return lastCheckedAt;
    }

    public void setLastCheckedAt(@Nullable Date lastCheckedAt) {
        this.lastCheckedAt = lastCheckedAt;
    }

    @Nullable
    public Date getNextCheckAt() {
        return nextCheckAt;
    }

    public void setNextCheckAt(@Nullable Date nextCheckAt) {
        this.nextCheckAt = nextCheckAt;
    }
}
