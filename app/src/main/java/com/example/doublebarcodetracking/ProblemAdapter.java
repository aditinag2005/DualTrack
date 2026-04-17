package com.example.doublebarcodetracking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class ProblemAdapter extends RecyclerView.Adapter<ProblemAdapter.MyViewHolder> {

    private List<ProblemModel> problemList;
    private DatabaseReference problemNode;

    public ProblemAdapter(List<ProblemModel> problemList) {
        this.problemList = problemList;
        // Make sure this matches the node used in ReportProblemActivity
        problemNode = FirebaseDatabase.getInstance().getReference("Problems");
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.problem_row, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        ProblemModel problem = problemList.get(position);

        // Bind data
        holder.tvSrNo.setText(String.valueOf(position + 1));
        holder.tvProductId.setText(problem.getProductId());
        holder.tvProductName.setText(problem.getProductName());
        holder.tvBatch.setText(problem.getBatchNumber());
        holder.tvLocation.setText(problem.getCurrentLocation());
        holder.tvEmail.setText(problem.getEmployeeName());
        holder.tvProblem.setText(problem.getProblemType());

        // Show resolved status or button
        if ("Resolved".equals(problem.getStatus())) {
            holder.btnResolve.setVisibility(View.GONE);
            holder.tvResolved.setVisibility(View.VISIBLE);
        } else {
            holder.btnResolve.setVisibility(View.VISIBLE);
            holder.tvResolved.setVisibility(View.GONE);

            holder.btnResolve.setOnClickListener(v -> {
                // Update Firebase
                problemNode.child(problem.getId())
                        .child("status")
                        .setValue("Resolved");

                // Update UI immediately
                holder.btnResolve.setVisibility(View.GONE);
                holder.tvResolved.setVisibility(View.VISIBLE);

                // Optional: update local list to persist in RecyclerView
                problem.setStatus("Resolved");
            });
        }
    }

    @Override
    public int getItemCount() {
        return problemList.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        TextView tvSrNo, tvProductId, tvProductName, tvBatch, tvLocation, tvEmail, tvProblem, tvResolved;
        Button btnResolve;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            tvSrNo = itemView.findViewById(R.id.tvSrNo);
            tvProductId = itemView.findViewById(R.id.tvProductId);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvBatch = itemView.findViewById(R.id.tvBatch);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvProblem = itemView.findViewById(R.id.tvProblem);

            btnResolve = itemView.findViewById(R.id.btnResolve);
            tvResolved = itemView.findViewById(R.id.tvResolved);
        }
    }
}