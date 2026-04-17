package com.example.doublebarcodetracking;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class HRActivity extends AppCompatActivity {

    Button btnPerformance ;//btnDailyReports, btnMonthlyReports;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hractivity);

        btnPerformance = findViewById(R.id.btnPerformance);
        //btnDailyReports = findViewById(R.id.btnDailyReports);
        //btnMonthlyReports = findViewById(R.id.btnMonthlyReports);

        // Performance Button
        btnPerformance.setOnClickListener(v -> {
            startActivity(new Intent(HRActivity.this, GMPerformanceActivity.class));
        });

        // Daily Reports Button
        /*btnDailyReports.setOnClickListener(v -> {
            // startActivity(new Intent(HRActivity.this, DailyReportActivity.class));
        });

        // Monthly Reports Button
        btnMonthlyReports.setOnClickListener(v -> {
            // startActivity(new Intent(HRActivity.this, MonthlyReportActivity.class));
        });*/
    }
}