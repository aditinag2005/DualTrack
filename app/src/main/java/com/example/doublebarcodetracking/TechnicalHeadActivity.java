package com.example.doublebarcodetracking;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TechnicalHeadActivity extends AppCompatActivity {

    Button btnViewProduction, btnProductTracking, btnApproveReject, btnAssignWork, btnDailyReport, btnMonthlyReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technical_head);

        btnViewProduction = findViewById(R.id.btnViewProduction);
        btnProductTracking = findViewById(R.id.btnProductTracking);
        btnApproveReject = findViewById(R.id.btnApproveReject);
        btnAssignWork = findViewById(R.id.btnAssignWork);
        btnDailyReport = findViewById(R.id.btnDailyReport);
        btnMonthlyReport = findViewById(R.id.btnMonthlyReport);

        btnViewProduction.setOnClickListener(v -> {

            Intent intent = new Intent(TechnicalHeadActivity.this,
                    WorkStatusActivity.class);
            startActivity(intent);

        });

        btnProductTracking.setOnClickListener(v -> {
            startActivity(new Intent(this, TrackingHistoryActivity.class));
        });

        btnApproveReject.setOnClickListener(v -> {

            Toast.makeText(this, "Problems & Solutions Clicked", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(TechnicalHeadActivity.this,
                    ProblemsSolutionsActivity.class);

            startActivity(intent);

        });


        btnAssignWork.setOnClickListener(v -> {
            Intent intent = new Intent(TechnicalHeadActivity.this,
                    AssignWorkActivity.class);
            startActivity(intent);
        });

        btnDailyReport.setOnClickListener(v -> {
            startActivity(new Intent(this, DailyReportActivity.class));
        });

        btnMonthlyReport.setOnClickListener(v ->
                startActivity(new Intent(this, MonthlyReportActivity.class)));
    }
}