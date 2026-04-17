package com.example.doublebarcodetracking;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.android.gms.tasks.Task;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText emailEditText, passwordEditText;
    private Spinner roleSpinner;
    private Button loginButton, registerButton;
    private TextView forgotPasswordText;

    private FirebaseAuth auth;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference();

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        roleSpinner = findViewById(R.id.roleSpinner);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);
        forgotPasswordText = findViewById(R.id.forgotPasswordText);

        String[] roles = {"Select Role","Employee", "Technical Head","General Manager"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                roles
        );

        roleSpinner.setAdapter(adapter);

        // ================= REGISTER =================
        registerButton.setOnClickListener(v -> {

            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();
            String selectedRole = roleSpinner.getSelectedItem().toString();

            if (email.isEmpty() || password.isEmpty() || selectedRole.equals("Select Role")) {
                Toast.makeText(this,
                        "Please fill all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {

                            String userId = auth.getCurrentUser().getUid();

                            // Save role in Realtime Database
                            databaseReference.child("users")
                                    .child(userId)
                                    .child("role")
                                    .setValue(selectedRole.toLowerCase());

                            Toast.makeText(this,
                                    "Registration Successful",
                                    Toast.LENGTH_SHORT).show();

                        } else {

                            Toast.makeText(this,
                                    "Error: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });


        // ================= LOGIN =================
        loginButton.setOnClickListener(v -> {

            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this,
                        "Please enter email and password",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {

                            String uid = auth.getCurrentUser().getUid();

                            // Get role from Firebase
                            databaseReference.child("users")
                                    .child(uid)
                                    .child("role")
                                    .get()
                                    .addOnSuccessListener(snapshot -> {

                                        String role = snapshot.getValue(String.class);

                                        if (role == null) {
                                            Toast.makeText(this,
                                                    "Role not assigned",
                                                    Toast.LENGTH_SHORT).show();
                                            return;
                                        }

                                        openDashboard(role);
                                    });

                        } else {

                            Toast.makeText(this,
                                    "Invalid Email or Password",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });


        // ================= FORGOT PASSWORD =================
        forgotPasswordText.setOnClickListener(v -> {

            String email = emailEditText.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this,
                        "Enter your email first",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            auth.sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {

                            Toast.makeText(this,
                                    "Password reset email sent",
                                    Toast.LENGTH_LONG).show();

                        } else {

                            Toast.makeText(this,
                                    "Error: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }


    // ================= DASHBOARD =================
    private void openDashboard(String role) {

        if (role.equals("general manager")) {
            startActivity(new Intent(this, HRActivity.class));
        }
        else if (role.equals("employee")) {

            String email = emailEditText.getText().toString().trim();
            String employeeKey = email.replace(".", "_");

            Intent intent = new Intent(this, EmployeeActivity.class);
            intent.putExtra("EMPLOYEE_ID", employeeKey);

            startActivity(intent);
        }
        else if (role.equals("technical head")) {
            startActivity(new Intent(this, TechnicalHeadActivity.class));
        }

        finish();
    }
}