package com.example.gasordering.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.agent.OrderAcceptanceDialog;
import com.example.gasordering.models.Order;
import java.util.List;

public class AgentOrderWithAcceptanceAdapter extends RecyclerView.Adapter<AgentOrderWithAcceptanceAdapter.ViewHolder> {

    private Context context;
    private List<Order> orders;
    private OnAcceptanceListener listener;

    public interface OnAcceptanceListener {
        void onAcceptance(Order order, boolean accepted, String reason);
    }

    public AgentOrderWithAcceptanceAdapter(Context context, List<Order> orders, OnAcceptanceListener listener) {
        this.context = context;
        this.orders = orders;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_order_agent_accept, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);

        String orderId = order.getId().substring(0, Math.min(8, order.getId().length()));
        holder.tvOrderId.setText("Order #" + orderId);
        holder.tvCompany.setText("Company: " + order.getCompanyName());
        holder.tvDate.setText(order.getCreatedAt());
        holder.tvStatus.setText(order.getStatus());

        // Set status color
        setStatusColor(holder.tvStatus, order.getStatus());

        // Show acceptance buttons only for AWAITING_ACCEPTANCE orders
        if (order.isAwaitingAcceptance()) {
            holder.layoutAcceptance.setVisibility(View.VISIBLE);

            // Show delivery info
            String deliveryInfo = "📅 " + order.getScheduledDate() + " at " + order.getScheduledTime();
            holder.tvDeliveryInfo.setText(deliveryInfo);
            holder.tvDeliveryInfo.setVisibility(View.VISIBLE);

            holder.btnAccept.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAcceptance(order, true, null);
                }
            });

            holder.btnReject.setOnClickListener(v -> {
                // Show dialog to enter reason
                OrderAcceptanceDialog dialog = OrderAcceptanceDialog.newInstance(order,
                        new OrderAcceptanceDialog.OnAcceptanceListener() {
                            @Override
                            public void onAccept(Order order) {
                                // This is for accept, handled above
                            }

                            @Override
                            public void onReject(Order order, String reason) {
                                if (listener != null) {
                                    listener.onAcceptance(order, false, reason);
                                }
                            }
                        });
                if (context instanceof AppCompatActivity) {
                    dialog.show(((AppCompatActivity) context).getSupportFragmentManager(), "OrderAcceptanceDialog");
                }
            });
        } else {
            holder.layoutAcceptance.setVisibility(View.GONE);
            holder.tvDeliveryInfo.setVisibility(View.GONE);
        }
    }

    private void setStatusColor(TextView tvStatus, String status) {
        int color;
        switch (status) {
            case "CONFIRMED": color = R.color.status_confirmed; break;
            case "DISPATCHED": color = R.color.status_dispatched; break;
            case "DELIVERED": color = R.color.status_delivered; break;
            case "CANCELLED": color = R.color.status_cancelled; break;
            case "REJECTED": color = R.color.status_rejected; break;
            case "AWAITING_ACCEPTANCE": color = R.color.status_pending; break;
            default: color = R.color.status_pending;
        }
        tvStatus.setBackgroundColor(context.getResources().getColor(color));
    }

    @Override
    public int getItemCount() {
        return orders != null ? orders.size() : 0;
    }

    public void updateData(List<Order> newOrders) {
        this.orders = newOrders;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvCompany, tvDate, tvStatus, tvDeliveryInfo;
        LinearLayout layoutAcceptance;
        Button btnAccept, btnReject;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvCompany = itemView.findViewById(R.id.tvCompany);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDeliveryInfo = itemView.findViewById(R.id.tvDeliveryInfo);
            layoutAcceptance = itemView.findViewById(R.id.layoutAcceptance);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}


