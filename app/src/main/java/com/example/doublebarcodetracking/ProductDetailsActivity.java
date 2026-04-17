package com.example.doublebarcodetracking;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProductDetailsActivity extends AppCompatActivity {

    private TextView tvProductID, tvName, tvModel, tvCategory, tvBatch, tvManufacturedDate;
    private Button btnReportProblem,btnNext;

    String productID, name, model, category, batch, manufacturedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        tvProductID = findViewById(R.id.tvProductID);
        tvName = findViewById(R.id.tvName);
        tvModel = findViewById(R.id.tvModel);
        tvCategory = findViewById(R.id.tvCategory);
        tvBatch = findViewById(R.id.tvBatch);
        tvManufacturedDate = findViewById(R.id.tvManufacturedDate);
        btnReportProblem = findViewById(R.id.btnReportProblem);

        productID = getIntent().getStringExtra("productId");
        name = getIntent().getStringExtra("productName");
        model = getIntent().getStringExtra("model");
        category = getIntent().getStringExtra("category");
        batch = getIntent().getStringExtra("batchNumber");
        manufacturedDate = getIntent().getStringExtra("manufacturedDate");

        tvProductID.setText("Product ID: " + (productID != null ? productID : "N/A"));
        tvName.setText("Name: " + (name != null ? name : "N/A"));
        tvModel.setText("Model: " + (model != null ? model : "N/A"));
        tvCategory.setText("Category: " + (category != null ? category : "N/A"));
        tvBatch.setText("Batch Number: " + (batch != null ? batch : "N/A"));
        tvManufacturedDate.setText("Manufactured Date: " + (manufacturedDate != null ? manufacturedDate : "N/A"));

        // 🔥 Open Report Problem Screen
        btnReportProblem.setOnClickListener(v -> {

            Intent intent = new Intent(ProductDetailsActivity.this,
                    ReportProblemActivity.class);

            intent.putExtra("productId", productID);
            intent.putExtra("productName", name);
            intent.putExtra("batchNumber", batch);

            // If you want location, you can pass it here
            intent.putExtra("location", "Production Room");

            startActivity(intent);
        });

        Button btnStartTracking;

        btnStartTracking = findViewById(R.id.btnStartTracking);

        btnStartTracking.setOnClickListener(v -> {

            Intent intent = new Intent(ProductDetailsActivity.this,
                    ScanBarcode2Activity.class);

            intent.putExtra("productId", productID);

            startActivity(intent);
        });


    }
}