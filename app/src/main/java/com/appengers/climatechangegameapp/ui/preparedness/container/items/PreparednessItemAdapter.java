package com.appengers.climatechangegameapp.ui.preparedness.container.items;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.PreparednessItemActionListener;
import com.appengers.climatechangegameapp.data.enums.PreparednessCategory;
import com.appengers.climatechangegameapp.data.model.PreparednessItem;
import com.appengers.climatechangegameapp.data.enums.PreparednessItemStatus;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * this is recyclerview adapter for the preparedness items (which is the container detail yaw~)
 */
public class PreparednessItemAdapter extends RecyclerView.Adapter<PreparednessItemAdapter.ViewHolder> {

    private final List<PreparednessItem> items = new ArrayList<>();
    private final SimpleDateFormat dateFormatter = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    @Nullable
    private PreparednessItemActionListener listener;

    public void setListener(@Nullable PreparednessItemActionListener listener) {
        this.listener = listener;
    }

    public void setItems(@Nullable List<PreparednessItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_preparedness_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PreparednessItem item = items.get(position);
        Context context = holder.itemView.getContext();

        holder.tvTitle.setText(!TextUtils.isEmpty(item.getName())
                ? item.getName()
                : "Unnamed Item");

        PreparednessCategory category = item.getCategory() != null
                ? item.getCategory()
                : PreparednessCategory.OTHERS;
        holder.tvType.setText(category.getCategory());

        String unit = !TextUtils.isEmpty(item.getUnit()) ? " " + item.getUnit().trim() : "";
        holder.tvQuantity.setText(item.getQuantity() + unit);

        Date nextCheckAt = item.getNextCheckAt();
        holder.tvNextCheck.setText(nextCheckAt != null
                ? dateFormatter.format(nextCheckAt)
                : "Not scheduled");

        bindStatusBadge(context, holder.tvStatus, item.getStatus());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClicked(item);
            }
        });
    }

    private void bindStatusBadge(@NonNull Context context, @NonNull TextView tvStatus, @NonNull PreparednessItemStatus status) {
        String label;
        int bgColor;
        int textColor;

        switch (status) {
            case STATUS_EXPIRED:
                label = "Expired";
                bgColor = Color.parseColor("#FEE2E2");
                textColor = Color.parseColor("#991B1B");
                break;
            case STATUS_EXPIRED_SOON:
                label = "Expiring Soon";
                bgColor = Color.parseColor("#FFEDD5");
                textColor = Color.parseColor("#9A3412");
                break;
            case STATUS_CHECKED_DUE:
                label = "Check Due";
                bgColor = ContextCompat.getColor(context, R.color.tertiary_container);
                textColor = ContextCompat.getColor(context, R.color.on_tertiary_container);
                break;
            case STATUS_CHECK_SOON:
                label = "Check Soon";
                bgColor = ContextCompat.getColor(context, R.color.tertiary_container);
                textColor = ContextCompat.getColor(context, R.color.on_tertiary_container);
                break;
            case STATUS_READY:
            default:
                label = "Ready";
                bgColor = ContextCompat.getColor(context, R.color.secondary_container);
                textColor = ContextCompat.getColor(context, R.color.on_secondary_container);
                break;
        }

        tvStatus.setText(label);
        tvStatus.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        tvStatus.setTextColor(textColor);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvType;
        final TextView tvStatus;
        final TextView tvQuantity;
        final TextView tvNextCheck;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_item_title);
            tvType = itemView.findViewById(R.id.tv_item_type);
            tvStatus = itemView.findViewById(R.id.tv_item_status);
            tvQuantity = itemView.findViewById(R.id.tv_item_quantity);
            tvNextCheck = itemView.findViewById(R.id.tv_item_next_check);
        }
    }
}
