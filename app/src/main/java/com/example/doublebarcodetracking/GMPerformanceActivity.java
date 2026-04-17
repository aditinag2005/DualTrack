package com.example.doublebarcodetracking;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.*;

public class GMPerformanceActivity extends AppCompatActivity {

    Button btnSelectDate;
    RecyclerView recyclerView;

    DatabaseReference databaseReference;

    List<EmployeeSummary> summaryList = new ArrayList<>();
    EmployeeAdapter adapter;

    String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gmperformance);

        // 🔹 Step 1: Connect UI
        btnSelectDate = findViewById(R.id.btnSelectDate);
        recyclerView = findViewById(R.id.recyclerEmployee);

        // 🔥 VERY IMPORTANT
        summaryList = new ArrayList<>();

        /*if (summaryList.isEmpty()) {
            Toast.makeText(GMPerformanceActivity.this, "No Data Found", Toast.LENGTH_SHORT).show();
        }*/

        adapter = new EmployeeAdapter(this, summaryList);

        // 🔹 Step 2: Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EmployeeAdapter(this, summaryList);
        recyclerView.setAdapter(adapter);

        // 🔹 Step 3: Firebase Reference
        //databaseReference = FirebaseDatabase.getInstance().getReference("performance_logs");

        databaseReference = FirebaseDatabase.getInstance().getReference();

        // 🔹 Step 4: Date Picker
        btnSelectDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            DatePickerDialog dialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {

                        selectedDate = String.format("%04d-%02d-%02d", year, (month + 1), dayOfMonth);
                        btnSelectDate.setText(selectedDate);

                        //loadData(selectedDate);
                        try {
                            loadData(selectedDate);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));

            dialog.show();
        });

    }

    /*private void loadData(String selectedDate) {

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                summaryList.clear();

                HashMap<String, List<String>> map = new HashMap<>();

                for (DataSnapshot data : snapshot.getChildren()) {

                    try {
                        String date = data.child("date").getValue(String.class);
                        String empId = data.child("employeeId").getValue(String.class);
                        String productId = data.child("productId").getValue(String.class);

                        // 🔥 IMPORTANT FILTER
                        if (date == null || !date.equals(selectedDate)) continue;

                        if (empId == null || productId == null) continue;

                        if (!map.containsKey(empId)) {
                            map.put(empId, new ArrayList<>());
                        }

                        map.get(empId).add(productId);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                // Convert to list
                for (String emp : map.keySet()) {
                    summaryList.add(new EmployeeSummary(emp, map.get(emp)));
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
            }
        });
    }*/

    private void loadData(String selectedDate) {

        FirebaseDatabase.getInstance()
                .getReference("performance_logs")
                .limitToFirst(100)
                .addListenerForSingleValueEvent(new ValueEventListener() {

                    @Override
                    public void onDataChange(DataSnapshot snapshot) {

                        summaryList.clear();

                        if (!snapshot.exists()) {
                            Toast.makeText(GMPerformanceActivity.this, "No Data in Firebase", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        HashMap<String, List<String>> map = new HashMap<>();

                        for (DataSnapshot data : snapshot.getChildren()) {

                            String date = data.child("date").getValue(String.class);
                            String empId = data.child("employeeId").getValue(String.class);
                            String productId = data.child("productId").getValue(String.class);

                            Log.d("CHECK", "DB: " + date + " SELECTED: " + selectedDate);

                            if (date == null || !date.equals(selectedDate)) continue;
                            if (empId == null || productId == null) continue;

                            if (!map.containsKey(empId)) {
                                map.put(empId, new ArrayList<>());
                            }

                            map.get(empId).add(productId);
                        }

                        for (String emp : map.keySet()) {
                            summaryList.add(new EmployeeSummary(emp, map.get(emp)));
                        }

                        adapter.notifyDataSetChanged();

                        if (summaryList.isEmpty()) {
                            Toast.makeText(GMPerformanceActivity.this, "No Data Found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(GMPerformanceActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}