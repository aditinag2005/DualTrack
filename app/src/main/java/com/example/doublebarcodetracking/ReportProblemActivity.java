package com.example.doublebarcodetracking;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class ReportProblemActivity extends AppCompatActivity {

    TextView tvProductId, tvProductName, tvBatchNumber, tvLocation, tvEmployeeName;
    Spinner spinnerProblemType;
    Button btnSubmitProblem;

    DatabaseReference problemRef;
    FirebaseAuth auth;

    String productId, productName, batchNumber, location, employeeName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_problem);

        tvProductId = findViewById(R.id.tvProductId);
        tvProductName = findViewById(R.id.tvProductName);
        tvBatchNumber = findViewById(R.id.tvBatchNumber);
        tvLocation = findViewById(R.id.tvLocation);
        tvEmployeeName = findViewById(R.id.tvEmployeeName);
        spinnerProblemType = findViewById(R.id.spinnerProblemType);
        btnSubmitProblem = findViewById(R.id.btnSubmitProblem);

        auth = FirebaseAuth.getInstance();
        problemRef = FirebaseDatabase.getInstance().getReference("Problems");

        // Receive data from previous activity
        productId = getIntent().getStringExtra("productId");
        productName = getIntent().getStringExtra("productName");
        batchNumber = getIntent().getStringExtra("batchNumber");
        location = getIntent().getStringExtra("location");

        if (auth.getCurrentUser() != null) {
            employeeName = auth.getCurrentUser().getEmail();
        } else {
            employeeName = "Unknown";
        }

        // Set TextViews
        tvProductId.setText("Product ID: " + productId);
        tvProductName.setText("Product Name: " + productName);
        tvBatchNumber.setText("Batch Number: " + batchNumber);
        tvLocation.setText("Location: " + location);
        tvEmployeeName.setText("Employee: " + employeeName);

        // Spinner options
        String[] problemTypes = {
                "Damaged",
                "Missing Parts",
                "Quality Failure",
                "Wrong Batch",
                //"Barcode Error"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                problemTypes
        );

        spinnerProblemType.setAdapter(adapter);

        btnSubmitProblem.setOnClickListener(v -> saveProblem());
    }

    private void saveProblem() {

        String selectedProblem = spinnerProblemType.getSelectedItem().toString();

        String problemId = problemRef.push().getKey();

        HashMap<String, Object> problemMap = new HashMap<>();
        problemMap.put("productId", productId);
        problemMap.put("productName", productName);
        problemMap.put("batchNumber", batchNumber);
        problemMap.put("currentLocation", location);
        problemMap.put("employeeName", employeeName);
        problemMap.put("problemType", selectedProblem);
        problemMap.put("status", "Pending");
        problemMap.put("timestamp", System.currentTimeMillis());

        problemRef.child(problemId).setValue(problemMap)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Problem Reported Successfully", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to Report", Toast.LENGTH_SHORT).show());
    }
}