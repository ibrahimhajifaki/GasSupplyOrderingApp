package com.example.gasordering.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import com.example.gasordering.R;
import com.example.gasordering.auth.ChangePasswordActivity;
import com.example.gasordering.auth.LoginActivity;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.session.SessionManager;
import com.google.android.material.button.MaterialButton;

public class AdminDashboardActivity extends AppCompatActivity {

    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private TextView tvWelcome, tvUserRole, tvTotalUsers, tvTotalCompanies;
    private CardView cardCompanies, cardOwners, cardMap, cardChangePassword;
    // REMOVED: cardCylinderSizes
    private MaterialButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvUserRole = findViewById(R.id.tvUserRole);
        tvTotalUsers = findViewById(R.id.tvTotalUsers);
        tvTotalCompanies = findViewById(R.id.tvTotalCompanies);
        cardCompanies = findViewById(R.id.cardCompanies);
        // REMOVED: cardCylinderSizes
        cardOwners = findViewById(R.id.cardOwners);
        cardMap = findViewById(R.id.cardMap);
        cardChangePassword = findViewById(R.id.cardChangePassword);
        btnLogout = findViewById(R.id.btnLogout);

        String role = session.getUserRole();
        String roleDisplay = "👑 Administrator";
        tvWelcome.setText("Welcome, " + session.getUserName() + "!");
        tvUserRole.setText(roleDisplay);

        cardCompanies.setOnClickListener(v ->
                startActivity(new Intent(this, ManageCompaniesActivity.class)));
        // REMOVED: cardCylinderSizes click listener
        cardOwners.setOnClickListener(v ->
                startActivity(new Intent(this, ManageOwnersActivity.class)));
        cardMap.setOnClickListener(v ->
                startActivity(new Intent(this, AdminMapActivity.class)));
        cardChangePassword.setOnClickListener(v ->
                startActivity(new Intent(this, ChangePasswordActivity.class)));

        btnLogout.setOnClickListener(v -> {
            session.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        firebaseHelper.getTotalUsers().addOnSuccessListener(count ->
                tvTotalUsers.setText(String.valueOf(count)));
        firebaseHelper.getTotalCompanies().addOnSuccessListener(count ->
                tvTotalCompanies.setText(String.valueOf(count)));
    }
}


