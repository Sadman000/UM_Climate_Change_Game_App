package com.appengers.climatechangegameapp.data.model;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class AdvisoriesData {
    private int total;
    private List<AdvisoryItem> items = new ArrayList<>();

    public AdvisoriesData() {}

    public static AdvisoriesData fromJson(JSONObject json) {
        if (json == null) return null;
        AdvisoriesData adv = new AdvisoriesData();
        adv.total = json.optInt("total", 0);
        JSONArray arr = json.optJSONArray("items");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj != null) {
                    adv.items.add(AdvisoryItem.fromJson(obj));
                }
            }
        }
        return adv;
    }

    public int getTotal() { return total; }
    public List<AdvisoryItem> getItems() { return items; }
}
