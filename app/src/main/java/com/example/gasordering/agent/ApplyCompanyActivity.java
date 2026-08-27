package com.example.gasordering.agent;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.gasordering.R;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.Agent;
import com.example.gasordering.models.AgentCompany;
import com.example.gasordering.models.Company;
import com.example.gasordering.session.SessionManager;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class ApplyCompanyActivity extends AppCompatActivity {

    private Spinner spinnerCompany;
    private MaterialButton btnApply;
    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private Agent agent;
    private List<Company> availableCompanies = new ArrayList<>();
    private List<String> displayNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apply_company);

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        spinnerCompany = findViewById(R.id.spinnerCompany);
        btnApply = findViewById(R.id.btnApply);

        firebaseHelper.getAgentByUserId(session.getUserId()).addOnSuccessListener(agentProfile -> {
            agent = agentProfile;
            if (agent != null) {
                loadAvailableCompanies();
            }
        });

        btnApply.setOnClickListener(v -> apply());
    }

    private void loadAvailableCompanies() {
        firebaseHelper.getAllCompanies().addOnSuccessListener(all -> {
            firebaseHelper.getAgentApplicationsByAgent(agent.getId())
                    .addOnSuccessListener(applications -> {
                        availableCompanies.clear();
                        displayNames.clear();

                        // Add placeholder first
                        displayNames.add("-- Select Company --");

                        for (Company company : all) {
                            boolean alreadyApplied = false;
                            for (AgentCompany ac : applications) {
                                if (ac.getCompanyId() != null && ac.getCompanyId().equals(company.getId())) {
                                    alreadyApplied = true;
                                    break;
                                }
                            }
                            if (!alreadyApplied) {
                                availableCompanies.add(company);
                                displayNames.add(company.getName());
                            }
                        }

                        if (availableCompanies.isEmpty()) {
                            btnApply.setEnabled(false);
                            btnApply.setText("Already applied to all companies");
                            spinnerCompany.setVisibility(View.GONE);
                            return;
                        }

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                this, android.R.layout.simple_spinner_item, displayNames);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerCompany.setAdapter(adapter);
                        spinnerCompany.setSelection(0);
                    });
        });
    }

    private void apply() {
        if (availableCompanies.isEmpty() || agent == null) {
            Toast.makeText(this, "No companies available", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPosition = spinnerCompany.getSelectedItemPosition();

        if (selectedPosition == 0) {
            Toast.makeText(this, "Please select a company", Toast.LENGTH_SHORT).show();
            return;
        }

        Company selected = availableCompanies.get(selectedPosition - 1);

        firebaseHelper.applyAgentToCompany(agent.getId(), selected.getId())
                .addOnSuccessListener(result -> {
                    Toast.makeText(this, "✅ Applied to " + selected.getName() + "!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to apply: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}


