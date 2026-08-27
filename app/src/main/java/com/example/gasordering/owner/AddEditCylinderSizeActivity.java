package com.example.gasordering.owner;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.gasordering.R;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.CylinderSize;
import com.example.gasordering.session.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddEditCylinderSizeActivity extends AppCompatActivity {

    private TextInputEditText etSizeKg, etDescription, etPrice;
    private MaterialButton btnSave;
    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private String sizeId = null;
    private String companyId;
    private CylinderSize editingSize;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_cylinder_size);

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        etSizeKg = findViewById(R.id.etSizeKg);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        btnSave = findViewById(R.id.btnSave);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Get size ID and company ID from intent
        sizeId = getIntent().getStringExtra("size_id");
        companyId = getIntent().getStringExtra("company_id");

        // If companyId is not provided, get it from the owner's session
        if (companyId == null) {
            firebaseHelper.getOwnerByUserId(session.getUserId()).addOnSuccessListener(owner -> {
                if (owner != null) {
                    companyId = owner.getCompanyId();
                    loadSizeIfEditing();
                } else {
                    Toast.makeText(this, "No company assigned", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        } else {
            loadSizeIfEditing();
        }

        btnSave.setOnClickListener(v -> save());
    }

    private void loadSizeIfEditing() {
        if (sizeId != null && companyId != null) {
            // Verify the size belongs to the owner's company
            firebaseHelper.getCylinderSizesByCompany(companyId).addOnSuccessListener(sizes -> {
                for (CylinderSize s : sizes) {
                    if (s.getId().equals(sizeId)) {
                        editingSize = s;
                        etSizeKg.setText(String.valueOf(s.getSizeKg()));
                        etDescription.setText(s.getDescription());
                        etPrice.setText(String.valueOf(s.getPrice()));
                        getSupportActionBar().setTitle("Edit Cylinder Size");
                        return;
                    }
                }
                // If size not found in owner's company, show error
                Toast.makeText(this, "Size not found for your company", Toast.LENGTH_SHORT).show();
                finish();
            });
        } else {
            getSupportActionBar().setTitle("Add Cylinder Size");
        }
    }

    private void save() {
        String kgStr = etSizeKg.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();

        if (TextUtils.isEmpty(kgStr)) {
            etSizeKg.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(priceStr)) {
            etPrice.setError("Required");
            return;
        }

        if (companyId == null) {
            Toast.makeText(this, "No company assigned", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int kg = Integer.parseInt(kgStr);
            double price = Double.parseDouble(priceStr);

            if (sizeId == null) {
                // Adding new size
                CylinderSize size = new CylinderSize(companyId, kg, desc, price);
                firebaseHelper.insertCylinderSize(size)
                        .addOnSuccessListener(id -> {
                            Toast.makeText(this, "✅ Size added successfully!", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Failed to add size: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            } else {
                // Editing existing size
                editingSize.setSizeKg(kg);
                editingSize.setDescription(desc);
                editingSize.setPrice(price);
                firebaseHelper.updateCylinderSize(editingSize)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "✅ Size updated successfully!", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Failed to update size: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}


