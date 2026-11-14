package com.appengers.climatechangegameapp.ui.advisory;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.model.AdvisoryItem;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdvisoriesAdapter extends RecyclerView.Adapter<AdvisoriesAdapter.ViewHolder> {

    private final List<AdvisoryItem> items = new ArrayList<>();
    private static final DateTimeFormatter SHORT_FORMAT = DateTimeFormatter.ofPattern("d MMM, h:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter FULL_FORMAT = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH);

    public void setItems(List<AdvisoryItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_advisory_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdvisoryItem item = items.get(position);

        String type = item.getType();
        String badge = (type != null && !type.isEmpty())
                ? type.toUpperCase(Locale.ENGLISH) + " ADVISORY"
                : "WEATHER ADVISORY";
        holder.tvTypeBadge.setText(badge);

        if (item.isActive()) {
            holder.tvValidity.setText("Active");
            holder.tvValidity.setTextColor(Color.parseColor("#92400E"));
            holder.layoutStatusPill.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FEF3C7")));
        } else {
            holder.tvValidity.setText("Ended");
            holder.tvValidity.setTextColor(Color.parseColor("#475569"));
            holder.layoutStatusPill.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F1F5F9")));
        }

        String titleEn = !isEmpty(item.getTitleEn()) ? item.getTitleEn() : item.getHeadingEn();
        holder.tvHeading.setText(!isEmpty(titleEn) ? titleEn : "Weather Warning");

        holder.tvValidFrom.setText(formatTimestamp(item.getValidFrom(), SHORT_FORMAT));
        holder.tvValidTo.setText(formatTimestamp(item.getValidTo(), SHORT_FORMAT));

        String issuedFormatted = formatTimestamp(item.getIssued(), FULL_FORMAT);
        holder.tvIssued.setText(!issuedFormatted.equals("-")
                ? "Issued " + issuedFormatted
                : "Official MetMalaysia Data");

        holder.tvRef.setText("MetMalaysia");
    }

    private String formatTimestamp(String raw, DateTimeFormatter formatter) {
        if (isEmpty(raw)) return "-";
        try {
            LocalDateTime dt = LocalDateTime.parse(raw);
            return dt.format(formatter);
        } catch (Exception e) {
            return raw.replace("T", " ");
        }
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTypeBadge;
        LinearLayout layoutStatusPill;
        TextView tvValidity;
        TextView tvHeading;
        TextView tvValidFrom;
        TextView tvValidTo;
        TextView tvIssued;
        TextView tvRef;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTypeBadge = itemView.findViewById(R.id.tv_advisory_type_badge);
            layoutStatusPill = itemView.findViewById(R.id.layout_status_pill);
            tvValidity = itemView.findViewById(R.id.tv_advisory_validity);
            tvHeading = itemView.findViewById(R.id.tv_advisory_heading);
            tvValidFrom = itemView.findViewById(R.id.tv_advisory_valid_from);
            tvValidTo = itemView.findViewById(R.id.tv_advisory_valid_to);
            tvIssued = itemView.findViewById(R.id.tv_advisory_issued);
            tvRef = itemView.findViewById(R.id.tv_advisory_ref);
        }
    }
}