package com.example.gasordering.owner;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.adapters.StockAdapter;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.CylinderSize;
import com.example.gasordering.models.Inventory;
import com.example.gasordering.models.StockItem;
import com.example.gasordering.session.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OwnerInventoryActivity extends AppCompatActivity {

    private static final String TAG = "OwnerInventoryActivity";

    private RecyclerView recyclerView;
    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private TextView tvTotalRevenue, tvTodayRevenue, tvMonthlyRevenue, tvTotalOrders, tvEmpty;
    private String companyId;
    private List<StockItem> stockItems = new ArrayList<>();
    private List<CylinderSize> cylinderSizes = new ArrayList<>();
    private StockAdapter stockAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_inventory);

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Inventory & Revenue");
        }

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        tvTodayRevenue = findViewById(R.id.tvTodayRevenue);
        tvMonthlyRevenue = findViewById(R.id.tvMonthlyRevenue);
        tvTotalOrders = findViewById(R.id.tvTotalOrders);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize adapter with update listener
        stockAdapter = new StockAdapter(stockItems);
        stockAdapter.setOnStockUpdateListener(this::showUpdateStockDialog);
        recyclerView.setAdapter(stockAdapter);

        // FAB to add stock
        FloatingActionButton fabAddStock = findViewById(R.id.fabAddStock);
        fabAddStock.setOnClickListener(v -> showAddStockDialog());

        // Get company ID
        firebaseHelper.getOwnerByUserId(session.getUserId()).addOnSuccessListener(owner -> {
            if (owner != null) {
                companyId = owner.getCompanyId();
                Log.d(TAG, "Company ID loaded: " + companyId);
                loadData();
            } else {
                Log.e(TAG, "Owner not found for user: " + session.getUserId());
                Toast.makeText(this, "Owner not found", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to load owner: " + e.getMessage());
            Toast.makeText(this, "Failed to load owner: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void loadData() {
        loadInventory();
        loadStats();
        loadCylinderSizes();
    }

    private void loadInventory() {
        if (companyId == null) {
            Log.e(TAG, "Company ID is null, cannot load inventory");
            return;
        }

        Log.d(TAG, "Loading inventory for company: " + companyId);

        firebaseHelper.getInventoryByCompany(companyId).addOnSuccessListener(inventory -> {
            Log.d(TAG, "Inventory loaded: " + (inventory != null ? "not null" : "null"));

            if (inventory == null || inventory.getStock() == null || inventory.getStock().isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
                return;
            }

            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            stockItems.clear();
            stockItems.addAll(inventory.getStock().values());
            stockAdapter.notifyDataSetChanged();

        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to load inventory: " + e.getMessage());
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            Toast.makeText(this, "Failed to load inventory: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void loadStats() {
        if (companyId == null) return;

        // Get inventory with revenue data
        firebaseHelper.getInventoryByCompany(companyId).addOnSuccessListener(inventory -> {
            if (inventory != null) {
                NumberFormat format = NumberFormat.getInstance(new Locale("sw", "TZ"));

                // FIX: Show actual revenue values
                double totalRevenue = inventory.getTotalRevenue();
                double todayRevenue = inventory.getTodayRevenue();
                double monthlyRevenue = inventory.getMonthlyRevenue();

                tvTotalRevenue.setText("TZS " + format.format(totalRevenue));
                tvTodayRevenue.setText("TZS " + format.format(todayRevenue));
                tvMonthlyRevenue.setText("TZS " + format.format(monthlyRevenue));

                Log.d(TAG, "Revenue: Total=" + totalRevenue + ", Today=" + todayRevenue + ", Monthly=" + monthlyRevenue);
            } else {
                tvTotalRevenue.setText("TZS 0");
                tvTodayRevenue.setText("TZS 0");
                tvMonthlyRevenue.setText("TZS 0");
            }
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to load stats: " + e.getMessage());
            tvTotalRevenue.setText("TZS 0");
            tvTodayRevenue.setText("TZS 0");
            tvMonthlyRevenue.setText("TZS 0");
        });

        // Get total orders
        firebaseHelper.getOrderCountByCompany(companyId).addOnSuccessListener(count -> {
            tvTotalOrders.setText(String.valueOf(count));
        }).addOnFailureListener(e -> {
            tvTotalOrders.setText("0");
        });
    }

    private void loadCylinderSizes() {
        if (companyId == null) return;

        firebaseHelper.getCylinderSizesByCompany(companyId).addOnSuccessListener(sizes -> {
            cylinderSizes = sizes;
            Log.d(TAG, "Cylinder sizes loaded: " + sizes.size());
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to load cylinder sizes: " + e.getMessage());
        });
    }

    private void showAddStockDialog() {
        if (cylinderSizes.isEmpty()) {
            Toast.makeText(this, "No cylinder sizes found. Please add cylinder sizes first.", Toast.LENGTH_LONG).show();
            return;
        }

        AddStockDialog dialog = AddStockDialog.newInstance(cylinderSizes,
                (cylinderSizeId, quantity) -> {
                    // Find the cylinder size to get sizeKg and price
                    CylinderSize selectedSize = null;
                    for (CylinderSize cs : cylinderSizes) {
                        if (cs.getId().equals(cylinderSizeId)) {
                            selectedSize = cs;
                            break;
                        }
                    }

                    if (selectedSize == null) {
                        Toast.makeText(this, "Cylinder size not found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    firebaseHelper.addStockDirectly(companyId, cylinderSizeId, quantity,
                                    selectedSize.getSizeKg(), selectedSize.getPrice())
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "✅ Stock added successfully!", Toast.LENGTH_SHORT).show();
                                loadData();
                            })
                            .addOnFailureListener(e -> {
                                firebaseHelper.addStockToInventory(companyId, cylinderSizeId, quantity)
                                        .addOnSuccessListener(aVoid -> {
                                            Toast.makeText(this, "✅ Stock added successfully!", Toast.LENGTH_SHORT).show();
                                            loadData();
                                        })
                                        .addOnFailureListener(e2 -> {
                                            Toast.makeText(this, "Failed to add stock: " + e2.getMessage(), Toast.LENGTH_LONG).show();
                                        });
                            });
                });
        dialog.show(getSupportFragmentManager(), "AddStockDialog");
    }

    /**
     * Show update stock dialog when user clicks update button
     */
    private void showUpdateStockDialog(StockItem stockItem) {
        if (stockItem == null) {
            Toast.makeText(this, "Stock item not found", Toast.LENGTH_SHORT).show();
            return;
        }

        // Find the cylinder size details
        CylinderSize selectedSize = null;
        for (CylinderSize cs : cylinderSizes) {
            if (cs.getId().equals(stockItem.getCylinderSizeId())) {
                selectedSize = cs;
                break;
            }
        }

        if (selectedSize == null) {
            Toast.makeText(this, "Cylinder size details not found", Toast.LENGTH_SHORT).show();
            return;
        }

        UpdateStockDialog dialog = UpdateStockDialog.newInstance(stockItem, selectedSize,
                (cylinderSizeId, newQuantity) -> {
                    Log.d(TAG, "Updating stock: sizeId=" + cylinderSizeId + ", newQuantity=" + newQuantity);

                    firebaseHelper.updateStockQuantity(companyId, cylinderSizeId, newQuantity)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "✅ Stock updated successfully!", Toast.LENGTH_SHORT).show();
                                loadData();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed to update stock: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                });
        dialog.show(getSupportFragmentManager(), "UpdateStockDialog");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (companyId != null) {
            loadData();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}


