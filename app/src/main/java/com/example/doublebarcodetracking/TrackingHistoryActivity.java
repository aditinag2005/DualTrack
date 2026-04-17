package com.example.doublebarcodetracking;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

public class TrackingHistoryActivity extends AppCompatActivity {

    EditText etProductId;
    Button btnFetch,btnSelectDate;
    TextView tvDetails, tvTracking;

    DatabaseReference dbRef;

    String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tracking_history);

        etProductId = findViewById(R.id.etProductId);
        btnFetch = findViewById(R.id.btnFetch);
        //tvDetails = findViewById(R.id.tvDetails);
        tvTracking = findViewById(R.id.tvTracking);
        btnSelectDate = findViewById(R.id.btnSelectDate);

        dbRef = FirebaseDatabase.getInstance().getReference();

        btnFetch.setOnClickListener(v -> {
            String productId = etProductId.getText().toString().trim();

            if (productId.isEmpty()) {
                Toast.makeText(this, "Enter Product ID", Toast.LENGTH_SHORT).show();
                return;
            }

            //fetchProductDetails(productId);
            fetchTrackingHistory(productId);
        });

        btnSelectDate.setOnClickListener(v -> {

            java.util.Calendar calendar = java.util.Calendar.getInstance();

            android.app.DatePickerDialog dialog = new android.app.DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {

                        selectedDate = String.format("%04d-%02d-%02d",
                                year, (month + 1), dayOfMonth);

                        btnSelectDate.setText(selectedDate);

                    },
                    calendar.get(java.util.Calendar.YEAR),
                    calendar.get(java.util.Calendar.MONTH),
                    calendar.get(java.util.Calendar.DAY_OF_MONTH));

            dialog.show();
        });
    }

    //🔹 Fetch Product Details
    /*private void fetchProductDetails(String productId) {

        dbRef.child("Products").child(productId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (snapshot.exists()) {

                        String name = snapshot.child("productName").getValue(String.class);
                        String model = snapshot.child("model").getValue(String.class);
                        String category = snapshot.child("category").getValue(String.class);

                        tvDetails.setText(
                                "Product ID: " + productId + "\n" +
                                        "Name: " + name + "\n" +
                                        "Model: " + model + "\n" +
                                        "Category: " + category
                        );

                    } else {
                        tvDetails.setText("Product not found");
                    }
                });
    }*/

    // 🔹 Fetch Tracking History
    /*private void fetchTrackingHistory(String productId) {

        dbRef.child("Tracking")
                .get()
                .addOnSuccessListener(snapshot -> {

                    StringBuilder history = new StringBuilder();

                    for (DataSnapshot data : snapshot.getChildren()) {

                        String pId = data.child("productId").getValue(String.class);

                        if (productId.equals(pId)) {

                            String desk = data.child("deskId").getValue(String.class);
                            String time = data.child("time").getValue(String.class);

                            history.append(desk)
                                    .append(" → ")
                                    .append(time)
                                    .append("\n");
                        }
                    }

                    if (history.length() == 0) {
                        tvTracking.setText("No tracking found");
                    } else {
                        tvTracking.setText(history.toString());
                    }
                });
    }*/

    private void fetchTrackingHistory(String productId) {

        //if (selectedDate.isEmpty()) {
        if (selectedDate == null || selectedDate.isEmpty()){
            Toast.makeText(this, "Select Date First", Toast.LENGTH_SHORT).show();
            return;
        }

        dbRef.child("Tracking")
                .get()
                .addOnSuccessListener(snapshot -> {

                    StringBuilder history = new StringBuilder();

                    for (DataSnapshot data : snapshot.getChildren()) {

                        String pId = data.child("productId").getValue(String.class);
                        String time = data.child("time").getValue(String.class);

                        if (pId == null || time == null) continue;

                        // 🔥 Extract date from time
                        String date = time.split(" ")[0];

                        // 🔥 FILTER BOTH productId + date
                        if (productId.equals(pId) && selectedDate.equals(date)) {

                            String desk = data.child("deskId").getValue(String.class);

                            history.append(desk)
                                    .append(" → ")
                                    .append(time)
                                    .append("\n");
                        }
                    }

                    if (history.length() == 0) {
                        tvTracking.setText("No tracking found for selected date");
                    } else {
                        tvTracking.setText(history.toString());
                    }
                });
    }
}