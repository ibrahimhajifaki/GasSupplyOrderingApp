package com.example.gasordering.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.models.Company;
import java.util.List;

public class CompanyAdapter extends RecyclerView.Adapter<CompanyAdapter.ViewHolder> {

    public interface OnEditListener { void onEdit(Company company); }
    public interface OnDeleteListener { void onDelete(Company company); }

    private final List<Company> companies;
    private final OnEditListener editListener;
    private final OnDeleteListener deleteListener;

    public CompanyAdapter(List<Company> companies,
                          OnEditListener editListener,
                          OnDeleteListener deleteListener) {
        this.companies = companies;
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
        Company c = companies.get(position);
        holder.tvName.setText(c.getName());
        holder.tvAddress.setText(c.getAddress() != null ? c.getAddress() : "No address");
        holder.btnEdit.setOnClickListener(v -> editListener.onEdit(c));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(c));
    }

    @Override public int getItemCount() { return companies.size(); }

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



