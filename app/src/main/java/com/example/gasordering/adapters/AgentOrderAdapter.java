package com.example.gasordering.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.Order;
import com.example.gasordering.models.OrderItem;
import java.util.List;

public class AgentOrderAdapter extends RecyclerView.Adapter<AgentOrderAdapter.ViewHolder> {

    private final List<Order> orders;
    private final FirebaseHelper firebaseHelper;

    public AgentOrderAdapter(FirebaseHelper firebaseHelper, List<Order> orders) {
        this.firebaseHelper = firebaseHelper;
        this.orders = orders;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.tvOrderId.setText("Order #" + order.getId().substring(0, Math.min(8, order.getId().length())));
        holder.tvCompanyOrAgent.setText("Company: " + order.getCompanyName());
        holder.tvDate.setText(order.getCreatedAt());
        holder.tvStatus.setText(order.getStatus());

        int color;
        switch (order.getStatus()) {
            case "CONFIRMED": color = R.color.status_confirmed; break;
            case "DISPATCHED": color = R.color.status_dispatched; break;
            case "DELIVERED": color = R.color.status_delivered; break;
            case "CANCELLED": color = R.color.status_cancelled; break;
            default: color = R.color.status_pending;
        }
        holder.tvStatus.setBackgroundColor(
                holder.tvStatus.getContext().getResources().getColor(color));

        firebaseHelper.getOrderItemsByOrder(order.getId()).addOnSuccessListener(items -> {
            StringBuilder sb = new StringBuilder("Items: ");
            for (OrderItem item : items) {
                sb.append(item.getSizeKg()).append("kg x").append(item.getQuantity()).append("  ");
            }
            holder.tvItems.setText(sb.toString().trim());
        });

        holder.layoutOwnerActions.setVisibility(View.GONE);
    }

    @Override public int getItemCount() { return orders.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvCompanyOrAgent, tvDate, tvStatus, tvItems;
        LinearLayout layoutOwnerActions;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvCompanyOrAgent = itemView.findViewById(R.id.tvCompanyOrAgent);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvItems = itemView.findViewById(R.id.tvItems);
            layoutOwnerActions = itemView.findViewById(R.id.layoutOwnerActions);
        }
    }
}


