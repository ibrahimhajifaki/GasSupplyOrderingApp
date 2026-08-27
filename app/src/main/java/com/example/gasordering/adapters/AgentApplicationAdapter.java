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
import com.example.gasordering.models.AgentCompany;
import com.example.gasordering.owner.AgentLocationActivity;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class AgentApplicationAdapter
        extends RecyclerView.Adapter<AgentApplicationAdapter.ViewHolder> {

    public interface OnActionListener {
        void onAction(AgentCompany application, String action);
    }

    private final Context context;
    private final List<AgentCompany> applications;
    private final OnActionListener listener;

    public AgentApplicationAdapter(Context context,
                                   List<AgentCompany> applications,
                                   OnActionListener listener) {
        this.context      = context;
        this.applications = applications;
        this.listener     = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_agent_application, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        AgentCompany ac = applications.get(position);

        h.tvAgentName.setText(ac.getAgentName());
        h.tvShopName.setText("🏪 " + ac.getShopName());
        h.tvPhone.setText("📞 " + ac.getPhone());
        h.tvAppliedAt.setText("Applied: " + ac.getAppliedAt());
        h.tvStatus.setText(ac.getStatus());

        switch (ac.getStatus()) {
            case "APPROVED":
                h.tvStatus.setBackgroundResource(R.drawable.bg_status_approved);
                break;
            case "REJECTED":
                h.tvStatus.setBackgroundResource(R.drawable.bg_status_rejected);
                break;
            default:
                h.tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
        }

        h.btnViewLocation.setOnClickListener(v -> {
            if (ac.getLatitude() == 0 && ac.getLongitude() == 0) {
                Toast.makeText(context,
                        "This agent has no location set.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(context, AgentLocationActivity.class);
            intent.putExtra(AgentLocationActivity.EXTRA_LAT,        ac.getLatitude());
            intent.putExtra(AgentLocationActivity.EXTRA_LNG,        ac.getLongitude());
            intent.putExtra(AgentLocationActivity.EXTRA_SHOP_NAME,  ac.getShopName());
            intent.putExtra(AgentLocationActivity.EXTRA_AGENT_NAME, ac.getAgentName());
            intent.putExtra(AgentLocationActivity.EXTRA_PHONE,      ac.getPhone());
            intent.putExtra(AgentLocationActivity.EXTRA_STATUS,     ac.getStatus());
            context.startActivity(intent);
        });

        if (ac.getStatus().equals("PENDING")) {
            h.layoutActions.setVisibility(View.VISIBLE);
            h.btnApprove.setOnClickListener(v ->
                    listener.onAction(ac, "APPROVED"));
            h.btnReject.setOnClickListener(v ->
                    listener.onAction(ac, "REJECTED"));
        } else {
            h.layoutActions.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() { return applications.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAgentName, tvShopName, tvPhone, tvAppliedAt, tvStatus;
        LinearLayout layoutActions;
        MaterialButton btnApprove, btnReject, btnViewLocation;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAgentName      = itemView.findViewById(R.id.tvAgentName);
            tvShopName       = itemView.findViewById(R.id.tvShopName);
            tvPhone          = itemView.findViewById(R.id.tvPhone);
            tvAppliedAt      = itemView.findViewById(R.id.tvAppliedAt);
            tvStatus         = itemView.findViewById(R.id.tvStatus);
            layoutActions    = itemView.findViewById(R.id.layoutActions);
            btnApprove       = itemView.findViewById(R.id.btnApprove);
            btnReject        = itemView.findViewById(R.id.btnReject);
            btnViewLocation  = itemView.findViewById(R.id.btnViewLocation);
        }
    }
}





