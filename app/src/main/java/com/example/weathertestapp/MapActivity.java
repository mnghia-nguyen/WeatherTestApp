package com.example.weathertestapp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class MapActivity extends AppCompatActivity {

    private MapView mapView;
    private double lat = 0;
    private double lon = 0;
    private String cityName = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // BẮT BUỘC: user-agent cho OSM (nếu không sẽ bị chặn tile)
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_map);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        mapView = findViewById(R.id.osmMap);
        TextView tvMapCity = findViewById(R.id.tvMapCity);

        if (getIntent() != null) {
            cityName = getIntent().getStringExtra("CITY_NAME");
            lat = getIntent().getDoubleExtra("LAT", 0);
            lon = getIntent().getDoubleExtra("LON", 0);
        }
        if (cityName != null) {
            tvMapCity.setText(cityName);
        }

        // Cấu hình map
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(9.5);

        GeoPoint point;
        if (lat != 0 || lon != 0) {
            point = new GeoPoint(lat, lon);
        } else {
            // fallback: Hà Nội
            point = new GeoPoint(21.0278, 105.8342);
        }
        mapView.getController().setCenter(point);

        // Thêm marker
        Marker marker = new Marker(mapView);
        marker.setPosition(point);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle(cityName != null ? cityName : "Vị trí");
        mapView.getOverlays().add(marker);
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume(); // cần cho OSMDroid
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }
}
