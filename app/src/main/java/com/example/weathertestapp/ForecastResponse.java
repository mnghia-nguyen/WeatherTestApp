package com.example.weathertestapp;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ForecastResponse {

    @SerializedName("list")
    public List<Item> list;

    public static class Item {
        @SerializedName("dt")
        public long dt;   // timestamp (seconds)

        @SerializedName("main")
        public Main main;

        @SerializedName("weather")
        public List<Weather> weather;
    }

    public static class Main {
        @SerializedName("temp_min")
        public float temp_min;

        @SerializedName("temp_max")
        public float temp_max;
    }

    public static class Weather {
        @SerializedName("description")
        public String description;

        @SerializedName("icon")
        public String icon;
    }
}
