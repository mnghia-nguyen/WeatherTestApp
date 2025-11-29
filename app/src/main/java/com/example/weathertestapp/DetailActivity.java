package com.example.weathertestapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class DetailActivity extends AppCompatActivity {

    // UI chính
    TextView tvCity, tvTemp, tvStatus, tvHumidity, tvWindSpeed;
    ImageView imgWeather;
    RecyclerView rvDailyForecast;

    // Mini map + container
    MapView miniMap;
    FrameLayout mapContainer;
    ImageButton btnMap, btnList;

    // OpenWeather cho thời tiết hiện tại
    private static final String OPEN_WEATHER_BASE_URL = "https://api.openweathermap.org/";
    private static final String API_KEY = "fe9646e06be27a97bd65bff9c2d3b9dd";
    private WeatherService weatherService;

    // Open-Meteo cho forecast 7 ngày
    private static final String OPEN_METEO_BASE_URL = "https://api.open-meteo.com/";
    private static final String OPEN_METEO_GEOCODING_BASE_URL = "https://geocoding-api.open-meteo.com/";
    private OpenMeteoService meteoService;
    private OpenMeteoGeocodingService geoService;

    // toạ độ dùng cho map & forecast (mặc định Hà Nội)
    double cityLat = 21.0278;
    double cityLon = 105.8342;

    String cityName;   // tên thành phố hiện tại

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // ===== Retrofit cho OpenWeather (hiện tại) =====
        Retrofit owRetrofit = new Retrofit.Builder()
                .baseUrl(OPEN_WEATHER_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        weatherService = owRetrofit.create(WeatherService.class);

        // ===== Retrofit cho Open-Meteo (forecast 7 ngày) =====
        Retrofit meteoRetrofit = new Retrofit.Builder()
                .baseUrl(OPEN_METEO_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        meteoService = meteoRetrofit.create(OpenMeteoService.class);

        Retrofit geoRetrofit = new Retrofit.Builder()
                .baseUrl(OPEN_METEO_GEOCODING_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        geoService = geoRetrofit.create(OpenMeteoGeocodingService.class);

        // ===== Ánh xạ view =====
        tvCity = findViewById(R.id.tvCity);
        tvTemp = findViewById(R.id.tvTemp);
        tvStatus = findViewById(R.id.tvStatus);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvWindSpeed = findViewById(R.id.tvWindSpeed);
        imgWeather = findViewById(R.id.imgWeather);

        rvDailyForecast = findViewById(R.id.rvDailyForecast);
        rvDailyForecast.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        mapContainer = findViewById(R.id.mapContainer);
        miniMap = findViewById(R.id.miniMap);

        btnMap = findViewById(R.id.btnMap);
        btnList = findViewById(R.id.btnList);

        // ===== Lấy city name + toạ độ (nếu có) =====
        cityName = getIntent().getStringExtra("CITY_NAME");
        if (cityName == null || cityName.trim().isEmpty()) {
            cityName = "Hanoi";
        }
        cityLat = getIntent().getDoubleExtra("LAT", cityLat);
        cityLon = getIntent().getDoubleExtra("LON", cityLon);

        tvCity.setText(cityName);

        // ===== Cấu hình OSM (không dùng androidx.preference nữa) =====
        Configuration.getInstance().load(
                getApplicationContext(),
                getSharedPreferences("osmdroid", MODE_PRIVATE)
        );

        // setup tạm với toạ độ đang có
        setupMiniMap();

        // Click vào mini map / nút map -> mở MapActivity full screen
        View.OnClickListener openMapClick = v -> {
            Intent intent = new Intent(DetailActivity.this, MapActivity.class);
            intent.putExtra("CITY_NAME", cityName);
            intent.putExtra("LAT", cityLat);
            intent.putExtra("LON", cityLon);
            startActivity(intent);
        };
        mapContainer.setOnClickListener(openMapClick);
        btnMap.setOnClickListener(openMapClick);

        // Nút list: quay lại màn danh sách
        btnList.setOnClickListener(v -> finish());

        // ===== Gọi API =====
        getWeatherData(cityName);          // OpenWeather: hiện tại
        fetchLatLonAndForecast(cityName);  // Open-Meteo: geocoding + forecast 7 ngày
    }

    //========= MINI MAP ==============
    private void setupMiniMap() {
        if (miniMap == null) return;

        miniMap.setMultiTouchControls(false);
        miniMap.setTilesScaledToDpi(true);

        GeoPoint cityPoint = new GeoPoint(cityLat, cityLon);
        miniMap.getController().setZoom(9.0);
        miniMap.getController().setCenter(cityPoint);

        Marker marker = new Marker(miniMap);
        marker.setPosition(cityPoint);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle("Vị trí " + cityName);
        miniMap.getOverlays().clear();
        miniMap.getOverlays().add(marker);
        miniMap.invalidate();
    }

    //========= LẤY TOẠ ĐỘ CITY + DỰ BÁO 7 NGÀY =========
    private void fetchLatLonAndForecast(String name) {
        // Nếu MainActivity đã truyền lat/lon thì dùng luôn, khỏi gọi geocoding
        boolean hasLatLon = getIntent().hasExtra("LAT") && getIntent().hasExtra("LON");
        if (hasLatLon) {
            setupMiniMap();
            getSevenDayForecast(cityLat, cityLon);
            return;
        }

        geoService.searchCity(name, 1, "vi")
                .enqueue(new Callback<MeteoGeocodingResponse>() {
                    @Override
                    public void onResponse(Call<MeteoGeocodingResponse> call,
                                           Response<MeteoGeocodingResponse> response) {
                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().results != null
                                && !response.body().results.isEmpty()) {

                            MeteoGeocodingResponse.Result r = response.body().results.get(0);
                            cityLat = r.latitude;
                            cityLon = r.longitude;

                            // cập nhật mini map & forecast
                            setupMiniMap();
                            getSevenDayForecast(cityLat, cityLon);
                        } else {
                            Toast.makeText(DetailActivity.this,
                                    "Không tìm được toạ độ cho " + name,
                                    Toast.LENGTH_SHORT).show();
                            // vẫn dùng toạ độ mặc định
                            getSevenDayForecast(cityLat, cityLon);
                        }
                    }

                    @Override
                    public void onFailure(Call<MeteoGeocodingResponse> call, Throwable t) {
                        Log.e("DEBUG_FLOW", "Geocoding error: " + t.getMessage());
                        Toast.makeText(DetailActivity.this,
                                "Lỗi mạng khi tìm toạ độ",
                                Toast.LENGTH_SHORT).show();
                        // fallback
                        getSevenDayForecast(cityLat, cityLon);
                    }
                });
    }

    //========= FORECAST 7 NGÀY (Open-Meteo) =========
    private void getSevenDayForecast(double lat, double lon) {
        String dailyVars = "weathercode,temperature_2m_max,temperature_2m_min";

        meteoService.getDailyForecast(
                        lat,
                        lon,
                        dailyVars,
                        "auto",
                        7,
                        "unixtime"
                )
                .enqueue(new Callback<MeteoForecastResponse>() {
                    @Override
                    public void onResponse(Call<MeteoForecastResponse> call,
                                           Response<MeteoForecastResponse> response) {
                        Log.d("DEBUG_FLOW", "OpenMeteo 7-day code = " + response.code());

                        if (!response.isSuccessful() || response.body() == null
                                || response.body().daily == null
                                || response.body().daily.time == null) {
                            Toast.makeText(DetailActivity.this,
                                    "Không tải được dự báo 7 ngày",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        MeteoForecastResponse.Daily d = response.body().daily;

                        int size = d.time.size();
                        List<DailyItem> result = new ArrayList<>();

                        for (int i = 0; i < size && i < 7; i++) {
                            DailyItem item = new DailyItem();
                            item.dt = d.time.get(i); // unix time (giây)

                            if (d.temperatureMax != null && i < d.temperatureMax.size()) {
                                item.maxTemp = d.temperatureMax.get(i).floatValue();
                            }
                            if (d.temperatureMin != null && i < d.temperatureMin.size()) {
                                item.minTemp = d.temperatureMin.get(i).floatValue();
                            }

                            int code = 0;
                            if (d.weatherCode != null && i < d.weatherCode.size()) {
                                code = d.weatherCode.get(i);
                            }
                            item.description = mapWeatherCodeToText(code);
                            item.icon = mapWeatherCodeToOpenWeatherIcon(code);

                            result.add(item);
                        }

                        rvDailyForecast.setAdapter(
                                new DailyForecastAdapter(DetailActivity.this, result)
                        );
                    }

                    @Override
                    public void onFailure(Call<MeteoForecastResponse> call, Throwable t) {
                        Log.e("DEBUG_FLOW", "OpenMeteo 7-day onFailure: " + t.getMessage());
                        Toast.makeText(DetailActivity.this,
                                "Lỗi mạng khi tải dự báo 7 ngày",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    //========= CURRENT WEATHER (OpenWeather) =========
    private void getWeatherData(String city) {
        weatherService.getCurrentWeather(city, "metric", "vi", API_KEY)
                .enqueue(new Callback<WeatherResponse>() {
                    @Override
                    public void onResponse(Call<WeatherResponse> call,
                                           Response<WeatherResponse> response) {
                        Log.d("DEBUG_FLOW", "getCurrentWeather code = " + response.code());

                        if (response.isSuccessful() && response.body() != null) {
                            WeatherResponse data = response.body();

                            tvHumidity.setText("↓ " + data.main.humidity + "%");

                            long roundedTemp = Math.round(data.main.temp);
                            tvTemp.setText(roundedTemp + "°");

                            tvStatus.setText(data.weather.get(0).description);

                            double windKmh = data.wind.speed * 3.6;
                            String windText = String.format(
                                    Locale.getDefault(),
                                    "↑ %.2f km/h",
                                    windKmh
                            );
                            tvWindSpeed.setText(windText);

                            String iconCode = data.weather.get(0).icon;
                            String iconUrl =
                                    "https://openweathermap.org/img/w/" + iconCode + ".png";
                            Glide.with(DetailActivity.this)
                                    .load(iconUrl)
                                    .into(imgWeather);
                        } else {
                            Toast.makeText(
                                    DetailActivity.this,
                                    "Không tìm thấy dữ liệu cho thành phố này!",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<WeatherResponse> call, Throwable t) {
                        Log.e("DEBUG_FLOW", "getCurrentWeather onFailure: " + t.getMessage());
                        Toast.makeText(
                                DetailActivity.this,
                                "Lỗi kết nối mạng!",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    //========= MAP WEATHER CODE -> TEXT =========
    private String mapWeatherCodeToText(int code) {
        // Bảng dựa trên docs Open-Meteo
        switch (code) {
            case 0:
                return "Trời quang";
            case 1:
            case 2:
                return "Ít mây";
            case 3:
                return "Nhiều mây";
            case 45:
            case 48:
                return "Sương mù";
            case 51:
            case 53:
            case 55:
                return "Mưa phùn";
            case 56:
            case 57:
                return "Mưa phùn lạnh";
            case 61:
            case 63:
            case 65:
                return "Mưa";
            case 66:
            case 67:
                return "Mưa lạnh";
            case 71:
            case 73:
            case 75:
                return "Tuyết rơi";
            case 77:
                return "Mưa tuyết";
            case 80:
            case 81:
            case 82:
                return "Mưa rào";
            case 85:
            case 86:
                return "Mưa tuyết rào";
            case 95:
            case 96:
            case 99:
                return "Dông";
            default:
                return "Thời tiết không rõ";
        }
    }

    // Map weathercode -> icon OpenWeather (để tái dùng DailyForecastAdapter)
    private String mapWeatherCodeToOpenWeatherIcon(int code) {
        // chỉ cần tương đối, chọn icon "d" (ban ngày)
        if (code == 0) return "01d"; // clear
        if (code == 1 || code == 2) return "02d"; // few clouds
        if (code == 3) return "04d"; // broken clouds
        if (code == 45 || code == 48) return "50d"; // mist

        if (code == 51 || code == 53 || code == 55
                || code == 56 || code == 57) {
            return "09d"; // drizzle
        }

        if (code == 61 || code == 63 || code == 65
                || code == 66 || code == 67
                || code == 80 || code == 81 || code == 82) {
            return "10d"; // rain
        }

        if (code == 71 || code == 73 || code == 75
                || code == 77 || code == 85 || code == 86) {
            return "13d"; // snow
        }

        if (code == 95 || code == 96 || code == 99) {
            return "11d"; // thunderstorm
        }

        return "01d"; // fallback
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (miniMap != null) miniMap.onResume();
    }

    @Override
    protected void onPause() {
        if (miniMap != null) miniMap.onPause();
        super.onPause();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
