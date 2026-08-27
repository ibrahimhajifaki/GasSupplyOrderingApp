package com.example.gasordering.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.models.CompanyOwner;
import java.util.List;

public class OwnerAdapter extends RecyclerView.Adapter<OwnerAdapter.ViewHolder> {

    public interface OnEditListener { void onEdit(CompanyOwner owner); }
    public interface OnDeleteListener { void onDelete(CompanyOwner owner); }

    private final List<CompanyOwner> owners;
    private final OnEditListener editListener;
    private final OnDeleteListener deleteListener;

    public OwnerAdapter(List<CompanyOwner> owners,
                        OnEditListener editListener,
                        OnDeleteListener deleteListener) {
        this.owners = owners;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_company, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CompanyOwner o = owners.get(position);
        holder.tvName.setText(o.getUserName());
        holder.tvAddress.setText("Company: " + o.getCompanyName() + "\n" + o.getUserEmail());

        holder.btnEdit.setVisibility(View.VISIBLE);
        holder.btnEdit.setOnClickListener(v -> editListener.onEdit(o));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(o));
    }

    @Override public int getItemCount() { return owners.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAddress;
        ImageButton btnEdit, btnDelete;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}



