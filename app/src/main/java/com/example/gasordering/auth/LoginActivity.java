package com.example.gasordering.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gasordering.admin.AdminDashboardActivity;
import com.example.gasordering.agent.AgentDashboardActivity;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.User;
import com.example.gasordering.owner.OwnerDashboardActivity;
import com.example.gasordering.session.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.example.gasordering.R;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin, btnRegister;
    private FirebaseHelper firebaseHelper;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);

        if (session.isLoggedIn()) {
            redirectByRole(session.getUserRole());
            return;
        }

        setContentView(R.layout.activity_login);

        firebaseHelper = FirebaseHelper.getInstance();
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> login());
        btnRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Enter email");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Enter password");
            return;
        }

        firebaseHelper.getUserByEmailAndPassword(email, password)
                .addOnSuccessListener(user -> {
                    if (user == null) {
                        Toast.makeText(LoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                    } else {
                        session.createSession(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
                        redirectByRole(user.getRole());
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(LoginActivity.this, "Login failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void redirectByRole(String role) {
        Intent intent;
        switch (role) {
            case "ADMIN":
                intent = new Intent(this, AdminDashboardActivity.class);
                break;
            case "COMPANY_OWNER":
                intent = new Intent(this, OwnerDashboardActivity.class);
                break;
            default:
                intent = new Intent(this, AgentDashboardActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}

