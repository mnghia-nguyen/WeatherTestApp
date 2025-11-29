package com.example.weathertestapp;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface WeatherService {

    @GET("data/2.5/weather")
    Call<WeatherResponse> getCurrentWeather(
            @Query("q") String city,
            @Query("units") String units,
            @Query("lang") String lang,
            @Query("appid") String apiKey
    );

    // 5 ngày tới (free), mỗi 3h 1 record
    @GET("data/2.5/forecast")
    Call<ForecastResponse> getForecast5Days(
            @Query("q") String city,
            @Query("units") String units,
            @Query("lang") String lang,
            @Query("appid") String apiKey
    );
}
