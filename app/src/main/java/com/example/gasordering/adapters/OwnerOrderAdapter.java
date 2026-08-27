package com.example.gasordering.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.Agent;
import com.example.gasordering.models.Order;
import com.example.gasordering.models.OrderItem;
import com.example.gasordering.owner.AgentLocationActivity;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class OwnerOrderAdapter
        extends RecyclerView.Adapter<OwnerOrderAdapter.ViewHolder> {

    public interface OnStatusChangeListener {
        void onChange(Order order, String newStatus);
        void onReschedule(Order order);  // NEW: For rescheduling
    }

    private final Context context;
    private final List<Order> orders;
    private final OnStatusChangeListener listener;
    private final FirebaseHelper firebaseHelper;

    public OwnerOrderAdapter(Context context,
                             List<Order> orders,
                             OnStatusChangeListener listener) {
        this.context  = context;
        this.orders   = orders;
        this.listener = listener;
        this.firebaseHelper = FirebaseHelper.getInstance();
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Order order = orders.get(position);

        String orderId = order.getId().substring(0, Math.min(8, order.getId().length()));
        h.tvOrderId.setText("Order #" + orderId);
        h.tvCompanyOrAgent.setText(
                "🏪 " + (order.getShopName() != null ? order.getShopName() : "Unknown Shop") +
                        "  |  " + (order.getAgentName() != null ? order.getAgentName() : "Unknown Agent"));
        h.tvDate.setText(order.getCreatedAt() != null ? order.getCreatedAt() : "");
        h.tvStatus.setText(order.getStatus());
        setStatusColor(h.tvStatus, order.getStatus());

        // Load order items
        firebaseHelper.getOrderItemsByOrder(order.getId()).addOnSuccessListener(items -> {
            StringBuilder sb = new StringBuilder("📦 ");
            for (int i = 0; i < items.size(); i++) {
                OrderItem item = items.get(i);
                sb.append(item.getSizeKg()).append("kg × ").append(item.getQuantity());
                if (i < items.size() - 1) sb.append("   ");
            }
            h.tvItems.setText(sb.toString());
        });

        // Show delivery info for AWAITING_ACCEPTANCE orders
        if (order.isAwaitingAcceptance() && order.getScheduledDate() != null) {
            h.tvDeliveryInfo.setVisibility(View.VISIBLE);
            h.tvDeliveryInfo.setText("📅 " + order.getScheduledDate() + " at " +
                    (order.getScheduledTime() != null ? order.getScheduledTime() : "TBD"));
        } else {
            h.tvDeliveryInfo.setVisibility(View.GONE);
        }

        // Show rejection info for REJECTED orders
        if (order.isRejected() && order.getRejectedReason() != null) {
            h.tvRejectionInfo.setVisibility(View.VISIBLE);
            h.tvRejectionInfo.setText("❌ Rejected: " + order.getRejectedReason());
        } else {
            h.tvRejectionInfo.setVisibility(View.GONE);
        }

        // View Agent Location button
        h.btnViewAgentLocation.setVisibility(View.VISIBLE);
        h.btnViewAgentLocation.setOnClickListener(v -> {
            firebaseHelper.getAgentById(order.getAgentId()).addOnSuccessListener(agent -> {
                if (agent == null || (agent.getLatitude() == 0 && agent.getLongitude() == 0)) {
                    Toast.makeText(context,
                            "No location available for this agent.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent intent = new Intent(context, AgentLocationActivity.class);
                intent.putExtra(AgentLocationActivity.EXTRA_LAT, agent.getLatitude());
                intent.putExtra(AgentLocationActivity.EXTRA_LNG, agent.getLongitude());
                intent.putExtra(AgentLocationActivity.EXTRA_SHOP_NAME, agent.getShopName());
                intent.putExtra(AgentLocationActivity.EXTRA_AGENT_NAME, agent.getUserName());
                intent.putExtra(AgentLocationActivity.EXTRA_PHONE, agent.getPhone());
                context.startActivity(intent);
            });
        });

        // Handle action buttons visibility
        String status = order.getStatus();

        if (status.equals("DELIVERED") || status.equals("CANCELLED")) {
            h.layoutOwnerActions.setVisibility(View.GONE);
            return;
        }

        h.layoutOwnerActions.setVisibility(View.VISIBLE);

        // Show/hide buttons based on status
        // Confirm button: visible for PENDING orders only
        h.btnConfirm.setVisibility(status.equals("PENDING") ? View.VISIBLE : View.GONE);

        // Dispatch button: visible for CONFIRMED orders only
        h.btnDispatch.setVisibility(status.equals("CONFIRMED") ? View.VISIBLE : View.GONE);

        // Deliver button: visible for DISPATCHED orders only
        h.btnDeliver.setVisibility(status.equals("DISPATCHED") ? View.VISIBLE : View.GONE);

        // Reschedule button: visible for REJECTED orders that are reschedulable
        if (status.equals("REJECTED") && order.isReschedulable()) {
            h.btnReschedule.setVisibility(View.VISIBLE);
            h.btnReschedule.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onReschedule(order);
                }
            });
        } else {
            h.btnReschedule.setVisibility(View.GONE);
        }

        // Cancel button: visible for non-delivered, non-cancelled orders
        h.btnCancel.setVisibility(View.VISIBLE);

        // Set click listeners
        h.btnConfirm.setOnClickListener(v ->
                listener.onChange(order, "CONFIRMED"));
        h.btnDispatch.setOnClickListener(v ->
                listener.onChange(order, "DISPATCHED"));
        h.btnDeliver.setOnClickListener(v ->
                listener.onChange(order, "DELIVERED"));
        h.btnCancel.setOnClickListener(v ->
                listener.onChange(order, "CANCELLED"));
    }

    private void setStatusColor(TextView tv, String status) {
        int color;
        switch (status) {
            case "CONFIRMED":  color = R.color.status_confirmed;  break;
            case "DISPATCHED": color = R.color.status_dispatched; break;
            case "DELIVERED":  color = R.color.status_delivered;  break;
            case "CANCELLED":  color = R.color.status_cancelled;  break;
            case "REJECTED":   color = R.color.status_rejected;   break;
            case "AWAITING_ACCEPTANCE": color = R.color.status_pending; break;
            default:           color = R.color.status_pending;
        }
        tv.setBackgroundColor(tv.getContext().getResources().getColor(color));
    }

    @Override public int getItemCount() { return orders.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvCompanyOrAgent, tvDate, tvStatus, tvItems;
        TextView tvDeliveryInfo, tvRejectionInfo;
        LinearLayout layoutOwnerActions, layoutAcceptance;
        MaterialButton btnConfirm, btnDispatch, btnDeliver, btnReschedule, btnCancel;
        MaterialButton btnAccept, btnReject;
        MaterialButton btnViewAgentLocation;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId            = itemView.findViewById(R.id.tvOrderId);
            tvCompanyOrAgent     = itemView.findViewById(R.id.tvCompanyOrAgent);
            tvDate               = itemView.findViewById(R.id.tvDate);
            tvStatus             = itemView.findViewById(R.id.tvStatus);
            tvItems              = itemView.findViewById(R.id.tvItems);
            tvDeliveryInfo       = itemView.findViewById(R.id.tvDeliveryInfo);
            tvRejectionInfo      = itemView.findViewById(R.id.tvRejectionInfo);
            layoutOwnerActions   = itemView.findViewById(R.id.layoutOwnerActions);
            layoutAcceptance     = itemView.findViewById(R.id.layoutAcceptance);
            btnConfirm           = itemView.findViewById(R.id.btnConfirm);
            btnDispatch          = itemView.findViewById(R.id.btnDispatch);
            btnDeliver           = itemView.findViewById(R.id.btnDeliver);
            btnReschedule        = itemView.findViewById(R.id.btnReschedule);
            btnCancel            = itemView.findViewById(R.id.btnCancel);
            btnAccept            = itemView.findViewById(R.id.btnAccept);
            btnReject            = itemView.findViewById(R.id.btnReject);
            btnViewAgentLocation = itemView.findViewById(R.id.btnViewAgentLocation);
        }
    }
}


