package com.example.gasordering.owner;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import com.example.gasordering.R;
import com.example.gasordering.models.CylinderSize;
import com.example.gasordering.models.StockItem;
import java.util.List;

public class UpdateStockDialog extends DialogFragment {

    private StockItem stockItem;
    private CylinderSize cylinderSize;
    private OnStockUpdatedListener listener;
    private EditText etQuantity;
    private TextView tvCurrentStock, tvSizeInfo;

    public interface OnStockUpdatedListener {
        void onStockUpdated(String cylinderSizeId, int newQuantity);
    }

    public static UpdateStockDialog newInstance(StockItem stockItem, CylinderSize cylinderSize, OnStockUpdatedListener listener) {
        UpdateStockDialog dialog = new UpdateStockDialog();
        dialog.stockItem = stockItem;
        dialog.cylinderSize = cylinderSize;
        dialog.listener = listener;
        return dialog;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_update_stock, null);

        etQuantity = view.findViewById(R.id.etQuantity);
        tvCurrentStock = view.findViewById(R.id.tvCurrentStock);
        tvSizeInfo = view.findViewById(R.id.tvSizeInfo);

        // Display current stock info
        tvSizeInfo.setText(cylinderSize.getSizeKg() + "kg Cylinder");
        tvCurrentStock.setText("Current Stock: " + stockItem.getAvailable());

        // Set hint for quantity
        etQuantity.setHint("Enter new total quantity");

        builder.setTitle("📦 Update Stock")
                .setView(view)
                .setPositiveButton("Update Stock", (dialog, which) -> {
                    String quantityStr = etQuantity.getText().toString().trim();
                    if (!quantityStr.isEmpty()) {
                        try {
                            int newQuantity = Integer.parseInt(quantityStr);
                            if (newQuantity >= 0) {
                                if (listener != null) {
                                    listener.onStockUpdated(stockItem.getCylinderSizeId(), newQuantity);
                                }
                                dialog.dismiss();
                            } else {
                                Toast.makeText(getActivity(), "Quantity cannot be negative", Toast.LENGTH_SHORT).show();
                            }
                        } catch (NumberFormatException e) {
                            Toast.makeText(getActivity(), "Please enter a valid number", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getActivity(), "Please enter quantity", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null);

        return builder.create();
    }
}


