package com.example.doublebarcodetracking;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class UpdateStatusActivity extends AppCompatActivity {

    EditText etProductId;
    Spinner spinnerStatus;
    Button btnUpdate;

    DatabaseReference reference;

    String employeeId = "emp01";  // Later make dynamic

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_status);

        etProductId = findViewById(R.id.etProductId);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnUpdate = findViewById(R.id.btnUpdate);

        // Setup Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.status_options,
                android.R.layout.simple_spinner_item);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);

        // Firebase reference
        reference = FirebaseDatabase.getInstance()
                .getReference("AssignedWork")
                .child(employeeId);

        // Auto-fill Product ID if passed from ScannerActivity
        String scannedProductId = getIntent().getStringExtra("PRODUCT_ID");
        if (scannedProductId != null) {
            etProductId.setText(scannedProductId);
        }

        btnUpdate.setOnClickListener(v -> {
            String productId = etProductId.getText().toString().trim();
            String newStatus = spinnerStatus.getSelectedItem().toString();
            checkAndUpdateStatus(productId, newStatus);
        });
    }

    private void checkAndUpdateStatus(String productId, String newStatus) {
        if (productId.isEmpty()) {
            Toast.makeText(this, "Enter Product ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if product exists
        reference.child(productId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Product exists → update status
                    snapshot.getRef().child("status").setValue(newStatus)
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(UpdateStatusActivity.this,
                                            "Status Updated Successfully", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(UpdateStatusActivity.this,
                                            "Failed to update status: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                } else {
                    Toast.makeText(UpdateStatusActivity.this,
                            "Product Not Found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(UpdateStatusActivity.this,
                        "Database Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}