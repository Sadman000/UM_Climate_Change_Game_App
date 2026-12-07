package com.appengers.climatechangegameapp.ui.preparedness.container;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.ContainerActionListener;
import com.appengers.climatechangegameapp.data.model.PreparednessContainerModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

/**
 * adapter for recyclerview in preparedness main container~ >.< (am i cute?? yess!!!)
 */
public class PreparednessContainerAdapter extends RecyclerView.Adapter<PreparednessContainerAdapter.ViewHolder> {

    private final List<PreparednessContainerModel> items = new ArrayList<>();

    @Nullable
    private ContainerActionListener listener;

    public void setListener(@Nullable ContainerActionListener listener) {
        this.listener = listener;
    }

    public void setItems(@Nullable List<PreparednessContainerModel> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_preparedness_container, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PreparednessContainerModel container = items.get(position);
        Context context = holder.itemView.getContext();

        holder.tvName.setText(!TextUtils.isEmpty(container.getName())
                ? container.getName()
                : "Unnamed Kit");

        holder.tvLocation.setText(!TextUtils.isEmpty(container.getLocationNote())
                ? container.getLocationNote()
                : "No location note");

        int totalItems = container.getItems() != null ? container.getItemsCount() : 0;
        int readyItems = container.getItems() != null ? container.getItemsReadyCount() : 0;
        int readyPercent = totalItems > 0 ? Math.round((readyItems * 100f) / totalItems) : 0;

        holder.tvItemCount.setText(totalItems + (totalItems == 1 ? " item" : " items"));
        holder.tvReadyPercent.setText(readyPercent + "% Ready");
        holder.progressReadiness.setProgress(readyPercent);

        applyReadinessStyle(context, holder, totalItems, readyPercent);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onContainerClicked(container);
            }
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditContainerClicked(container);
            }
        });
    }

    private void applyReadinessStyle(@NonNull Context context, @NonNull ViewHolder holder, int totalItems, int readyPercent) {
        int indicatorColor;
        int pillBgColor;
        int pillTextColor;

        if (totalItems == 0) {
            indicatorColor = ContextCompat.getColor(context, R.color.outline);
            pillBgColor = ContextCompat.getColor(context, R.color.surface_variant);
            pillTextColor = ContextCompat.getColor(context, R.color.on_surface_variant);
        } else if (readyPercent >= 80) {
            indicatorColor = ContextCompat.getColor(context, R.color.secondary);
            pillBgColor = ContextCompat.getColor(context, R.color.secondary_container);
            pillTextColor = ContextCompat.getColor(context, R.color.on_secondary_container);
        } else if (readyPercent >= 40) {
            indicatorColor = ContextCompat.getColor(context, R.color.tertiary);
            pillBgColor = ContextCompat.getColor(context, R.color.tertiary_container);
            pillTextColor = ContextCompat.getColor(context, R.color.on_tertiary_container);
        } else {
            indicatorColor = Color.parseColor("#DC2626");
            pillBgColor = Color.parseColor("#FEE2E2");
            pillTextColor = Color.parseColor("#991B1B");
        }

        holder.progressReadiness.setIndicatorColor(indicatorColor);
        holder.tvReadyPercent.setBackgroundTintList(ColorStateList.valueOf(pillBgColor));
        holder.tvReadyPercent.setTextColor(pillTextColor);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout frameBadge;
        final ImageView ivBadge;
        final TextView tvName;
        final TextView tvLocation;
        final TextView tvItemCount;
        final TextView tvReadyPercent;
        final LinearProgressIndicator progressReadiness;
        final MaterialButton btnEdit;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            frameBadge = itemView.findViewById(R.id.frame_container_badge);
            ivBadge = itemView.findViewById(R.id.iv_container_badge);
            tvName = itemView.findViewById(R.id.tv_container_name);
            tvLocation = itemView.findViewById(R.id.tv_container_location);
            tvItemCount = itemView.findViewById(R.id.tv_container_item_count);
            tvReadyPercent = itemView.findViewById(R.id.tv_container_ready_percent);
            progressReadiness = itemView.findViewById(R.id.progress_container_readiness);
            btnEdit = itemView.findViewById(R.id.btn_edit_container);
        }
    }
}
