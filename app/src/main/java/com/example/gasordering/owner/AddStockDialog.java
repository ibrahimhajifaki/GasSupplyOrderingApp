package com.example.gasordering.owner;

import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import com.example.gasordering.R;
import com.example.gasordering.models.CylinderSize;
import java.util.List;

public class AddStockDialog extends DialogFragment {

    private List<CylinderSize> cylinderSizes;
    private OnStockAddedListener listener;
    private Spinner spinnerCylinderSize;
    private EditText etQuantity;
    private TextView tvAvailableStock;

    public interface OnStockAddedListener {
        void onStockAdded(String cylinderSizeId, int quantity);
    }

    public static AddStockDialog newInstance(List<CylinderSize> cylinderSizes, OnStockAddedListener listener) {
        AddStockDialog dialog = new AddStockDialog();
        dialog.cylinderSizes = cylinderSizes;
        dialog.listener = listener;
        return dialog;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        View view = getActivity().getLayoutInflater().inflate(R.layout.dialog_add_stock, null);

        spinnerCylinderSize = view.findViewById(R.id.spinnerCylinderSize);
        etQuantity = view.findViewById(R.id.etQuantity);
        tvAvailableStock = view.findViewById(R.id.tvAvailableStock);

        // Create a custom adapter to show cylinder size name
        ArrayAdapter<CylinderSize> adapter = new ArrayAdapter<CylinderSize>(
                getActivity(), android.R.layout.simple_spinner_item, cylinderSizes) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView view1 = (TextView) super.getView(position, convertView, parent);
                CylinderSize size = getItem(position);
                if (size != null) {
                    view1.setText(size.getSizeKg() + "kg - TZS " + String.format("%,.0f", size.getPrice()));
                }
                return view1;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView view1 = (TextView) super.getDropDownView(position, convertView, parent);
                CylinderSize size = getItem(position);
                if (size != null) {
                    view1.setText(size.getSizeKg() + "kg - TZS " + String.format("%,.0f", size.getPrice()));
                }
                return view1;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCylinderSize.setAdapter(adapter);

        // Show info when size is selected
        spinnerCylinderSize.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                CylinderSize selected = cylinderSizes.get(position);
                tvAvailableStock.setText("Selected: " + selected.getSizeKg() + "kg cylinder");
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        builder.setTitle("📦 Add Stock")
                .setView(view)
                .setPositiveButton("Add Stock", (dialog, which) -> {
                    int position = spinnerCylinderSize.getSelectedItemPosition();
                    if (position >= 0 && position < cylinderSizes.size()) {
                        String quantityStr = etQuantity.getText().toString().trim();
                        if (!quantityStr.isEmpty()) {
                            try {
                                int quantity = Integer.parseInt(quantityStr);
                                if (quantity > 0) {
                                    CylinderSize selected = cylinderSizes.get(position);
                                    Log.d("AddStockDialog", "Adding stock: sizeId=" + selected.getId() +
                                            ", qty=" + quantity);
                                    if (listener != null) {
                                        listener.onStockAdded(selected.getId(), quantity);
                                    }
                                    dialog.dismiss();
                                } else {
                                    Toast.makeText(getActivity(), "Quantity must be greater than 0", Toast.LENGTH_SHORT).show();
                                }
                            } catch (NumberFormatException e) {
                                Toast.makeText(getActivity(), "Please enter a valid number", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(getActivity(), "Please enter quantity", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null);

        return builder.create();
    }
}


