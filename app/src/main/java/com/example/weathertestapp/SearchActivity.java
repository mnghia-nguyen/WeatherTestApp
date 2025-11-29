package com.example.weathertestapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class SearchActivity extends AppCompatActivity {

    EditText edtSearchCity;
    Button btnSearchAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);


        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Tìm Kiếm Thành Phố");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        edtSearchCity = findViewById(R.id.edtSearchCity);
        btnSearchAdd = findViewById(R.id.btnSearchAdd);

        btnSearchAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String cityName = edtSearchCity.getText().toString().trim();

                if (!cityName.isEmpty()) {

                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("NEW_CITY_NAME", cityName);


                    setResult(RESULT_OK, resultIntent);


                    finish();
                } else {
                    edtSearchCity.setError("Vui lòng nhập tên thành phố!");
                }
            }
        });
    }


    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}