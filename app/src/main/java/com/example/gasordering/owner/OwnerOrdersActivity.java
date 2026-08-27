package com.example.gasordering.owner;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gasordering.R;
import com.example.gasordering.adapters.OwnerOrderAdapter;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.CompanyOwner;
import com.example.gasordering.models.Order;
import com.example.gasordering.models.OrderItem;
import com.example.gasordering.services.NotificationHelper;
import com.example.gasordering.session.SessionManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OwnerOrdersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private CompanyOwner companyOwner;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_orders);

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
            loadOrders();
        });
    }

    private void loadOrders() {
        firebaseHelper.getOrdersByCompany(companyOwner.getCompanyId())
                .addOnSuccessListener(orders -> {
                    if (orders.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                        recyclerView.setAdapter(new OwnerOrderAdapter(this, orders,
                                new OwnerOrderAdapter.OnStatusChangeListener() {
                                    @Override
                                    public void onChange(Order order, String newStatus) {
                                        handleOrderStatusChange(order, newStatus);
                                    }

                                    @Override
                                    public void onReschedule(Order order) {
                                        showConfirmOrderDialog(order);
                                    }
                                }
                        ));
                    }
                });
    }

    private void handleOrderStatusChange(Order order, String newStatus) {
        String currentStatus = order.getStatus();

        if ("PENDING".equals(currentStatus) && "CONFIRMED".equals(newStatus)) {
            showConfirmOrderDialog(order);
            return;
        }

        if ("CONFIRMED".equals(currentStatus) && "DISPATCHED".equals(newStatus)) {
            dispatchOrder(order);
            return;
        }

        if ("DISPATCHED".equals(currentStatus) && "DELIVERED".equals(newStatus)) {
            deliverOrder(order);
            return;
        }

        if ("CANCELLED".equals(newStatus)) {
            cancelOrder(order);
            return;
        }

        firebaseHelper.updateOrderStatus(order.getId(), newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Order " + newStatus, Toast.LENGTH_SHORT).show();
                    loadOrders();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showConfirmOrderDialog(Order order) {
        ConfirmOrderDialog dialog = ConfirmOrderDialog.newInstance(order,
                new ConfirmOrderDialog.OnConfirmListener() {
                    @Override
                    public void onConfirm(String orderId, String date, String time, String notes) {
                        confirmOrderWithDelivery(orderId, date, time, notes);
                    }

                    @Override
                    public void onCancel() {
                        Toast.makeText(OwnerOrdersActivity.this, "Order confirmation cancelled", Toast.LENGTH_SHORT).show();
                    }
                });
        dialog.show(getSupportFragmentManager(), "ConfirmOrderDialog");
    }

    private void confirmOrderWithDelivery(String orderId, String scheduledDate,
                                          String scheduledTime, String notes) {
        Toast.makeText(this, "Reserving stock...", Toast.LENGTH_SHORT).show();

        firebaseHelper.getOrderById(orderId).addOnSuccessListener(order -> {
            if (order == null) {
                Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show();
                return;
            }

            String companyId = order.getCompanyId();
            if (companyId == null || companyId.isEmpty()) {
                // Use owner's companyId as fallback
                if (companyOwner != null && companyOwner.getCompanyId() != null) {
                    order.setCompanyId(companyOwner.getCompanyId());
                    proceedWithReservation(order, scheduledDate, scheduledTime, notes);
                } else {
                    firebaseHelper.databaseRef.child("orders").child(orderId).child("companyId")
                            .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                                    String cid = snapshot.getValue(String.class);
                                    if (cid != null && !cid.isEmpty()) {
                                        order.setCompanyId(cid);
                                        proceedWithReservation(order, scheduledDate, scheduledTime, notes);
                                    } else {
                                        Toast.makeText(OwnerOrdersActivity.this,
                                                "Error: Company ID not found in order", Toast.LENGTH_LONG).show();
                                    }
                                }

                                @Override
                                public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                                    Toast.makeText(OwnerOrdersActivity.this,
                                            "Error getting company ID: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                }
                return;
            }

            proceedWithReservation(order, scheduledDate, scheduledTime, notes);

        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to get order: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void proceedWithReservation(Order order, String scheduledDate,
                                        String scheduledTime, String notes) {
        String orderId = order.getId();
        String companyId = order.getCompanyId();

        // Safety check
        if (companyId == null || companyId.isEmpty()) {
            if (companyOwner != null && companyOwner.getCompanyId() != null) {
                companyId = companyOwner.getCompanyId();
                order.setCompanyId(companyId);
            } else {
                Toast.makeText(this, "Error: Company ID is missing", Toast.LENGTH_LONG).show();
                return;
            }
        }

        // Make companyId effectively final for use in lambda
        final String finalCompanyId = companyId;

        firebaseHelper.getOrderItemsByOrder(orderId).addOnSuccessListener(items -> {
            if (items.isEmpty()) {
                Toast.makeText(this, "No items in this order", Toast.LENGTH_SHORT).show();
                return;
            }

            final int[] completed = {0};
            final int totalItems = items.size();
            final boolean[] hasError = {false};
            final StringBuilder errorMessage = new StringBuilder();

            for (OrderItem item : items) {
                String sizeId = item.getCylinderSizeId();
                if (sizeId == null || sizeId.isEmpty()) {
                    hasError[0] = true;
                    errorMessage.append("Missing size ID for item\n");
                    completed[0]++;
                    checkCompletionAndUpdate(completed[0], totalItems, hasError[0],
                            errorMessage.toString(), order, scheduledDate, scheduledTime, notes);
                    continue;
                }

                firebaseHelper.reserveStock(finalCompanyId, sizeId, item.getQuantity())
                        .addOnSuccessListener(aVoid -> {
                            Log.d("OwnerOrders", "Stock reserved for size: " + sizeId);
                            completed[0]++;
                            checkCompletionAndUpdate(completed[0], totalItems, hasError[0],
                                    errorMessage.toString(), order, scheduledDate, scheduledTime, notes);
                        })
                        .addOnFailureListener(e -> {
                            hasError[0] = true;
                            errorMessage.append("Failed for size: ").append(sizeId).append(" - ").append(e.getMessage()).append("\n");
                            completed[0]++;
                            Log.e("OwnerOrders", "Failed to reserve stock: " + e.getMessage());
                            checkCompletionAndUpdate(completed[0], totalItems, hasError[0],
                                    errorMessage.toString(), order, scheduledDate, scheduledTime, notes);
                        });
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to get order items: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void checkCompletionAndUpdate(int completed, int total, boolean hasError,
                                          String errorMsg, Order order, String scheduledDate,
                                          String scheduledTime, String notes) {
        if (completed >= total) {
            if (hasError) {
                Toast.makeText(this, "Stock reservation errors:\n" + errorMsg, Toast.LENGTH_LONG).show();
            } else {
                updateOrderWithDelivery(order, scheduledDate, scheduledTime, notes);
            }
        }
    }

    private void updateOrderWithDelivery(Order order, String scheduledDate,
                                         String scheduledTime, String notes) {
        firebaseHelper.confirmOrderWithDelivery(order.getId(), scheduledDate, scheduledTime, notes)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "✅ Order confirmed! Waiting for agent acceptance.", Toast.LENGTH_SHORT).show();

                    firebaseHelper.getAgentById(order.getAgentId()).addOnSuccessListener(agent -> {
                        if (agent != null) {
                            firebaseHelper.getUserById(agent.getUserId()).addOnSuccessListener(user -> {
                                if (user != null) {
                                    NotificationHelper.notifyDeliveryScheduled(
                                            OwnerOrdersActivity.this,
                                            user,
                                            order,
                                            order.getCompanyName(),
                                            scheduledDate,
                                            scheduledTime
                                    );
                                    Toast.makeText(this, "📧 Notification sent to agent", Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    });

                    loadOrders();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to confirm order: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void dispatchOrder(Order order) {
        firebaseHelper.updateOrderStatus(order.getId(), "DISPATCHED")
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "🚚 Order dispatched!", Toast.LENGTH_SHORT).show();

                    firebaseHelper.getAgentById(order.getAgentId()).addOnSuccessListener(agent -> {
                        if (agent != null) {
                            firebaseHelper.getUserById(agent.getUserId()).addOnSuccessListener(user -> {
                                if (user != null) {
                                    NotificationHelper.notifyOrderStatusUpdate(
                                            OwnerOrdersActivity.this,
                                            user,
                                            order.getId(),
                                            "DISPATCHED",
                                            order.getCompanyName()
                                    );
                                }
                            });
                        }
                    });

                    loadOrders();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to dispatch: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // ===================== DELIVER ORDER METHODS =====================

    private void deliverOrder(Order order) {
        Log.d("OwnerOrders", "deliverOrder called for order: " + order.getId());
        Log.d("OwnerOrders", "Order companyId from parameter: " + order.getCompanyId());
        Log.d("OwnerOrders", "Order totalAmount from parameter: " + order.getTotalAmount());

        // Always fetch fresh order data from database
        firebaseHelper.getOrderById(order.getId()).addOnSuccessListener(fullOrder -> {
            if (fullOrder == null) {
                Log.e("OwnerOrders", "Order not found in database: " + order.getId());
                Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show();
                return;
            }

            Log.d("OwnerOrders", "Full order from database - ID: " + fullOrder.getId() +
                    ", CompanyId: " + fullOrder.getCompanyId() +
                    ", Amount: " + fullOrder.getTotalAmount());

            String companyId = fullOrder.getCompanyId();

            // If companyId is null, use owner's companyId
            if (companyId == null || companyId.isEmpty()) {
                if (companyOwner != null && companyOwner.getCompanyId() != null) {
                    companyId = companyOwner.getCompanyId();
                    fullOrder.setCompanyId(companyId);
                    Log.d("OwnerOrders", "Using owner's companyId: " + companyId);
                }
            }

            completeDelivery(fullOrder);

        }).addOnFailureListener(e -> {
            Log.e("OwnerOrders", "Failed to get order: " + e.getMessage());
            Toast.makeText(this, "Failed to get order: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void completeDelivery(Order order) {
        String companyId = order.getCompanyId();
        double totalAmount = order.getTotalAmount();

        Log.d("OwnerOrders", "completeDelivery: CompanyId=" + companyId + ", Amount=" + totalAmount);

        // CRITICAL FIX: If companyId is still null, use the owner's companyId
        if (companyId == null || companyId.isEmpty()) {
            Log.e("OwnerOrders", "Company ID is null or empty in completeDelivery");

            // Try to get companyId from the owner's session
            if (companyOwner != null && companyOwner.getCompanyId() != null) {
                companyId = companyOwner.getCompanyId();
                order.setCompanyId(companyId);
                Log.d("OwnerOrders", "Using owner's companyId: " + companyId);
            } else {
                Toast.makeText(this, "Error: Company ID is missing", Toast.LENGTH_LONG).show();
                return;
            }
        }

        // FIX: Make a final copy of companyId for use in inner class
        final String finalCompanyId = companyId;

        if (totalAmount <= 0) {
            Log.w("OwnerOrders", "Total amount is 0, fetching from database...");
            firebaseHelper.databaseRef.child("orders").child(order.getId()).child("totalAmount")
                    .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                            Double amt = snapshot.getValue(Double.class);
                            if (amt != null && amt > 0) {
                                order.setTotalAmount(amt);
                            }
                            // Always try to deliver even if amount is 0
                            performDelivery(order, finalCompanyId);
                        }

                        @Override
                        public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                            performDelivery(order, finalCompanyId);
                        }
                    });
            return;
        }

        performDelivery(order, finalCompanyId);
    }

    private void performDelivery(Order order, String companyId) {
        double totalAmount = order.getTotalAmount();

        Log.d("OwnerOrders", "performDelivery: OrderId=" + order.getId() +
                ", CompanyId=" + companyId +
                ", Amount=" + totalAmount);

        // CRITICAL FIX: If companyId is null, fetch it directly from database
        if (companyId == null || companyId.isEmpty()) {
            Log.d("OwnerOrders", "CompanyId is null in performDelivery, fetching from database...");

            firebaseHelper.databaseRef.child("orders").child(order.getId()).child("companyId")
                    .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                            String cid = snapshot.getValue(String.class);
                            if (cid != null && !cid.isEmpty()) {
                                Log.d("OwnerOrders", "Retrieved companyId from database: " + cid);
                                proceedWithDelivery(order, cid);
                            } else {
                                // Last resort: use owner's companyId
                                if (companyOwner != null && companyOwner.getCompanyId() != null) {
                                    Log.d("OwnerOrders", "Using owner's companyId: " + companyOwner.getCompanyId());
                                    proceedWithDelivery(order, companyOwner.getCompanyId());
                                } else {
                                    Log.e("OwnerOrders", "Cannot determine companyId for order: " + order.getId());
                                    Toast.makeText(OwnerOrdersActivity.this,
                                            "Error: Company ID not found", Toast.LENGTH_LONG).show();
                                }
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                            Log.e("OwnerOrders", "Error fetching companyId: " + error.getMessage());
                            Toast.makeText(OwnerOrdersActivity.this,
                                    "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
            return;
        }

        proceedWithDelivery(order, companyId);
    }

    private void proceedWithDelivery(Order order, String companyId) {
        double totalAmount = order.getTotalAmount();

        if (totalAmount <= 0) {
            // Fetch total amount from database
            firebaseHelper.databaseRef.child("orders").child(order.getId()).child("totalAmount")
                    .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                            Double amt = snapshot.getValue(Double.class);
                            if (amt != null && amt > 0) {
                                order.setTotalAmount(amt);
                            }
                            executeDelivery(order, companyId);
                        }

                        @Override
                        public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                            executeDelivery(order, companyId);
                        }
                    });
            return;
        }

        executeDelivery(order, companyId);
    }

    private void executeDelivery(Order order, String companyId) {
        double totalAmount = order.getTotalAmount();

        Log.d("OwnerOrders", "executeDelivery: OrderId=" + order.getId() +
                ", CompanyId=" + companyId +
                ", Amount=" + totalAmount);

        order.setCompanyId(companyId);

        // Show progress
        Toast.makeText(this, "Delivering order...", Toast.LENGTH_SHORT).show();

        firebaseHelper.confirmSaleAndRevenue(order.getId(), totalAmount)
                .addOnSuccessListener(aVoid -> {
                    Log.d("OwnerOrders", "✅ Order delivered successfully!");
                    Toast.makeText(this, "✅ Order delivered! Revenue recorded.", Toast.LENGTH_SHORT).show();
                    loadOrders();
                })
                .addOnFailureListener(e -> {
                    Log.e("OwnerOrders", "Failed to deliver: " + e.getMessage());

                    // Fallback: Just update status to DELIVERED
                    firebaseHelper.updateOrderStatus(order.getId(), "DELIVERED")
                            .addOnSuccessListener(aVoid2 -> {
                                Toast.makeText(this, "✅ Order delivered! (Revenue recording failed)", Toast.LENGTH_SHORT).show();
                                loadOrders();
                            })
                            .addOnFailureListener(e2 -> {
                                Toast.makeText(this, "Failed to deliver: " + e2.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                });
    }

    // ===================== CANCEL ORDER METHODS =====================

    private void cancelOrder(Order order) {
        if ("AWAITING_ACCEPTANCE".equals(order.getStatus()) || "CONFIRMED".equals(order.getStatus())) {
            firebaseHelper.releaseReservedStock(order.getId())
                    .addOnSuccessListener(aVoid -> {
                        updateOrderStatusToCancelled(order);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to release stock: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            updateOrderStatusToCancelled(order);
        }
    }

    private void updateOrderStatusToCancelled(Order order) {
        firebaseHelper.updateOrderStatus(order.getId(), "CANCELLED")
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Order cancelled", Toast.LENGTH_SHORT).show();

                    firebaseHelper.getAgentById(order.getAgentId()).addOnSuccessListener(agent -> {
                        if (agent != null) {
                            firebaseHelper.getUserById(agent.getUserId()).addOnSuccessListener(user -> {
                                if (user != null) {
                                    NotificationHelper.notifyOrderStatusUpdate(
                                            OwnerOrdersActivity.this,
                                            user,
                                            order.getId(),
                                            "CANCELLED",
                                            order.getCompanyName() != null ? order.getCompanyName() : "Company"
                                    );
                                }
                            });
                        }
                    });

                    loadOrders();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to cancel: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // ===================== RESCHEDULE METHODS =====================

    public void rescheduleOrder(String orderId, String scheduledDate,
                                String scheduledTime, String notes) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "AWAITING_ACCEPTANCE");
        updates.put("scheduledDate", scheduledDate);
        updates.put("scheduledTime", scheduledTime);
        updates.put("deliveryNotes", notes);
        updates.put("agentAccepted", null);
        updates.put("reschedulable", false);
        updates.put("rejectedReason", null);

        firebaseHelper.databaseRef.child("orders").child(orderId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "✅ Order rescheduled! Waiting for agent acceptance.", Toast.LENGTH_SHORT).show();

                    firebaseHelper.getOrderById(orderId).addOnSuccessListener(order -> {
                        if (order != null) {
                            firebaseHelper.getAgentById(order.getAgentId()).addOnSuccessListener(agent -> {
                                if (agent != null) {
                                    firebaseHelper.getUserById(agent.getUserId()).addOnSuccessListener(user -> {
                                        if (user != null) {
                                            NotificationHelper.notifyDeliveryScheduled(
                                                    OwnerOrdersActivity.this,
                                                    user,
                                                    order,
                                                    order.getCompanyName() != null ? order.getCompanyName() : "Company",
                                                    scheduledDate,
                                                    scheduledTime
                                            );
                                            Toast.makeText(this, "📧 Notification sent to agent", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                }
                            });
                        }
                    });

                    loadOrders();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to reschedule: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}


