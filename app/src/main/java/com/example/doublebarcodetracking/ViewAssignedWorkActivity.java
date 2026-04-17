package com.example.doublebarcodetracking;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ViewAssignedWorkActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    AssignedWorkAdapter adapter;
    List<AssignedWorkModel> workList;

    DatabaseReference databaseReference;

    String employeeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_assigned_work);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        workList = new ArrayList<>();

        employeeId = getIntent().getStringExtra("EMPLOYEE_ID");

        if (employeeId == null || employeeId.isEmpty()) {
            Toast.makeText(this, "Employee ID Missing!", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Employee ID: " + employeeId, Toast.LENGTH_LONG).show();
        }

        adapter = new AssignedWorkAdapter(workList, employeeId);
        recyclerView.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance()
                .getReference("AssignedWork")
                .child(employeeId);

        databaseReference.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                workList.clear();

                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {

                    AssignedWorkModel work =
                            dataSnapshot.getValue(AssignedWorkModel.class);

                    if (work != null) {
                        work.setKey(dataSnapshot.getKey());
                        workList.add(work);
                    }
                }

                adapter.notifyDataSetChanged();

                Toast.makeText(ViewAssignedWorkActivity.this,
                        "Tasks Loaded: " + workList.size(),
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(ViewAssignedWorkActivity.this,
                        "Database Error",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}