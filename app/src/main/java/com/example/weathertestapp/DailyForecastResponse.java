package com.example.weathertestapp;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class DailyForecastResponse {

    @SerializedName("daily")
    public List<Daily> daily;

    public static class Daily {
        @SerializedName("dt")
        public long dt; // timestamp (seconds)

        @SerializedName("temp")
        public Temp temp;

        @SerializedName("weather")
        public List<Weather> weather;
    }

    public static class Temp {
        @SerializedName("min")
        public float min;

        @SerializedName("max")
        public float max;
    }

    public static class Weather {
        @SerializedName("description")
        public String description;

        @SerializedName("icon")
        public String icon;
    }
}
