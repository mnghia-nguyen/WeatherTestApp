package com.example.weathertestapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DailyForecastAdapter extends RecyclerView.Adapter<DailyForecastAdapter.DailyViewHolder> {

    private final Context context;
    private final List<DailyItem> items;

    public DailyForecastAdapter(Context context, List<DailyItem> items) {
        this.context = context;
        this.items = items;
    }

    @NonNull
    @Override
    public DailyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_daily_forecast, parent, false);
        return new DailyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DailyViewHolder holder, int position) {
        DailyItem item = items.get(position);

        Date date = new Date(item.dt * 1000L);
        SimpleDateFormat sdf = new SimpleDateFormat("EEE", new Locale("vi"));
        String dayName = sdf.format(date); // vd: T2, T3,...
        holder.tvDayName.setText(dayName);

        long max = Math.round(item.maxTemp);
        long min = Math.round(item.minTemp);
        holder.tvDailyTemp.setText(max + "° / " + min + "°");

        if (item.icon != null) {
            String iconUrl = "https://openweathermap.org/img/w/" + item.icon + ".png";
            Glide.with(context).load(iconUrl).into(holder.imgIcon);
        }
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class DailyViewHolder extends RecyclerView.ViewHolder {
        TextView tvDayName, tvDailyTemp;
        ImageView imgIcon;

        public DailyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayName = itemView.findViewById(R.id.tvDayName);
            tvDailyTemp = itemView.findViewById(R.id.tvDailyTemp);
            imgIcon = itemView.findViewById(R.id.imgDailyIcon);
        }
    }
}
