package com.example.doublebarcodetracking;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

import java.util.*;

public class MonthlyReportActivity extends AppCompatActivity {

    ListView listView;
    Spinner spinnerMonth;

    ArrayList<String> reportList;
    ArrayAdapter<String> adapter;

    DatabaseReference databaseRef;

    // 🔥 Store all months
    Set<String> monthSet = new HashSet<>();

    // 🔥 Store all entries
    List<DataSnapshot> allEntries = new ArrayList<>();

    // 🔥 Maps
    Map<String, Integer> countMap = new HashMap<>();
    Map<String, String> lastLocationMap = new HashMap<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_monthly_report);

        listView = findViewById(R.id.listView);
        spinnerMonth = findViewById(R.id.spinnerMonth);

        // ✅ SAFETY CHECK (prevents crash)
        if (spinnerMonth == null) {
            Toast.makeText(this, "Spinner not found!", Toast.LENGTH_LONG).show();
            return;
        }

        reportList = new ArrayList<>();

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, reportList);

        listView.setAdapter(adapter);

        databaseRef = FirebaseDatabase.getInstance().getReference("Tracking");

        loadAllData();
    }

    // 🔥 LOAD ALL DATA FIRST
    private void loadAllData() {

        databaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                allEntries.clear();
                monthSet.clear();

                for (DataSnapshot productSnap : snapshot.getChildren()) {

                    if (productSnap.child("time").exists()) {

                        processMonth(productSnap);
                        allEntries.add(productSnap);

                    } else {

                        for (DataSnapshot entrySnap : productSnap.getChildren()) {

                            if (entrySnap.child("time").exists()) {
                                processMonth(entrySnap);
                                allEntries.add(entrySnap);
                            }
                        }
                    }
                }

                setupSpinner();
            }

            @Override
            public void onCancelled(DatabaseError error) {

            }
        });
    }

    // 🔥 EXTRACT MONTHS
    private void processMonth(DataSnapshot entrySnap) {

        String time = entrySnap.child("time").getValue(String.class);

        if (time != null && time.length() >= 7) {
            String month = time.substring(0, 7);
            monthSet.add(month);
        }
    }

    // 🔥 SETUP DROPDOWN
    private void setupSpinner() {

        List<String> monthList = new ArrayList<>(monthSet);

        if (monthList.isEmpty()) {
            reportList.add("❌ No data available in database");
            adapter.notifyDataSetChanged();
            return;
        }

        Collections.sort(monthList);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                monthList
        );

        spinnerMonth.setAdapter(spinnerAdapter);

        spinnerMonth.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {

                if (position < 0 || position >= monthList.size()) return;

                String selectedMonth = monthList.get(position);
                loadFilteredReport(selectedMonth);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {

            }
        });
    }

    // 🔥 FILTER REPORT BASED ON SELECTED MONTH
    private void loadFilteredReport(String selectedMonth) {

        reportList.clear();
        countMap.clear();
        lastLocationMap.clear();

        for (DataSnapshot entrySnap : allEntries) {

            String productId = entrySnap.child("productId").getValue(String.class);
            String deskId = entrySnap.child("deskId").getValue(String.class);
            String time = entrySnap.child("time").getValue(String.class);

            if (productId == null || time == null) continue;

            if (time.length() < 7) continue;

            String month = time.substring(0, 7);

            if (month.equals(selectedMonth)) {

                int count = countMap.containsKey(productId)
                        ? countMap.get(productId) : 0;

                countMap.put(productId, count + 1);
                lastLocationMap.put(productId, deskId);
            }
        }

        // 🔥 DISPLAY
        if (countMap.isEmpty()) {
            reportList.add("❌ No records for selected month");
        } else {

            reportList.add("📅 Month: " + selectedMonth + "\n");

            for (String productId : countMap.keySet()) {

                String result =
                        "📦 Product: " + productId +
                                "\n🔄 Movements: " + countMap.get(productId) +
                                "\n📍 Last Location: " + lastLocationMap.get(productId) +
                                "\n-------------------------";

                reportList.add(result);
            }
        }

        adapter.notifyDataSetChanged();
    }
}