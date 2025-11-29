package com.example.weathertestapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class CityAdapter extends RecyclerView.Adapter<CityAdapter.CityViewHolder> {

    private List<City> cityList;
    private Context context;

    public CityAdapter(Context context, List<City> cityList) {
        this.context = context;
        this.cityList = cityList;
    }

    @NonNull
    @Override
    public CityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_city, parent, false);
        return new CityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CityViewHolder holder, int position) {
        City city = cityList.get(position);


        holder.tvName.setText(city.getName());


        if (city.isDataLoaded()) {
            holder.tvCurrentTemp.setText(String.format(Locale.getDefault(), "%.0f°", city.getCurrentTemp()));
            holder.tvCondition.setText(city.getCondition());
            holder.tvTime.setText(city.getLocalTime());
            holder.tvMinMaxTemp.setText(String.format(Locale.getDefault(), "C: %.0f° T: %.0f°", city.getMaxTemp(), city.getMinTemp()));
        } else {

            holder.tvCurrentTemp.setText("--°");
            holder.tvCondition.setText("Đang tải...");
            holder.tvTime.setText("xx:xx");
            holder.tvMinMaxTemp.setText("");
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, DetailActivity.class);
                intent.putExtra("CITY_NAME", city.getName());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cityList.size();
    }


    public void updateItem(int position) {
        notifyItemChanged(position);
    }

    public static class CityViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCurrentTemp, tvCondition, tvMinMaxTemp, tvTime;

        public CityViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvCityNameItem);
            tvCurrentTemp = itemView.findViewById(R.id.tvCurrentTemp);
            tvCondition = itemView.findViewById(R.id.tvCondition);
            tvMinMaxTemp = itemView.findViewById(R.id.tvMinMaxTemp);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}