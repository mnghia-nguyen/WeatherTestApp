package com.example.weathertestapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    RecyclerView rvCityList;
    CityAdapter adapter;
    List<City> listCities;
    EditText edtSearchList;

    private static final int SEARCH_ACTIVITY_REQUEST_CODE = 1;

    // Đảm bảo API Key là hợp lệ
    private static final String API_KEY = "fe9646e06be27a97bd65bff9c2d3b9dd";
    private static final String BASE_URL = "https://api.openweathermap.org/";

    private WeatherService weatherService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Khởi tạo Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        weatherService = retrofit.create(WeatherService.class);

        // 1. Ánh xạ View
        rvCityList = findViewById(R.id.rvCityList);
        edtSearchList = findViewById(R.id.edtSearchCityList);

        // 2. Tạo dữ liệu ban đầu
        listCities = new ArrayList<>();
        listCities.add(new City("Hanoi"));
        listCities.add(new City("Ho Chi Minh"));
        listCities.add(new City("Ninh Binh"));

        // 3. Cài đặt RecyclerView
        adapter = new CityAdapter(this, listCities);
        rvCityList.setAdapter(adapter);
        rvCityList.setLayoutManager(new LinearLayoutManager(this));

        // 4. Kích hoạt SearchActivity khi bấm vào ô tìm kiếm
        edtSearchList.setFocusable(false);
        edtSearchList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SearchActivity.class);
                startActivityForResult(intent, SEARCH_ACTIVITY_REQUEST_CODE);
            }
        });

        // 5. BẮT ĐẦU GỌI API CHO TẤT CẢ CÁC THÀNH PHỐ
        fetchWeatherDataForList();
    }

    // Hàm này được gọi khi App khởi động và khi thêm thành phố mới
    private void fetchWeatherDataForList() {
        for (int i = 0; i < listCities.size(); i++) {
            final int position = i;
            final City city = listCities.get(i);

            // GỌI API VỚI THỨ TỰ THAM SỐ CHÍNH XÁC
            weatherService.getCurrentWeather(city.getName(), "metric", "vi", API_KEY)
                    .enqueue(new Callback<WeatherResponse>() {

                        @Override
                        public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                WeatherResponse data = response.body();

                                // Cập nhật Model City với dữ liệu API
                                city.setCurrentTemp(data.main.temp);
                                city.setCondition(data.weather.get(0).description);
                                city.setMaxTemp(data.main.temp_max);
                                city.setMinTemp(data.main.temp_min);
                                city.setLocalTime("18:43"); // Giờ cố định

                                city.setDataLoaded(true);
                                adapter.updateItem(position); // Cập nhật Item
                            } else {
                                Log.e("API_CALL", "Failed to load data for: " + city.getName() + ", Code: " + response.code());
                                city.setCondition("Lỗi data");
                                adapter.updateItem(position);
                            }
                        }

                        @Override
                        public void onFailure(Call<WeatherResponse> call, Throwable t) {
                            Log.e("API_FAIL", "Network error for " + city.getName() + ": " + t.getMessage());
                            city.setCondition("Mất mạng");
                            adapter.updateItem(position);
                        }
                    });
        }
    }

    // Hàm này chạy khi SearchActivity gửi kết quả về
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SEARCH_ACTIVITY_REQUEST_CODE && resultCode == RESULT_OK) {
            if (data != null) {
                String newCity = data.getStringExtra("NEW_CITY_NAME");
                if (newCity != null && !newCity.isEmpty()) {
                    listCities.add(new City(newCity));
                    adapter.notifyDataSetChanged();

                    // GỌI API CHO THÀNH PHỐ MỚI
                    fetchWeatherDataForList();

                    Toast.makeText(this, "Đã thêm và đang tải: " + newCity, Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}