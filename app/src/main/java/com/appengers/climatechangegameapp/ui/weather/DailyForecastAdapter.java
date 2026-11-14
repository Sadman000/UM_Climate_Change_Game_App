package com.appengers.climatechangegameapp.ui.weather;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.model.DailyForecast;

import java.util.ArrayList;
import java.util.List;

public class DailyForecastAdapter extends RecyclerView.Adapter<DailyForecastAdapter.ViewHolder> {

    private final List<DailyForecast> items = new ArrayList<>();

    public void setItems(List<DailyForecast> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_daily_forecast, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DailyForecast item = items.get(position);

        String dayName = item.isToday() ? "Today (" + item.getDayEn() + ")" : item.getDayEn();
        holder.tvDayName.setText(dayName);

        String summary = item.getSummaryForecast() != null ? item.getSummaryForecast().getEn() : "";
        holder.tvDaySummary.setText(summary);
        if (holder.ivWeatherIcon != null) {
            holder.ivWeatherIcon.setImageResource(com.appengers.climatechangegameapp.utils.WeatherIconHelper.getWeatherIconRes(summary));
        }

        if (item.getTemperature() != null) {
            String tempText = item.getTemperature().getMin() + "° / " + item.getTemperature().getMax() + "°";
            holder.tvDayTempRange.setText(tempText);
        } else {
            holder.tvDayTempRange.setText("-");
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        android.widget.ImageView ivWeatherIcon;
        TextView tvDayName;
        TextView tvDaySummary;
        TextView tvDayTempRange;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivWeatherIcon = itemView.findViewById(R.id.iv_day_weather_icon);
            tvDayName = itemView.findViewById(R.id.tv_day_name);
            tvDaySummary = itemView.findViewById(R.id.tv_day_summary);
            tvDayTempRange = itemView.findViewById(R.id.tv_day_temp_range);
        }
    }
}
