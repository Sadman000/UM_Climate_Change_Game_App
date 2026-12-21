package com.appengers.climatechangegameapp.ui.radar;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.model.QuakeEventModel;
import com.appengers.climatechangegameapp.data.model.QuakeSource;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class QuakeEventAdapter extends RecyclerView.Adapter<QuakeEventAdapter.QuakeViewHolder> {

    public interface OnQuakeClickListener {
        void onQuakeClicked(@NonNull QuakeEventModel event);
    }

    private final List<QuakeEventModel> items = new ArrayList<>();
    @Nullable
    private OnQuakeClickListener listener;

    public void setListener(@Nullable OnQuakeClickListener listener) {
        this.listener = listener;
    }

    public void setItems(@Nullable List<QuakeEventModel> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public QuakeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_quake_event, parent, false);
        return new QuakeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuakeViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class QuakeViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvMagnitude;
        private final TextView tvPlace;
        private final TextView tvMeta;
        private final TextView tvTime;
        private final LinearLayout layoutFooter;
        private final TextView tvSource;
        private final TextView tvTsunami;
        private final TextView tvReference;

        QuakeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMagnitude = itemView.findViewById(R.id.tv_quake_magnitude);
            tvPlace = itemView.findViewById(R.id.tv_quake_place);
            tvMeta = itemView.findViewById(R.id.tv_quake_meta);
            tvTime = itemView.findViewById(R.id.tv_quake_time);
            layoutFooter = itemView.findViewById(R.id.layout_quake_footer);
            tvSource = itemView.findViewById(R.id.tv_quake_source);
            tvTsunami = itemView.findViewById(R.id.tv_quake_tsunami);
            tvReference = itemView.findViewById(R.id.tv_quake_reference);
        }

        void bind(@NonNull QuakeEventModel event) {
            double magValue = event.getMagnitude() != null ? event.getMagnitude().getValue() : 0.0;
            tvMagnitude.setText(String.format(Locale.getDefault(), "%.1f", magValue));

            int badgeBg;
            int badgeText;
            if (magValue >= 6.0) {
                badgeBg = Color.parseColor("#FEE2E2");
                badgeText = Color.parseColor("#991B1B");
            } else {
                badgeBg = ContextCompat.getColor(itemView.getContext(), R.color.background);
                badgeText = ContextCompat.getColor(itemView.getContext(), R.color.on_surface);
            }
            tvMagnitude.setBackgroundTintList(ColorStateList.valueOf(badgeBg));
            tvMagnitude.setTextColor(badgeText);

            String placeText = event.getLocation() != null && !TextUtils.isEmpty(event.getLocation().getPlace())
                    ? event.getLocation().getPlace().trim()
                    : (!TextUtils.isEmpty(event.getTitle()) ? event.getTitle().trim() : "Earthquake Event");
            tvPlace.setText(placeText);

            StringBuilder meta = new StringBuilder();
            if (event.getMalaysiaContext() != null && event.getMalaysiaContext().getDistanceKm() > 0) {
                meta.append(String.format(Locale.getDefault(), "%,d km",
                        Math.round(event.getMalaysiaContext().getDistanceKm())));
                if (!TextUtils.isEmpty(event.getMalaysiaContext().getDirection())) {
                    meta.append(" ").append(event.getMalaysiaContext().getDirection().trim());
                }
            }
            if (event.getCoordinates() != null) {
                if (meta.length() > 0) meta.append(" - ");
                meta.append(String.format(Locale.getDefault(), "Depth %.0f km",
                        event.getCoordinates().getDepthKm()));
            }
            if (meta.length() > 0) {
                tvMeta.setText(meta.toString());
                tvMeta.setVisibility(View.VISIBLE);
            } else {
                tvMeta.setVisibility(View.GONE);
            }

            String timeAgo = event.getTiming() != null && !TextUtils.isEmpty(event.getTiming().getTimeAgo())
                    ? event.getTiming().getTimeAgo().trim()
                    : formatStatusFallback(event.getStatus());
            tvTime.setText(timeAgo);
            tvTime.setVisibility(TextUtils.isEmpty(timeAgo) ? View.GONE : View.VISIBLE);

            boolean showTsunami = event.isTsunamiAlert();
            tvTsunami.setVisibility(showTsunami ? View.VISIBLE : View.GONE);

            Map<String, String> sourceNames = new LinkedHashMap<>();
            for (QuakeSource source : event.getSources()) {
                if (source != null && !TextUtils.isEmpty(source.getName())) {
                    String trimmed = source.getName().trim();
                    String key = trimmed.toLowerCase(Locale.US);
                    if (!sourceNames.containsKey(key)) {
                        sourceNames.put(key, trimmed);
                    }
                }
            }
            boolean hasSources = !sourceNames.isEmpty();
            if (hasSources) {
                tvSource.setText(TextUtils.join(" - ", sourceNames.values()));
                tvSource.setVisibility(View.VISIBLE);
            } else {
                tvSource.setVisibility(View.GONE);
            }

            String refPoint = event.getMalaysiaContext() != null
                    ? event.getMalaysiaContext().getNearestReferencePoint()
                    : null;
            boolean showRef = !TextUtils.isEmpty(refPoint)
                    && !placeText.toLowerCase(Locale.US).contains(refPoint.trim().toLowerCase(Locale.US));
            if (showRef) {
                tvReference.setText(hasSources ? " - " + refPoint.trim() : refPoint.trim());
                tvReference.setVisibility(View.VISIBLE);
            } else {
                tvReference.setVisibility(View.GONE);
            }

            layoutFooter.setVisibility((showTsunami || hasSources || showRef) ? View.VISIBLE : View.GONE);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onQuakeClicked(event);
                }
            });
        }
    }

    @NonNull
    private static String formatStatusFallback(@Nullable String status) {
        if (TextUtils.isEmpty(status)) return "";
        String trimmed = status.trim();
        if (trimmed.isEmpty()) return "";
        return trimmed.substring(0, 1).toUpperCase(Locale.US) + trimmed.substring(1).toLowerCase(Locale.US);
    }
}
