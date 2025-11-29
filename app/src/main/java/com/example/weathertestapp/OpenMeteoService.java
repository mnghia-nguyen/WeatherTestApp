package com.example.weathertestapp;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface OpenMeteoService {

    // https://api.open-meteo.com/v1/forecast
    @GET("v1/forecast")
    Call<MeteoForecastResponse> getDailyForecast(
            @Query("latitude") double lat,
            @Query("longitude") double lon,
            // ví dụ: "weathercode,temperature_2m_max,temperature_2m_min"
            @Query("daily") String dailyVars,
            // "auto" để tự chọn theo múi giờ toạ độ
            @Query("timezone") String timezone,
            // số ngày muốn lấy
            @Query("forecast_days") int days,
            // lấy time dưới dạng unix timestamp (giây)
            @Query("timeformat") String timeformat
    );
}
