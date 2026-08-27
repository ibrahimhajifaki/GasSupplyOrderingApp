package com.example.gasordering.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.models.AgentCompany;
import java.util.List;

public class AgentCompanyAdapter extends RecyclerView.Adapter<AgentCompanyAdapter.ViewHolder> {

    private final List<AgentCompany> applications;

    public AgentCompanyAdapter(List<AgentCompany> applications) {
        this.applications = applications;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_agent_company, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AgentCompany ac = applications.get(position);
        holder.tvCompanyName.setText(ac.getCompanyName());
        holder.tvAppliedAt.setText("Applied: " + ac.getAppliedAt());
        holder.tvStatus.setText(ac.getStatus());

        switch (ac.getStatus()) {
            case "APPROVED":
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_approved);
                break;
            case "REJECTED":
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rejected);
                break;
            default:
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
        }
    }

    @Override public int getItemCount() { return applications.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCompanyName, tvAppliedAt, tvStatus;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCompanyName = itemView.findViewById(R.id.tvCompanyName);
            tvAppliedAt = itemView.findViewById(R.id.tvAppliedAt);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}


