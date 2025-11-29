package com.example.weathertestapp;
import com.google.gson.annotations.SerializedName;

public class Main {
    @SerializedName("temp")
    public float temp;

    @SerializedName("humidity")
    public int humidity;

    @SerializedName("temp_max") // PHẢI ĐÚNG TÊN TRONG API
    public float temp_max;

    @SerializedName("temp_min") // PHẢI ĐÚNG TÊN TRONG API
    public float temp_min;
}