package com.example.gasordering.agent;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.adapters.AgentCompanyAdapter;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.Agent;
import com.example.gasordering.models.AgentCompany;
import com.example.gasordering.session.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MyCompaniesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private Agent agent;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_companies);

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty = findViewById(R.id.tvEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        firebaseHelper.getAgentByUserId(session.getUserId()).addOnSuccessListener(agentProfile -> {
            agent = agentProfile;
            if (agent != null) {
                loadCompanies();
            }
        });

        FloatingActionButton fab = findViewById(R.id.fabApply);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, ApplyCompanyActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (agent != null) {
            loadCompanies();
        }
    }

    private void loadCompanies() {
        firebaseHelper.getAgentApplicationsByAgent(agent.getId())
                .addOnSuccessListener(applications -> {
                    if (applications.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                        recyclerView.setAdapter(new AgentCompanyAdapter(applications));
                    }
                });
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; }
}


