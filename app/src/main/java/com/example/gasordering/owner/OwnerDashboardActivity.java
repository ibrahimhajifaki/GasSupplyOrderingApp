package com.example.gasordering.owner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import com.example.gasordering.R;
import com.example.gasordering.auth.ChangePasswordActivity;
import com.example.gasordering.auth.LoginActivity;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.CompanyOwner;
import com.example.gasordering.session.SessionManager;
import com.google.android.material.button.MaterialButton;

public class OwnerDashboardActivity extends AppCompatActivity {

    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private CompanyOwner companyOwner;

    // Welcome & Role
    private TextView tvWelcome, tvUserRole, tvCompanyName;

    // Stats
    private TextView tvTotalOrders, tvPendingApplications;

    // Quick Actions
    private CardView cardApplications, cardOrders, cardInventory, cardCylinderSizes, cardMap, cardChangePassword;

    // Logout
    private MaterialButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_dashboard);

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Initialize views
        tvWelcome = findViewById(R.id.tvWelcome);
        tvUserRole = findViewById(R.id.tvUserRole);
        tvCompanyName = findViewById(R.id.tvCompanyName);

        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        tvPendingApplications = findViewById(R.id.tvPendingApplications);

        cardApplications = findViewById(R.id.cardApplications);
        cardOrders = findViewById(R.id.cardOrders);
        cardInventory = findViewById(R.id.cardInventory);
        cardCylinderSizes = findViewById(R.id.cardCylinderSizes);
        cardMap = findViewById(R.id.cardMap);
        cardChangePassword = findViewById(R.id.cardChangePassword);

        btnLogout = findViewById(R.id.btnLogout);

        // Load owner data
        loadOwnerData();

        // Set click listeners
        cardApplications.setOnClickListener(v ->
                startActivity(new Intent(this, AgentApplicationsActivity.class)));

        cardOrders.setOnClickListener(v ->
                startActivity(new Intent(this, OwnerOrdersActivity.class)));

        cardInventory.setOnClickListener(v ->
                startActivity(new Intent(this, OwnerInventoryActivity.class)));

        cardCylinderSizes.setOnClickListener(v ->
                startActivity(new Intent(this, ManageCylinderSizesActivity.class)));

        cardMap.setOnClickListener(v ->
                startActivity(new Intent(this, OwnerMapActivity.class)));

        cardChangePassword.setOnClickListener(v ->
                startActivity(new Intent(this, ChangePasswordActivity.class)));

        btnLogout.setOnClickListener(v -> {
            session.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void loadOwnerData() {
        firebaseHelper.getOwnerByUserId(session.getUserId()).addOnSuccessListener(owner -> {
            companyOwner = owner;
            if (companyOwner == null) {
                Toast.makeText(this, "No company assigned to this account yet.", Toast.LENGTH_LONG).show();
                return;
            }

            // Display owner info
            tvWelcome.setText("Welcome, " + session.getUserName() + "!");
            tvUserRole.setText("👔 Company Owner");
            tvCompanyName.setText("🏢 " + companyOwner.getCompanyName());

            // Load stats
            loadStats();

        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to load owner data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void loadStats() {
        if (companyOwner == null) return;

        String companyId = companyOwner.getCompanyId();

        // Load total orders
        firebaseHelper.getOrderCountByCompany(companyId)
                .addOnSuccessListener(count -> {
                    tvTotalOrders.setText(String.valueOf(count));
                })
                .addOnFailureListener(e -> {
                    tvTotalOrders.setText("0");
                });

        // Load pending applications
        firebaseHelper.getPendingApplicationsCountForCompany(companyId)
                .addOnSuccessListener(count -> {
                    tvPendingApplications.setText(String.valueOf(count));
                })
                .addOnFailureListener(e -> {
                    tvPendingApplications.setText("0");
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (companyOwner != null) {
            loadStats();
        }
    }
}


