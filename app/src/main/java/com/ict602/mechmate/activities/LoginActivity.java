package com.ict602.mechmate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import com.ict602.mechmate.MainActivity;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.ict602.mechmate.R;
import com.ict602.mechmate.models.UserProfile;

public class LoginActivity extends AppCompatActivity {

    private EditText etFullName, etPhone, etEmail, etPassword;
    private RadioGroup rgRole;
    private Button btnLogin, btnRegister;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgRole = findViewById(R.id.rgRole);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> loginUser());
        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Email and password are required", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(res -> {
                    String uid = res.getUser().getUid();
                    db.collection("users").document(uid).get()
                            .addOnSuccessListener(doc -> {
                                String role = doc.getString("role");
                                openDashboard(role != null ? role : "USER");
                            });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void registerUser() {
        String name = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String role = rgRole.getCheckedRadioButtonId() == R.id.rbAdmin ? "ADMIN" : "USER";

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || password.length() < 6) {
            Toast.makeText(this, "Fill name, email, and password (min 6 chars)", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(res -> {
                    String uid = res.getUser().getUid();
                    UserProfile profile = new UserProfile(uid, name, email, phone, role);
                    db.collection("users").document(uid).set(profile)
                            .addOnSuccessListener(unused -> openDashboard(role));
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Register failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void openDashboard(String role) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("user_role", role);
        startActivity(intent);
        finish();
    }
}