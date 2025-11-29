package com.example.weathertestapp;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface OpenMeteoGeocodingService {

    // https://geocoding-api.open-meteo.com/v1/search
    @GET("v1/search")
    Call<MeteoGeocodingResponse> searchCity(
            @Query("name") String name,
            @Query("count") int count,
            @Query("language") String language
    );
}
