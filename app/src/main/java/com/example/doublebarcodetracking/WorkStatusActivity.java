package com.example.doublebarcodetracking;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class WorkStatusActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<WorkModel> workList;
    WorkStatusAdapter adapter;
    DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_work_status);

        recyclerView = findViewById(R.id.recyclerViewWorkStatus);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        workList = new ArrayList<>();
        adapter = new WorkStatusAdapter(workList);
        recyclerView.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("AssignedWork");

        loadWorkStatus();
    }

    private void loadWorkStatus() {

        databaseReference.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                workList.clear();

                for (DataSnapshot employeeSnapshot : snapshot.getChildren()) {

                    for (DataSnapshot workSnapshot : employeeSnapshot.getChildren()) {

                        WorkModel work = workSnapshot.getValue(WorkModel.class);

                        if (work != null) {

                            Boolean updatedValue =
                                    workSnapshot.child("updated").getValue(Boolean.class);

                            if (updatedValue != null && updatedValue) {

                                work.setUpdated(true);

                                // reset after 1 second so UI shows highlight
                                //workSnapshot.getRef().child("updated").setValue(false);

                            } else {
                                work.setUpdated(false);
                            }

                            workList.add(work);
                        }
                    }
                }

                // keep assignment order
                Collections.sort(workList, new Comparator<WorkModel>() {
                    @Override
                    public int compare(WorkModel w1, WorkModel w2) {
                        return w1.getDate().compareTo(w2.getDate());
                    }
                });

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {

            }
        });
    }
}