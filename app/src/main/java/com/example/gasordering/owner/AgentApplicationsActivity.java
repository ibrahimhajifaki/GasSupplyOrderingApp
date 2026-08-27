package com.example.gasordering.owner;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.adapters.AgentApplicationAdapter;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.AgentCompany;
import com.example.gasordering.models.CompanyOwner;
import com.example.gasordering.models.User;
import com.example.gasordering.services.NotificationHelper;
import com.example.gasordering.session.SessionManager;
import java.util.List;

public class AgentApplicationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private CompanyOwner companyOwner;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agent_applications);

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty = findViewById(R.id.tvEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        firebaseHelper.getOwnerByUserId(session.getUserId()).addOnSuccessListener(owner -> {
            companyOwner = owner;
            if (companyOwner == null) {
                Toast.makeText(this, "No company assigned", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            loadApplications();
        });
    }

    private void loadApplications() {
        firebaseHelper.getAgentApplicationsByCompany(companyOwner.getCompanyId())
                .addOnSuccessListener(applications -> {
                    if (applications.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                        recyclerView.setAdapter(new AgentApplicationAdapter(this, applications,
                                (application, action) -> {
                                    // First, get agent details for email notification
                                    firebaseHelper.getAgentById(application.getAgentId())
                                            .addOnSuccessListener(agent -> {
                                                if (agent != null && agent.getUserId() != null) {
                                                    // Get user details for email
                                                    firebaseHelper.getUserById(agent.getUserId())
                                                            .addOnSuccessListener(user -> {
                                                                if (user != null) {
                                                                    // Send email based on action using NotificationHelper
                                                                    if (action.equals("APPROVED")) {
                                                                        NotificationHelper.notifyApplicationApproved(
                                                                                AgentApplicationsActivity.this,
                                                                                user,
                                                                                application.getCompanyName(),
                                                                                application.getShopName()
                                                                        );
                                                                        Toast.makeText(AgentApplicationsActivity.this,
                                                                                "Approval email sent to " + user.getEmail(),
                                                                                Toast.LENGTH_SHORT).show();
                                                                    } else if (action.equals("REJECTED")) {
                                                                        NotificationHelper.notifyApplicationRejected(
                                                                                AgentApplicationsActivity.this,
                                                                                user,
                                                                                application.getCompanyName(),
                                                                                application.getShopName()
                                                                        );
                                                                        Toast.makeText(AgentApplicationsActivity.this,
                                                                                "Rejection email sent to " + user.getEmail(),
                                                                                Toast.LENGTH_SHORT).show();
                                                                    }
                                                                } else {
                                                                    Toast.makeText(AgentApplicationsActivity.this,
                                                                            "User details not found",
                                                                            Toast.LENGTH_SHORT).show();
                                                                }
                                                            })
                                                            .addOnFailureListener(e -> {
                                                                Toast.makeText(AgentApplicationsActivity.this,
                                                                        "Failed to get user details: " + e.getMessage(),
                                                                        Toast.LENGTH_SHORT).show();
                                                            });
                                                } else {
                                                    Toast.makeText(AgentApplicationsActivity.this,
                                                            "Agent details not found",
                                                            Toast.LENGTH_SHORT).show();
                                                }
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(AgentApplicationsActivity.this,
                                                        "Failed to get agent details: " + e.getMessage(),
                                                        Toast.LENGTH_SHORT).show();
                                            });

                                    // Update status in database
                                    firebaseHelper.updateAgentCompanyStatus(application.getId(), action)
                                            .addOnSuccessListener(aVoid -> {
                                                Toast.makeText(AgentApplicationsActivity.this,
                                                        action.equals("APPROVED") ?
                                                                "Agent approved! Notification sent." :
                                                                "Agent rejected. Notification sent.",
                                                        Toast.LENGTH_SHORT).show();
                                                loadApplications();
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(AgentApplicationsActivity.this,
                                                        "Failed to update status: " + e.getMessage(),
                                                        Toast.LENGTH_SHORT).show();
                                            });
                                }
                        ));
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this,
                            "Failed to load applications: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}


