package com.appengers.climatechangegameapp.data.model;

import org.json.JSONObject;

public class AdvisoryItem {
    private String id;
    private String titleBm;
    private String titleEn;
    private String headingBm;
    private String headingEn;
    private String issued;
    private String validFrom;
    private String validTo;
    private boolean isActive;
    private String type;

    public AdvisoryItem() {}

    public static AdvisoryItem fromJson(JSONObject json) {
        if (json == null) return null;
        AdvisoryItem item = new AdvisoryItem();
        item.id = json.optString("id", "");
        item.titleBm = json.optString("title_bm", "");
        item.titleEn = json.optString("title_en", "");
        item.headingBm = json.optString("heading_bm", "");
        item.headingEn = json.optString("heading_en", "");
        item.issued = json.optString("issued", "");
        item.validFrom = json.optString("valid_from", "");
        item.validTo = json.optString("valid_to", "");
        item.isActive = json.optBoolean("is_active", false);
        item.type = json.optString("type", "");
        return item;
    }

    public String getId() { return id; }
    public String getTitleBm() { return titleBm; }
    public String getTitleEn() { return titleEn; }
    public String getHeadingBm() { return headingBm; }
    public String getHeadingEn() { return headingEn; }
    public String getIssued() { return issued; }
    public String getValidFrom() { return validFrom; }
    public String getValidTo() { return validTo; }
    public boolean isActive() { return isActive; }
    public String getType() { return type; }
}
