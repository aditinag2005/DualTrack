package com.example.doublebarcodetracking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.List;

public class AssignedWorkAdapter extends RecyclerView.Adapter<AssignedWorkAdapter.ViewHolder> {

    private List<AssignedWorkModel> workList;
    private String employeeId;

    public AssignedWorkAdapter(List<AssignedWorkModel> workList, String employeeId) {
        this.workList = workList;
        this.employeeId = employeeId;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_assigned_work, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        AssignedWorkModel model = workList.get(position);

        String email = model.getEmployeeEmail();

        if (email == null || email.isEmpty()) {
            email = employeeId.replace("_", ".");
        }

        holder.tvEmail.setText("Employee: " + email);
        holder.tvDate.setText("Date: " + safe(model.getDate()));
        holder.tvShift.setText("Shift: " + safe(model.getShift()));
        holder.tvMachine.setText("Machine: " + safe(model.getMachineName()));
        holder.tvDesk.setText("Desk: " + safe(model.getDeskAssigned()));
        holder.tvDeadline.setText("Deadline: " + safe(model.getDeadline()));

        String[] statusOptions = {"Pending", "In Progress", "Completed"};

        ArrayAdapter<String> spinnerAdapter =
                new ArrayAdapter<>(holder.itemView.getContext(),
                        android.R.layout.simple_spinner_dropdown_item,
                        statusOptions);

        holder.spinnerStatus.setAdapter(spinnerAdapter);

        String currentStatus = model.getStatus();
        if (currentStatus == null) currentStatus = "Pending";

        int spinnerPosition = spinnerAdapter.getPosition(currentStatus);

        holder.spinnerStatus.setOnItemSelectedListener(null);
        holder.spinnerStatus.setSelection(spinnerPosition);

        holder.spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {

                String selectedStatus = parent.getItemAtPosition(pos).toString();

                if (!selectedStatus.equals(model.getStatus())) {

                    String workKey = model.getKey();

                    if (workKey == null || workKey.isEmpty()) {
                        Toast.makeText(holder.itemView.getContext(),
                                "Task Key Missing", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    DatabaseReference ref = FirebaseDatabase.getInstance()
                            .getReference("AssignedWork")
                            .child(employeeId)
                            .child(workKey);

                    HashMap<String, Object> updates = new HashMap<>();
                    updates.put("status", selectedStatus);
                    updates.put("updated", true);

                    ref.updateChildren(updates)
                            .addOnSuccessListener(unused -> {

                                model.setStatus(selectedStatus);

                                Toast.makeText(holder.itemView.getContext(),
                                        "Status Updated Successfully",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(holder.itemView.getContext(),
                                        "Update Failed: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    @Override
    public int getItemCount() {
        return workList == null ? 0 : workList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvDate, tvEmail, tvShift, tvMachine, tvDesk, tvDeadline;
        Spinner spinnerStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvDate = itemView.findViewById(R.id.tvDate);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvShift = itemView.findViewById(R.id.tvShift);
            tvMachine = itemView.findViewById(R.id.tvMachine);
            tvDesk = itemView.findViewById(R.id.tvDesk);
            tvDeadline = itemView.findViewById(R.id.tvDeadline);
            spinnerStatus = itemView.findViewById(R.id.spinnerStatus);
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}