package com.example.weathertestapp;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MeteoForecastResponse {

    @SerializedName("daily")
    public Daily daily;

    public static class Daily {
        // nếu dùng timeformat=unixtime thì đây là UNIX time (giây)
        @SerializedName("time")
        public List<Long> time;

        @SerializedName("temperature_2m_max")
        public List<Double> temperatureMax;

        @SerializedName("temperature_2m_min")
        public List<Double> temperatureMin;

        @SerializedName("weathercode")
        public List<Integer> weatherCode;
    }
}
