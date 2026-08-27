package com.example.gasordering.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.models.StockItem;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class StockAdapter extends RecyclerView.Adapter<StockAdapter.ViewHolder> {

    private List<StockItem> stockItems;
    private NumberFormat format;
    private OnStockUpdateListener updateListener;

    public interface OnStockUpdateListener {
        void onUpdateStock(StockItem stockItem);
    }

    public StockAdapter(List<StockItem> stockItems) {
        this.stockItems = stockItems;
        this.format = NumberFormat.getInstance(new Locale("sw", "TZ"));
    }

    public void setOnStockUpdateListener(OnStockUpdateListener listener) {
        this.updateListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_stock, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StockItem item = stockItems.get(position);

        // Display size with kg
        String sizeText = (item.getSizeKg() > 0) ? item.getSizeKg() + "kg" : "Unknown Size";
        holder.tvSize.setText(sizeText);

        // Display all stock counts - including sold
        holder.tvAvailable.setText("Available: " + item.getAvailable());
        holder.tvReserved.setText("Reserved: " + item.getReserved());
        holder.tvSold.setText("Sold: " + item.getSold());
        holder.tvTotal.setText("Total: " + item.getTotalStock());

        // Show stock status with color
        if (item.isOutOfStock()) {
            holder.tvStatus.setText("❌ OUT OF STOCK");
            holder.tvStatus.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.holo_red_dark));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rejected);
        } else if (item.isLowStock()) {
            holder.tvStatus.setText("⚠️ LOW STOCK");
            holder.tvStatus.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.holo_orange_dark));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
        } else {
            holder.tvStatus.setText("✅ IN STOCK");
            holder.tvStatus.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.holo_green_dark));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_approved);
        }

        // Update button click listener
        holder.btnUpdate.setOnClickListener(v -> {
            if (updateListener != null) {
                updateListener.onUpdateStock(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return stockItems != null ? stockItems.size() : 0;
    }

    public void updateData(List<StockItem> newItems) {
        this.stockItems = newItems;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSize, tvAvailable, tvReserved, tvSold, tvTotal, tvStatus;
        Button btnUpdate;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSize = itemView.findViewById(R.id.tvSize);
            tvAvailable = itemView.findViewById(R.id.tvAvailable);
            tvReserved = itemView.findViewById(R.id.tvReserved);
            tvSold = itemView.findViewById(R.id.tvSold);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnUpdate = itemView.findViewById(R.id.btnUpdate);
        }
    }
}


