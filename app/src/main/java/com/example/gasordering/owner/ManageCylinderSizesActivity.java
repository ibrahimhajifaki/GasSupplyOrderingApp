package com.example.gasordering.owner;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.adapters.CylinderSizeAdapter;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.CompanyOwner;
import com.example.gasordering.models.CylinderSize;
import com.example.gasordering.session.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class ManageCylinderSizesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CylinderSizeAdapter adapter;
    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private List<CylinderSize> cylinderSizes = new ArrayList<>();
    private TextView tvNoSizes, tvCompanyName;
    private String companyId;
    private String companyName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_cylinder_sizes);

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Cylinder Sizes");
        }

        recyclerView = findViewById(R.id.recyclerView);
        tvNoSizes = findViewById(R.id.tvNoSizes);
        tvCompanyName = findViewById(R.id.tvCompanyName);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Get company ID from owner's session
        loadOwnerCompany();

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> {
            if (companyId == null) {
                Toast.makeText(this, "No company assigned", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(this, AddEditCylinderSizeActivity.class);
            i.putExtra("company_id", companyId);
            startActivity(i);
        });
    }

    /**
     * Load the owner's company details from their session
     * This ensures owners can only manage their own company's cylinder sizes
     */
    private void loadOwnerCompany() {
        firebaseHelper.getOwnerByUserId(session.getUserId()).addOnSuccessListener(owner -> {
            if (owner == null) {
                Toast.makeText(this, "No company assigned to this account.", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            // Store company details
            companyId = owner.getCompanyId();
            companyName = owner.getCompanyName();

            // Display company name in header
            tvCompanyName.setText(companyName);

            // Load cylinder sizes for this specific company only
            loadSizes();

        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to load company: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    /**
     * Load cylinder sizes ONLY for the owner's company
     * No company selection spinner - automatically uses owner's company
     */
    private void loadSizes() {
        if (companyId == null) return;

        firebaseHelper.getCylinderSizesByCompany(companyId)
                .addOnSuccessListener(sizes -> {
                    cylinderSizes = sizes;

                    if (cylinderSizes.isEmpty()) {
                        tvNoSizes.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        tvNoSizes.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }

                    adapter = new CylinderSizeAdapter(cylinderSizes,
                            // Edit listener
                            size -> {
                                Intent i = new Intent(this, AddEditCylinderSizeActivity.class);
                                i.putExtra("size_id", size.getId());
                                i.putExtra("company_id", companyId);
                                startActivity(i);
                            },
                            // Delete listener
                            size -> new AlertDialog.Builder(this)
                                    .setTitle("Delete Size")
                                    .setMessage("Delete " + size.getSizeKg() + "kg cylinder size?")
                                    .setPositiveButton("Delete", (d, w) -> {
                                        firebaseHelper.deleteCylinderSize(size.getId())
                                                .addOnSuccessListener(aVoid -> {
                                                    Toast.makeText(this,
                                                            size.getSizeKg() + "kg size deleted",
                                                            Toast.LENGTH_SHORT).show();
                                                    loadSizes();
                                                })
                                                .addOnFailureListener(e -> {
                                                    Toast.makeText(this,
                                                            "Failed to delete: " + e.getMessage(),
                                                            Toast.LENGTH_SHORT).show();
                                                });
                                    })
                                    .setNegativeButton("Cancel", null)
                                    .show()
                    );
                    recyclerView.setAdapter(adapter);

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load sizes: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload sizes when returning to this screen
        if (companyId != null) {
            loadSizes();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}


