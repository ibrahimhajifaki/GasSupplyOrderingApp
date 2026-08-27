package com.example.gasordering.agent;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import com.example.gasordering.R;
import com.example.gasordering.models.Order;

public class OrderAcceptanceDialog extends DialogFragment {

    private Order order;
    private OnAcceptanceListener listener;
    private EditText etReason;

    public interface OnAcceptanceListener {
        void onAccept(Order order);
        void onReject(Order order, String reason);
    }

    public static OrderAcceptanceDialog newInstance(Order order, OnAcceptanceListener listener) {
        OrderAcceptanceDialog dialog = new OrderAcceptanceDialog();
        dialog.order = order;
        dialog.listener = listener;
        return dialog;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_order_acceptance, null);

        TextView tvOrderDetails = view.findViewById(R.id.tvOrderDetails);
        TextView tvDeliveryInfo = view.findViewById(R.id.tvDeliveryInfo);
        etReason = view.findViewById(R.id.etReason);

        // Display order details
        String orderId = order.getId().substring(0, Math.min(8, order.getId().length()));
        tvOrderDetails.setText("Order #" + orderId + "\nTotal: TZS " + String.format("%,.0f", order.getTotalAmount()));

        // Display delivery info
        String deliveryInfo = "📅 Date: " + order.getScheduledDate() + "\n" +
                "⏰ Time: " + order.getScheduledTime() + "\n" +
                "🏪 Shop: " + order.getShopName();
        tvDeliveryInfo.setText(deliveryInfo);

        builder.setTitle("📦 Delivery Confirmation")
                .setView(view)
                .setPositiveButton("✅ Accept Delivery", (dialog, which) -> {
                    if (listener != null) {
                        listener.onAccept(order);
                    }
                })
                .setNegativeButton("❌ Reject", (dialog, which) -> {
                    String reason = etReason.getText().toString().trim();
                    if (reason.isEmpty()) {
                        reason = "Not available at this time";
                    }
                    if (listener != null) {
                        listener.onReject(order, reason);
                    }
                });

        return builder.create();
    }
}


