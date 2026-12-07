package com.studentportal.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.studentportal.android.R;
import com.studentportal.android.data.PortalRepository;
import com.studentportal.android.model.User;

public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private PortalRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        repo = PortalRepository.getInstance(this);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);

        findViewById(R.id.btnLogin).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.chipStudent).setOnClickListener(v -> quickLogin("student1", "pass123"));
        findViewById(R.id.chipTeacher).setOnClickListener(v -> quickLogin("teacher1", "pass123"));
        findViewById(R.id.chipAdmin).setOnClickListener(v -> quickLogin("admin", "admin123"));
    }

    private void quickLogin(String username, String password) {
        etUsername.setText(username);
        etPassword.setText(password);
        attemptLogin();
    }

    private void attemptLogin() {
        String u = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String p = etPassword.getText() != null ? etPassword.getText().toString() : "";
        if (u.isEmpty() || p.isEmpty()) {
            Toast.makeText(this, "Please enter username and password.", Toast.LENGTH_SHORT).show();
            return;
        }
        User user = repo.login(u, p);
        if (user == null) {
            Toast.makeText(this, "Invalid credentials or inactive account.", Toast.LENGTH_SHORT).show();
            return;
        }
        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }
}
