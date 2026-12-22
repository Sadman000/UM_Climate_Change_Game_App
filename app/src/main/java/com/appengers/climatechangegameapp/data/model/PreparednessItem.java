package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.data.enums.PreparednessCategory;
import com.appengers.climatechangegameapp.data.enums.PreparednessItemStatus;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.PropertyName;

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
    private PreparednessCategory category = PreparednessCategory.OTHERS;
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
        this.id = id != null ? id : UUID.randomUUID().toString();
        this.bagId = bagId;
        this.name = name;
        this.category = category != null ? category : PreparednessCategory.OTHERS;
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
        this.nextCheckAt = new Date(this.lastCheckedAt.getTime() + this.checkIntervalDays * 24L * 60 * 60 * 1000);
    }


    @Exclude
    public PreparednessItemStatus getStatus() {
        Date now = new Date();

        // 1. check if expired
        if (expiresAt != null && expiresAt.before(now))
            return PreparednessItemStatus.STATUS_EXPIRED;

        // 2. check is due
        if (nextCheckAt != null && nextCheckAt.before(now))
            return PreparednessItemStatus.STATUS_CHECKED_DUE;

        // 3. expire soon~ (within 15 days)
        if (expiresAt != null) {
            long diff = expiresAt.getTime() - now.getTime();
            long days = diff / (24L * 60 * 60 * 1000);

            if (days <= 15)
                return PreparednessItemStatus.STATUS_EXPIRED_SOON;
        }

        // 4. check soon (80% of the check interval has elapsed)
        if (lastCheckedAt != null && checkIntervalDays > 0) {
            long diff = now.getTime() - lastCheckedAt.getTime();
            long days = diff / (24L * 60 * 60 * 1000);

            if (days >= checkIntervalDays * 0.8)
                return PreparednessItemStatus.STATUS_CHECK_SOON;
        }

        // 5. ready
        return PreparednessItemStatus.STATUS_READY;
    }


    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("bag_id", bagId != null ? bagId : "");
        obj.put("name", name != null ? name : "");
        obj.put("category", (category != null ? category : PreparednessCategory.OTHERS).name());
        obj.put("quantity", quantity);
        obj.put("unit", unit != null ? unit : "");
        obj.put("check_interval_days", checkIntervalDays);
        obj.put("notes", notes != null ? notes : "");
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
        String id = obj.optString("id", UUID.randomUUID().toString());
        String bagId = obj.optString("bag_id", "");
        String name = obj.optString("name", "");
        PreparednessCategory category = parseCategory(obj.optString("category", ""));
        int quantity = obj.optInt("quantity", 0);
        String unit = obj.optString("unit", "");
        int checkIntervalDays = obj.optInt("check_interval_days", 0);
        String notes = obj.optString("notes", "");
        Date updatedAt = obj.has("updated_at") && !obj.isNull("updated_at") ? new Date(obj.getLong("updated_at")) : null;
        Date expiresAt = obj.has("expires_at") && !obj.isNull("expires_at") ? new Date(obj.getLong("expires_at")) : null;
        Date lastCheckedAt = obj.has("last_checked_at") && !obj.isNull("last_checked_at") ? new Date(obj.getLong("last_checked_at")) : null;
        Date nextCheckAt = obj.has("next_check_at") && !obj.isNull("next_check_at") ? new Date(obj.getLong("next_check_at")) : null;

        return new PreparednessItem(id, bagId, name, category, quantity, unit, checkIntervalDays, notes, updatedAt, expiresAt, lastCheckedAt, nextCheckAt);
    }

    private static PreparednessCategory parseCategory(String raw) {
        if (raw == null || raw.isEmpty()) return PreparednessCategory.OTHERS;
        try {
            return PreparednessCategory.valueOf(raw);
        } catch (IllegalArgumentException ignored) {
            for (PreparednessCategory cat : PreparednessCategory.values()) {
                if (cat.getCategory().equalsIgnoreCase(raw)) {
                    return cat;
                }
            }
            return PreparednessCategory.OTHERS;
        }
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("bag_id", bagId);
        map.put("name", name);
        map.put("category", (category != null ? category : PreparednessCategory.OTHERS).name());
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

    @PropertyName("bag_id")
    public String getBagId() {
        return bagId;
    }

    @PropertyName("bag_id")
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
        this.category = category != null ? category : PreparednessCategory.OTHERS;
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

    @PropertyName("check_interval_days")
    public int getCheckIntervalDays() {
        return checkIntervalDays;
    }

    @PropertyName("check_interval_days")
    public void setCheckIntervalDays(int checkIntervalDays) {
        this.checkIntervalDays = checkIntervalDays;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @PropertyName("updated_at")
    @Nullable
    public Date getUpdatedAt() {
        return updatedAt;
    }

    @PropertyName("updated_at")
    public void setUpdatedAt(@Nullable Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    @PropertyName("expires_at")
    @Nullable
    public Date getExpiresAt() {
        return expiresAt;
    }

    @PropertyName("expires_at")
    public void setExpiresAt(@Nullable Date expiresAt) {
        this.expiresAt = expiresAt;
    }

    @PropertyName("last_checked_at")
    @Nullable
    public Date getLastCheckedAt() {
        return lastCheckedAt;
    }

    @PropertyName("last_checked_at")
    public void setLastCheckedAt(@Nullable Date lastCheckedAt) {
        this.lastCheckedAt = lastCheckedAt;
    }

    @PropertyName("next_check_at")
    @Nullable
    public Date getNextCheckAt() {
        return nextCheckAt;
    }

    @PropertyName("next_check_at")
    public void setNextCheckAt(@Nullable Date nextCheckAt) {
        this.nextCheckAt = nextCheckAt;
    }
}
