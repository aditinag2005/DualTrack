package com.example.doublebarcodetracking;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class DailyReportActivity extends AppCompatActivity {

    ListView listView;
    ArrayList<String> reportList;
    ArrayAdapter<String> adapter;

    DatabaseReference databaseRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_report);

        listView = findViewById(R.id.listView);
        reportList = new ArrayList<>();

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, reportList);

        listView.setAdapter(adapter);

        databaseRef = FirebaseDatabase.getInstance().getReference("Tracking");

        loadTodayData();
    }

    private void loadTodayData() {

        // 🔥 Get today's date
        String todayDate = new SimpleDateFormat("yyyy-MM-dd",
                Locale.getDefault()).format(new Date());

        databaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                reportList.clear();

                for (DataSnapshot productSnap : snapshot.getChildren()) {

                    // 🔹 CASE 1: Nested entries (4321 → entry1)
                    if (productSnap.hasChildren() &&
                            productSnap.child("productId").getValue() == null) {

                        for (DataSnapshot entrySnap : productSnap.getChildren()) {

                            String productId = entrySnap.child("productId").getValue(String.class);
                            String deskId = entrySnap.child("deskId").getValue(String.class);
                            String time = entrySnap.child("time").getValue(String.class);

                            if (time != null && time.length() >= 10) {

                                String entryDate = time.substring(0, 10);
                                String todayDate = new SimpleDateFormat("yyyy-MM-dd",
                                        Locale.getDefault()).format(new Date());

                                if (entryDate.equals(todayDate)) {

                                    reportList.add("📦 " + productId +
                                            "\n📍 " + deskId +
                                            "\n⏰ " + time);
                                }
                            }
                        }

                    }
                    // 🔹 CASE 2: Direct entry (-OpKGj...)
                    else {

                        String productId = productSnap.child("productId").getValue(String.class);
                        String deskId = productSnap.child("deskId").getValue(String.class);
                        String time = productSnap.child("time").getValue(String.class);

                        if (time != null && time.length() >= 10) {

                            String entryDate = time.substring(0, 10);
                            String todayDate = new SimpleDateFormat("yyyy-MM-dd",
                                    Locale.getDefault()).format(new Date());

                            if (entryDate.equals(todayDate)) {

                                reportList.add("📦 " + productId +
                                        "\n📍 " + deskId +
                                        "\n⏰ " + time);
                            }
                        }
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {

            }
        });
    }
}