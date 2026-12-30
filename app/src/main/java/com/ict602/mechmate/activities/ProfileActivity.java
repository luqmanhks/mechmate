package com.ict602.mechmate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.ict602.mechmate.R;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvRoleBadge;
    private EditText etName, etPhone;
    private Button btnUpdate, btnDelete, btnLogout;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser current = auth.getCurrentUser();
        if (current == null) {
            finish();
            return;
        }
        uid = current.getUid();

        tvRoleBadge = findViewById(R.id.tvRoleBadge);
        etName = findViewById(R.id.etProfileName);
        etPhone = findViewById(R.id.etProfilePhone);
        btnUpdate = findViewById(R.id.btnUpdateProfile);
        btnDelete = findViewById(R.id.btnDeleteProfile);
        btnLogout = findViewById(R.id.btnLogout);

        loadProfile();

        btnUpdate.setOnClickListener(v -> {
            Map<String, Object> updates = new HashMap<>();
            updates.put("fullName", etName.getText().toString().trim());
            updates.put("phone", etPhone.getText().toString().trim());
            db.collection("users").document(uid).update(updates)
                    .addOnSuccessListener(unused ->
                            Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show());
        });

        btnDelete.setOnClickListener(v -> db.collection("users").document(uid).delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Profile record deleted", Toast.LENGTH_SHORT).show();
                    auth.signOut();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                }));

        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void loadProfile() {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String role = doc.getString("role");
                        tvRoleBadge.setText("Role: " + (role != null ? role : "USER"));
                        etName.setText(doc.getString("fullName"));
                        etPhone.setText(doc.getString("phone"));
                    }
                });
    }
}