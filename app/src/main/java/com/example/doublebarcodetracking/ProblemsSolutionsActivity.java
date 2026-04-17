package com.example.doublebarcodetracking;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class ProblemsSolutionsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<ProblemModel> problemList;
    ProblemAdapter adapter;
    DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_problems_solutions);

        recyclerView = findViewById(R.id.recyclerProblems);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        problemList = new ArrayList<>();
        adapter = new ProblemAdapter(problemList);
        recyclerView.setAdapter(adapter);

        // Node must match ReportProblemActivity
        databaseReference = FirebaseDatabase.getInstance()
                .getReference("Problems");

        loadProblems();
    }

    private void loadProblems() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                problemList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    ProblemModel problem = dataSnapshot.getValue(ProblemModel.class);
                    if (problem != null) {
                        // IMPORTANT: set Firebase key as ID
                        problem.setId(dataSnapshot.getKey());
                        problemList.add(problem);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) { }
        });
    }
}