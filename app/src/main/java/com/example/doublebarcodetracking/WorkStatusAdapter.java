package com.example.doublebarcodetracking;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class WorkStatusAdapter extends RecyclerView.Adapter<WorkStatusAdapter.MyViewHolder> {

    List<WorkModel> workList;

    public WorkStatusAdapter(List<WorkModel> workList) {
        this.workList = workList;
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        TextView serial, date, email, shift, machine, desk, deadline, status;

        public MyViewHolder(View itemView) {
            super(itemView);

            serial = itemView.findViewById(R.id.tvSerial);
            date = itemView.findViewById(R.id.tvDate);
            email = itemView.findViewById(R.id.tvEmail);
            shift = itemView.findViewById(R.id.tvShift);
            machine = itemView.findViewById(R.id.tvMachine);
            desk = itemView.findViewById(R.id.tvDesk);
            deadline = itemView.findViewById(R.id.tvDeadline);
            status = itemView.findViewById(R.id.tvStatus);
        }
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.work_status_row, parent, false);

        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        WorkModel work = workList.get(position);

        holder.serial.setText(String.valueOf(position + 1));
        holder.date.setText(work.getDate());
        holder.email.setText(work.getEmployeeEmail());
        holder.shift.setText(work.getShift());
        holder.machine.setText(work.getMachineName());
        holder.desk.setText(work.getDeskAssigned());
        holder.deadline.setText(work.getDeadline());

        String statusText = work.getStatus();

        if (statusText == null || statusText.isEmpty()) {
            statusText = "Pending";
        }

        holder.status.setText(statusText);

        if (statusText.equalsIgnoreCase("Completed")) {
            holder.status.setTextColor(Color.GREEN);
        }
        else if (statusText.equalsIgnoreCase("In Progress")) {
            holder.status.setTextColor(Color.BLUE);
        }
        else {
            holder.status.setTextColor(Color.RED);
        }

        // Highlight updated row
        if (work.isUpdated()) {
            holder.itemView.setBackgroundColor(Color.parseColor("#FFF9C4"));
        } else {
            holder.itemView.setBackgroundColor(Color.WHITE);
        }
    }

    @Override
    public int getItemCount() {
        return workList.size();
    }
}