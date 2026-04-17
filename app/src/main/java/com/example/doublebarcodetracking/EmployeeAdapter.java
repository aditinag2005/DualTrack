package com.example.doublebarcodetracking;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.ViewHolder> {

    Context context;
    List<EmployeeSummary> list;

    public EmployeeAdapter(Context context, List<EmployeeSummary> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_employee, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        EmployeeSummary model = list.get(position);

        holder.txtEmployeeId.setText("Employee: " + model.getEmployeeId());

        // Convert list to string
        //holder.txtProducts.setText("Products: " + model.getProductList().toString());
        if (model.getProductList() != null) {
            holder.txtProducts.setText("Products: " + model.getProductList().toString());
        } else {
            holder.txtProducts.setText("Products: []");
        }

        // Count
        //holder.txtCount.setText("Count: " + model.getProductList().size());
        if (model.getProductList() != null) {
            holder.txtCount.setText("Count: " + model.getProductList().size());
        } else {
            holder.txtCount.setText("Count: 0");
        }
    }

    /*@Override
    public int getItemCount() {
        return list.size();
    }*/

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtEmployeeId, txtProducts, txtCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtEmployeeId = itemView.findViewById(R.id.txtEmployeeId);
            txtProducts = itemView.findViewById(R.id.txtProducts);
            txtCount = itemView.findViewById(R.id.txtCount);
        }
    }
}