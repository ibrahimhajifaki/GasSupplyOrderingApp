package com.example.gasordering.agent;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gasordering.R;
import com.example.gasordering.adapters.AgentOrderWithAcceptanceAdapter;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.Agent;
import com.example.gasordering.models.Order;
import com.example.gasordering.services.NotificationHelper;
import com.example.gasordering.session.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private TextView tvEmpty;
    private AgentOrderWithAcceptanceAdapter adapter;
    private Agent agent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Order History");
        }

        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty = findViewById(R.id.tvEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadAgentAndOrders();
    }

    private void loadAgentAndOrders() {
        firebaseHelper.getAgentByUserId(session.getUserId()).addOnSuccessListener(agentProfile -> {
            agent = agentProfile;
            if (agent == null) {
                Toast.makeText(this, "Agent not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            loadOrders();
        });
    }

    private void loadOrders() {
        if (agent == null) return;

        firebaseHelper.getOrdersByAgent(agent.getId()).addOnSuccessListener(orders -> {
            if (orders.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);

                adapter = new AgentOrderWithAcceptanceAdapter(
                        this, orders, this::handleOrderAcceptance);
                recyclerView.setAdapter(adapter);
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to load orders: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    /**
     * Handle agent's acceptance or rejection of delivery time
     */
    private void handleOrderAcceptance(Order order, boolean accepted, String reason) {
        if (accepted) {
            Toast.makeText(this, "Accepting delivery...", Toast.LENGTH_SHORT).show();

            firebaseHelper.updateOrderAcceptance(order.getId(), true, null)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "✅ Delivery time accepted! Order confirmed.", Toast.LENGTH_LONG).show();
                        notifyOwnerAboutAcceptance(order);
                        loadOrders();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to update order: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            Toast.makeText(this, "Rejecting delivery...", Toast.LENGTH_SHORT).show();

            // FIX: Get order with companyId first
            firebaseHelper.getOrderById(order.getId()).addOnSuccessListener(fullOrder -> {
                if (fullOrder == null) {
                    Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show();
                    return;
                }

                // FIX: Check if companyId exists
                String companyId = fullOrder.getCompanyId();
                if (companyId == null || companyId.isEmpty()) {
                    // Try to get companyId from database directly
                    firebaseHelper.databaseRef.child("orders").child(order.getId()).child("companyId")
                            .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                                    String cid = snapshot.getValue(String.class);
                                    if (cid != null && !cid.isEmpty()) {
                                        fullOrder.setCompanyId(cid);
                                        releaseStockAndReject(fullOrder, reason);
                                    } else {
                                        Toast.makeText(OrderHistoryActivity.this,
                                                "Error: Company ID not found", Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                                    Toast.makeText(OrderHistoryActivity.this,
                                            "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                    return;
                }

                releaseStockAndReject(fullOrder, reason);

            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Failed to get order: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        }
    }

    /**
     * Release stock and reject order, marking as reschedulable
     */
    private void releaseStockAndReject(Order order, String reason) {
        // Set order to REJECTED but mark as RESCHEDULABLE
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "REJECTED");
        updates.put("agentAccepted", false);
        updates.put("acceptedAt", getCurrentTimestamp());
        updates.put("rejectedReason", reason != null ? reason : "Agent unavailable");
        updates.put("reschedulable", true);  // Allow rescheduling
        // Remove rejectionCount - not tracking it
        updates.put("scheduledDate", null);
        updates.put("scheduledTime", null);

        firebaseHelper.databaseRef.child("orders").child(order.getId()).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    // Release stock
                    firebaseHelper.releaseReservedStock(order.getId())
                            .addOnSuccessListener(aVoid2 -> {
                                Toast.makeText(this, "❌ Delivery rejected. Stock restored. Owner can reschedule.", Toast.LENGTH_LONG).show();
                                notifyOwnerAboutRejection(order, reason);
                                loadOrders();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed to release stock: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                loadOrders();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to reject order: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Get current timestamp
     */
    private String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    /**
     * Notify owner that agent accepted delivery time
     */
    private void notifyOwnerAboutAcceptance(Order order) {
        firebaseHelper.getCompanyById(order.getCompanyId()).addOnSuccessListener(company -> {
            if (company != null) {
                firebaseHelper.getOwnerByUserId(session.getUserId()).addOnSuccessListener(owner -> {
                    if (owner != null) {
                        firebaseHelper.getUserById(owner.getUserId()).addOnSuccessListener(user -> {
                            if (user != null) {
                                NotificationHelper.notifyAgentAcceptedDelivery(
                                        OrderHistoryActivity.this,
                                        user,
                                        agent.getUserName(),
                                        order.getId(),
                                        agent.getShopName()
                                );
                            }
                        });
                    }
                });
            }
        });
    }

    /**
     * Notify owner that agent rejected delivery time
     */
    private void notifyOwnerAboutRejection(Order order, String reason) {
        firebaseHelper.getCompanyById(order.getCompanyId()).addOnSuccessListener(company -> {
            if (company != null) {
                firebaseHelper.getOwnerByUserId(session.getUserId()).addOnSuccessListener(owner -> {
                    if (owner != null) {
                        firebaseHelper.getUserById(owner.getUserId()).addOnSuccessListener(user -> {
                            if (user != null) {
                                NotificationHelper.notifyAgentRejectedDelivery(
                                        OrderHistoryActivity.this,
                                        user,
                                        agent.getUserName(),
                                        order.getId(),
                                        agent.getShopName(),
                                        reason
                                );
                            }
                        });
                    }
                });
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}