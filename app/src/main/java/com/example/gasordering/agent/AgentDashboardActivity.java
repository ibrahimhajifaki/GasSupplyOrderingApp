package com.example.gasordering.agent;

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
import com.example.gasordering.models.Agent;
import com.example.gasordering.session.SessionManager;
import com.google.android.material.button.MaterialButton;

public class AgentDashboardActivity extends AppCompatActivity {

    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private Agent agent;
    private TextView tvWelcome, tvUserRole, tvTotalOrders, tvApprovedCompanies;
    private CardView cardCompanies, cardPlaceOrder, cardOrders, cardMap, cardChangePassword;
    private MaterialButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agent_dashboard);

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvUserRole = findViewById(R.id.tvUserRole);
        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        tvApprovedCompanies = findViewById(R.id.tvApprovedCompanies);
        cardCompanies = findViewById(R.id.cardCompanies);
        cardPlaceOrder = findViewById(R.id.cardPlaceOrder);
        cardOrders = findViewById(R.id.cardOrders);
        cardMap = findViewById(R.id.cardMap);
        cardChangePassword = findViewById(R.id.cardChangePassword);
        btnLogout = findViewById(R.id.btnLogout);

        firebaseHelper.getAgentByUserId(session.getUserId()).addOnSuccessListener(agentProfile -> {
            agent = agentProfile;
            if (agent != null) {
                tvWelcome.setText("Welcome, " + session.getUserName() + "!");
                tvUserRole.setText("🛒 Agent");
            }
        });

        cardCompanies.setOnClickListener(v ->
                startActivity(new Intent(this, MyCompaniesActivity.class)));
        cardPlaceOrder.setOnClickListener(v ->
                startActivity(new Intent(this, PlaceOrderActivity.class)));
        cardOrders.setOnClickListener(v ->
                startActivity(new Intent(this, OrderHistoryActivity.class)));
        cardMap.setOnClickListener(v ->
                startActivity(new Intent(this, AgentMapActivity.class)));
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
        if (agent != null) {
            firebaseHelper.getOrderCountByAgent(agent.getId())
                    .addOnSuccessListener(count -> tvTotalOrders.setText(String.valueOf(count)));
            firebaseHelper.getApprovedCompanyCountForAgent(agent.getId())
                    .addOnSuccessListener(count -> tvApprovedCompanies.setText(String.valueOf(count)));
        }
    }
}



