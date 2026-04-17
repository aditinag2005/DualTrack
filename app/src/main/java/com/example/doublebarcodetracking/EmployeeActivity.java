package com.example.doublebarcodetracking;

import android.os.Bundle;
import android.widget.Button;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class EmployeeActivity extends AppCompatActivity {

    Button btnScanRaw, btnViewWork; //btnScanFinished
    String employeeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee);

        btnScanRaw = findViewById(R.id.btnScanRaw);
        //btnScanFinished = findViewById(R.id.btnScanFinished);
        btnViewWork = findViewById(R.id.btnViewWork);

        // Receive employeeId from Login (if passed)
        employeeId = getIntent().getStringExtra("EMPLOYEE_ID");

        // Safety fallback: if not passed, get from FirebaseAuth
        if (employeeId == null || employeeId.isEmpty()) {
            String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
            if (email != null) {
                employeeId = email.replace(".", "_");
            }
        }

        // Scan RAW Barcode
        btnScanRaw.setOnClickListener(v -> {
            Intent intent = new Intent(EmployeeActivity.this, ScannerActivity.class);
            intent.putExtra("SCAN_TYPE", "RAW");
            startActivity(intent);
        });

        // Scan FINISHED Barcode
        /*btnScanFinished.setOnClickListener(v -> {
            Intent intent = new Intent(EmployeeActivity.this, ScannerActivity.class);
            intent.putExtra("SCAN_TYPE", "FINISHED");
            startActivity(intent);
        });*/

        // View Assigned Work
        btnViewWork.setOnClickListener(v -> {

            Intent intent = new Intent(EmployeeActivity.this,
                    ViewAssignedWorkActivity.class);

            intent.putExtra("EMPLOYEE_ID", employeeId);

            startActivity(intent);
        });
    }
}