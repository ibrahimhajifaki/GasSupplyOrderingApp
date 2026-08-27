package com.example.gasordering.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.models.CylinderSize;
import java.util.List;

public class CylinderSizeAdapter extends RecyclerView.Adapter<CylinderSizeAdapter.ViewHolder> {

    public interface OnEditListener { void onEdit(CylinderSize size); }
    public interface OnDeleteListener { void onDelete(CylinderSize size); }

    private final List<CylinderSize> sizes;
    private final OnEditListener editListener;
    private final OnDeleteListener deleteListener;

    public CylinderSizeAdapter(List<CylinderSize> sizes, OnEditListener editListener, OnDeleteListener deleteListener) {
        this.sizes = sizes;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cylinder_size, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CylinderSize s = sizes.get(position);
        holder.tvSize.setText(s.getSizeKg() + "\nkg");
        holder.tvSizeLabel.setText(s.getSizeKg() + " kg Cylinder");
        holder.tvDescription.setText(s.getDescription() != null ? s.getDescription() : "");
        holder.btnEdit.setOnClickListener(v -> editListener.onEdit(s));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(s));
    }

    @Override public int getItemCount() { return sizes.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSize, tvSizeLabel, tvDescription;
        ImageButton btnEdit, btnDelete;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSize = itemView.findViewById(R.id.tvSize);
            tvSizeLabel = itemView.findViewById(R.id.tvSizeLabel);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}



