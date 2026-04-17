package com.example.doublebarcodetracking;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.app.DatePickerDialog;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import java.util.Calendar;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AssignWorkActivity extends AppCompatActivity {

    private EditText etDate, etEmail, etMachine, etDesk, etDeadline;
    private Spinner spinnerShift;
    private Button btnAssign;

    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assign_work);

        etDate = findViewById(R.id.etDate);
        etEmail = findViewById(R.id.etEmail);
        spinnerShift = findViewById(R.id.spinnerShift);

        String[] shifts = {"Morning", "Evening", "Night"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                shifts);

        spinnerShift.setAdapter(adapter);

        etMachine = findViewById(R.id.etMachine);
        etDesk = findViewById(R.id.etDesk);
        etDeadline = findViewById(R.id.etDeadline);
        btnAssign = findViewById(R.id.btnAssign);

        Calendar calendar = Calendar.getInstance();

        etDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, year, month, day) -> {
                month = month + 1;
                etDate.setText(String.format("%02d-%02d-%d", day, month, year));
            },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        etDeadline.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, year, month, day) -> {
                month = month + 1;
                etDeadline.setText(String.format("%02d-%02d-%d", day, month, year));
            },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        databaseReference = FirebaseDatabase.getInstance().getReference("AssignedWork");

        btnAssign.setOnClickListener(v -> assignWork());
    }

    private void assignWork() {

        String date = etDate.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String shift = spinnerShift.getSelectedItem().toString();
        String machine = etMachine.getText().toString().trim();
        String desk = etDesk.getText().toString().trim();
        String deadline = etDeadline.getText().toString().trim();

        if (date.isEmpty() || email.isEmpty() || shift.isEmpty() ||
                machine.isEmpty() || desk.isEmpty() || deadline.isEmpty()) {

            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String employeeKey = email.replace(".", "_");

        DatabaseReference employeeRef = databaseReference.child(employeeKey);

        String workId = employeeRef.push().getKey();

        AssignedWorkModel model = new AssignedWorkModel();

        model.setKey(workId);
        model.setDate(date);
        model.setEmployeeEmail(email);
        model.setShift(shift);
        model.setMachineName(machine);
        model.setDeskAssigned(desk);
        model.setDeadline(deadline);
        model.setStatus("Pending");

        // ⭐ IMPORTANT FIX
        model.setUpdated(false);

        employeeRef.child(workId).setValue(model)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Work Assigned Successfully", Toast.LENGTH_SHORT).show();
                    clearFields();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to Assign Work", Toast.LENGTH_SHORT).show());
    }

    private void clearFields() {

        etDate.setText("");
        etEmail.setText("");
        spinnerShift.setSelection(0);
        etMachine.setText("");
        etDesk.setText("");
        etDeadline.setText("");
    }
}