package com.appengers.climatechangegameapp.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class QuakeEventModel {

    private String id;
    private String title;
    @Nullable
    private Magnitude magnitude;
    @Nullable
    private Coordinates coordinates;
    @Nullable
    private Location location;
    @Nullable
    private MalaysiaContext malaysiaContext;
    @Nullable
    private Timing timing;
    private boolean tsunamiAlert;
    @Nullable
    private String status;
    @Nullable
    private Visual visual;
    @NonNull
    private List<QuakeSource> sources = new ArrayList<>();
    @Nullable
    private UsgsData usgsData;
    @Nullable
    private MetMalaysiaData metMalaysiaData;
    @Nullable
    private ProviderIds providerIds;
    @Nullable
    private Boolean isFelt;

    public QuakeEventModel() {}

    @Nullable
    public static QuakeEventModel fromJson(@Nullable JSONObject json) {
        if (json == null) return null;

        QuakeEventModel event = new QuakeEventModel();
        event.id = optNullableString(json, "id");
        event.title = optNullableString(json, "title");
        event.magnitude = Magnitude.fromJson(json.optJSONObject("magnitude"));
        event.coordinates = Coordinates.fromJson(json.optJSONObject("coordinates"));
        event.location = Location.fromJson(json.optJSONObject("location"));
        event.malaysiaContext = MalaysiaContext.fromJson(json.optJSONObject("malaysia_context"));
        event.timing = Timing.fromJson(json.optJSONObject("timing"));
        event.tsunamiAlert = json.optBoolean("tsunami_alert", false);
        event.status = optNullableString(json, "status");
        event.visual = Visual.fromJson(json.optJSONObject("visual"));
        event.sources = QuakeSource.fromJsonArray(json.optJSONArray("sources"));

        event.usgsData = UsgsData.fromJson(json.optJSONObject("usgs_data"));
        event.metMalaysiaData = MetMalaysiaData.fromJson(json.optJSONObject("metmalaysia_data"));
        event.providerIds = ProviderIds.fromJson(json.optJSONObject("provider_ids"));
        if (json.has("is_felt") && !json.isNull("is_felt")) {
            event.isFelt = json.optBoolean("is_felt", false);
        }
        return event;
    }

    @Nullable
    public String getId() {
        return id;
    }

    @Nullable
    public String getTitle() {
        return title;
    }

    @Nullable
    public Magnitude getMagnitude() {
        return magnitude;
    }

    @Nullable
    public Coordinates getCoordinates() {
        return coordinates;
    }

    @Nullable
    public Location getLocation() {
        return location;
    }

    @Nullable
    public MalaysiaContext getMalaysiaContext() {
        return malaysiaContext;
    }

    @Nullable
    public Timing getTiming() {
        return timing;
    }

    public boolean isTsunamiAlert() {
        return tsunamiAlert;
    }

    @Nullable
    public String getStatus() {
        return status;
    }

    @Nullable
    public Visual getVisual() {
        return visual;
    }

    @NonNull
    public List<QuakeSource> getSources() {
        return sources;
    }

    @Nullable
    public UsgsData getUsgsData() {
        return usgsData;
    }

    @Nullable
    public MetMalaysiaData getMetMalaysiaData() {
        return metMalaysiaData;
    }

    @Nullable
    public ProviderIds getProviderIds() {
        return providerIds;
    }

    @Nullable
    public Boolean getIsFelt() {
        return isFelt;
    }

    public boolean isFelt() {
        return isFelt != null && isFelt;
    }

    public boolean hasUsgsData() {
        return usgsData != null;
    }

    public boolean hasMetMalaysiaData() {
        return metMalaysiaData != null;
    }

    public static class Magnitude {
        private double value;
        @Nullable
        private String type;
        @Nullable
        private String category;

        @Nullable
        public static Magnitude fromJson(@Nullable JSONObject json) {
            if (json == null) return null;
            Magnitude m = new Magnitude();
            m.value = json.optDouble("value", 0.0);
            m.type = optNullableString(json, "type");
            m.category = optNullableString(json, "category");
            return m;
        }

        public double getValue() { return value; }
        @Nullable public String getType() { return type; }
        @Nullable public String getCategory() { return category; }
    }

    public static class Coordinates {
        private double latitude;
        private double longitude;
        private double depthKm;

        @Nullable
        public static Coordinates fromJson(@Nullable JSONObject json) {
            if (json == null) return null;
            Coordinates c = new Coordinates();
            c.latitude = json.optDouble("latitude", 0.0);
            c.longitude = json.optDouble("longitude", 0.0);
            c.depthKm = json.optDouble("depth_km", 0.0);
            return c;
        }

        public double getLatitude() { return latitude; }
        public double getLongitude() { return longitude; }
        public double getDepthKm() { return depthKm; }
    }

    public static class Location {
        @Nullable
        private String place;
        @Nullable
        private String country;
        @Nullable
        private String regionScope;

        @Nullable
        public static Location fromJson(@Nullable JSONObject json) {
            if (json == null) return null;
            Location l = new Location();
            l.place = optNullableString(json, "place");
            l.country = optNullableString(json, "country");
            l.regionScope = optNullableString(json, "region_scope");
            return l;
        }

        @Nullable public String getPlace() { return place; }
        @Nullable public String getCountry() { return country; }
        @Nullable public String getRegionScope() { return regionScope; }
    }

    public static class MalaysiaContext {
        private boolean relevantToMalaysia;
        private double distanceKm;
        @Nullable
        private String direction;
        @Nullable
        private String nearestReferencePoint;

        @Nullable
        public static MalaysiaContext fromJson(@Nullable JSONObject json) {
            if (json == null) return null;
            MalaysiaContext ctx = new MalaysiaContext();
            ctx.relevantToMalaysia = json.optBoolean("is_relevant_to_malaysia", false);
            ctx.distanceKm = json.optDouble("distance_km", 0.0);
            ctx.direction = optNullableString(json, "direction");
            ctx.nearestReferencePoint = optNullableString(json, "nearest_reference_point");
            return ctx;
        }

        public boolean isRelevantToMalaysia() { return relevantToMalaysia; }
        public double getDistanceKm() { return distanceKm; }
        @Nullable public String getDirection() { return direction; }
        @Nullable public String getNearestReferencePoint() { return nearestReferencePoint; }
    }

    public static class Timing {
        @Nullable
        private String utc;
        @Nullable
        private String localMy;
        private long timestampMs;
        @Nullable
        private String timeAgo;

        @Nullable
        public static Timing fromJson(@Nullable JSONObject json) {
            if (json == null) return null;
            Timing t = new Timing();
            t.utc = optNullableString(json, "utc");
            t.localMy = optNullableString(json, "local_my");
            t.timestampMs = json.optLong("timestamp_ms", 0L);
            t.timeAgo = optNullableString(json, "time_ago");
            return t;
        }

        @Nullable public String getUtc() { return utc; }
        @Nullable public String getLocalMy() { return localMy; }
        public long getTimestampMs() { return timestampMs; }
        @Nullable public String getTimeAgo() { return timeAgo; }
    }

    public static class Visual {
        @Nullable
        private String mapImageUrl;
        @Nullable
        private String interactiveMapUrl;

        @Nullable
        public static Visual fromJson(@Nullable JSONObject json) {
            if (json == null) return null;
            Visual v = new Visual();
            v.mapImageUrl = optNullableString(json, "map_image_url");
            v.interactiveMapUrl = optNullableString(json, "interactive_map_url");
            return v;
        }

        @Nullable public String getMapImageUrl() { return mapImageUrl; }
        @Nullable public String getInteractiveMapUrl() { return interactiveMapUrl; }
    }

    public static class UsgsData {
        @Nullable
        private String eventPageUrl;
        @Nullable
        private String interactiveMapUrl;
        @Nullable
        private String visualMapImageUrl;
        @Nullable
        private UsgsMetrics metrics;

        @Nullable
        public static UsgsData fromJson(@Nullable JSONObject json) {
            if (json == null) return null;
            UsgsData u = new UsgsData();
            u.eventPageUrl = optNullableString(json, "event_page_url");
            u.interactiveMapUrl = optNullableString(json, "interactive_map_url");
            u.visualMapImageUrl = optNullableString(json, "visual_map_image_url");
            u.metrics = UsgsMetrics.fromJson(json.optJSONObject("metrics"));
            return u;
        }

        @Nullable public String getEventPageUrl() { return eventPageUrl; }
        @Nullable public String getInteractiveMapUrl() { return interactiveMapUrl; }
        @Nullable public String getVisualMapImageUrl() { return visualMapImageUrl; }
        @Nullable public UsgsMetrics getMetrics() { return metrics; }
    }

    public static class UsgsMetrics {
        @Nullable
        private Integer feltReports;
        @Nullable
        private Double cdi;
        @Nullable
        private Double mmi;
        @Nullable
        private String alertColor;
        @Nullable
        private Integer significance;
        @Nullable
        private Double rms;
        @Nullable
        private Double gap;
        @Nullable
        private Integer nst;

        @Nullable
        public static UsgsMetrics fromJson(@Nullable JSONObject json) {
            if (json == null) return null;
            UsgsMetrics m = new UsgsMetrics();
            m.feltReports = optNullableInt(json, "felt_reports");
            m.cdi = optNullableDouble(json, "cdi");
            m.mmi = optNullableDouble(json, "mmi");
            m.alertColor = optNullableString(json, "alert_color");
            m.significance = optNullableInt(json, "significance");
            m.rms = optNullableDouble(json, "rms");
            m.gap = optNullableDouble(json, "gap");
            m.nst = optNullableInt(json, "nst");
            return m;
        }

        @Nullable public Integer getFeltReports() { return feltReports; }
        @Nullable public Double getCdi() { return cdi; }
        @Nullable public Double getMmi() { return mmi; }
        @Nullable public String getAlertColor() { return alertColor; }
        @Nullable public Integer getSignificance() { return significance; }
        @Nullable public Double getRms() { return rms; }
        @Nullable public Double getGap() { return gap; }
        @Nullable public Integer getNst() { return nst; }
    }

    public static class MetMalaysiaData {
        @Nullable
        private String distanceMasBm;
        @Nullable
        private String distanceMasEn;
        @Nullable
        private String distanceRestBm;
        @Nullable
        private String distanceRestEn;
        @Nullable
        private String latVector;
        @Nullable
        private String lonVector;
        @Nullable
        private String statusBm;
        private boolean visible;

        @Nullable
        public static MetMalaysiaData fromJson(@Nullable JSONObject json) {
            if (json == null) return null;
            MetMalaysiaData m = new MetMalaysiaData();
            m.distanceMasBm = optNullableString(json, "distance_mas_bm");
            m.distanceMasEn = optNullableString(json, "distance_mas_en");
            m.distanceRestBm = optNullableString(json, "distance_rest_bm");
            m.distanceRestEn = optNullableString(json, "distance_rest_en");
            m.latVector = optNullableString(json, "lat_vector");
            m.lonVector = optNullableString(json, "lon_vector");
            m.statusBm = optNullableString(json, "status_bm");
            m.visible = json.optBoolean("visible", true);
            return m;
        }

        @Nullable public String getDistanceMasBm() { return distanceMasBm; }
        @Nullable public String getDistanceMasEn() { return distanceMasEn; }
        @Nullable public String getDistanceRestBm() { return distanceRestBm; }
        @Nullable public String getDistanceRestEn() { return distanceRestEn; }
        @Nullable public String getLatVector() { return latVector; }
        @Nullable public String getLonVector() { return lonVector; }
        @Nullable public String getStatusBm() { return statusBm; }
        public boolean isVisible() { return visible; }
    }

    public static class ProviderIds {
        @Nullable
        private String usgsId;
        @Nullable
        private String metmyId;

        @Nullable
        public static ProviderIds fromJson(@Nullable JSONObject json) {
            if (json == null) return null;
            ProviderIds p = new ProviderIds();
            p.usgsId = optNullableString(json, "usgs_id");
            p.metmyId = optNullableString(json, "metmy_id");
            return p;
        }

        @Nullable public String getUsgsId() { return usgsId; }
        @Nullable public String getMetmyId() { return metmyId; }
    }

    @Nullable
    private static String optNullableString(@NonNull JSONObject json, @NonNull String key) {
        if (!json.has(key) || json.isNull(key)) return null;
        String val = json.optString(key, null);
        return (val == null || val.isEmpty() || "null".equalsIgnoreCase(val)) ? null : val;
    }

    @Nullable
    private static Integer optNullableInt(@NonNull JSONObject json, @NonNull String key) {
        if (!json.has(key) || json.isNull(key)) return null;
        return json.optInt(key);
    }

    @Nullable
    private static Double optNullableDouble(@NonNull JSONObject json, @NonNull String key) {
        if (!json.has(key) || json.isNull(key)) return null;
        double val = json.optDouble(key, Double.NaN);
        return Double.isNaN(val) ? null : val;
    }
}
