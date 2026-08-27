package com.example.gasordering.owner;

import android.app.Dialog;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import com.example.gasordering.R;
import com.example.gasordering.models.Order;
import java.util.Calendar;

public class ConfirmOrderDialog extends DialogFragment {

    private Order order;
    private OnConfirmListener listener;
    private DatePicker datePicker;
    private TimePicker timePicker;
    private EditText etNotes;

    public interface OnConfirmListener {
        void onConfirm(String orderId, String date, String time, String notes);
        void onCancel();
    }

    public static ConfirmOrderDialog newInstance(Order order, OnConfirmListener listener) {
        ConfirmOrderDialog dialog = new ConfirmOrderDialog();
        dialog.order = order;
        dialog.listener = listener;
        return dialog;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_confirm_order, null);

        datePicker = view.findViewById(R.id.datePicker);
        timePicker = view.findViewById(R.id.timePicker);
        etNotes = view.findViewById(R.id.etNotes);

        // Set default date to tomorrow
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 1);
        datePicker.updateDate(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));

        // FIX: Make TimePicker editable and use 24-hour format
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            timePicker.setHour(14);
            timePicker.setMinute(0);
        } else {
            timePicker.setCurrentHour(14);
            timePicker.setCurrentMinute(0);
        }
        timePicker.setIs24HourView(true);  // Use 24-hour format

        TextView tvOrderDetails = view.findViewById(R.id.tvOrderDetails);
        String orderId = order.getId().substring(0, Math.min(8, order.getId().length()));
        tvOrderDetails.setText("Order #" + orderId + " - " + order.getShopName() +
                "\nTotal: TZS " + String.format("%,.0f", order.getTotalAmount()));

        builder.setTitle("📦 Confirm Order & Schedule Delivery")
                .setView(view)
                .setPositiveButton("✅ Confirm & Schedule", (dialog, which) -> {
                    if (listener != null) {
                        int year, month, day, hour, minute;

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            year = datePicker.getYear();
                            month = datePicker.getMonth() + 1;
                            day = datePicker.getDayOfMonth();
                            hour = timePicker.getHour();
                            minute = timePicker.getMinute();
                        } else {
                            year = datePicker.getYear();
                            month = datePicker.getMonth() + 1;
                            day = datePicker.getDayOfMonth();
                            hour = timePicker.getCurrentHour();
                            minute = timePicker.getCurrentMinute();
                        }

                        String date = year + "-" + String.format("%02d", month) + "-" + String.format("%02d", day);
                        String time = String.format("%02d", hour) + ":" + String.format("%02d", minute);
                        String notes = etNotes.getText().toString().trim();
                        listener.onConfirm(order.getId(), date, time, notes);
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    if (listener != null) {
                        listener.onCancel();
                    }
                });

        return builder.create();
    }
}


