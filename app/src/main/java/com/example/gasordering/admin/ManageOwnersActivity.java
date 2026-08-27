package com.example.gasordering.admin;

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
import com.example.gasordering.adapters.OwnerAdapter;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.CompanyOwner;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class ManageOwnersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FirebaseHelper firebaseHelper;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_owners);

        firebaseHelper = FirebaseHelper.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty      = findViewById(R.id.tvEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AssignOwnerActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOwners();
    }

    private void loadOwners() {
        firebaseHelper.getAllCompanyOwners().addOnSuccessListener(owners -> {
            if (owners.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                recyclerView.setAdapter(new OwnerAdapter(owners,
                        // Edit Listener
                        owner -> {
                            Intent intent = new Intent(this, AssignOwnerActivity.class);
                            intent.putExtra("owner_id", owner.getId());
                            intent.putExtra("user_id", owner.getUserId());
                            intent.putExtra("company_id", owner.getCompanyId());
                            intent.putExtra("full_name", owner.getUserName());
                            intent.putExtra("email", owner.getUserEmail());
                            intent.putExtra("company_name", owner.getCompanyName());
                            startActivity(intent);
                        },
                        // Delete Listener - FIXED: Now deletes user account too
                        owner ->
                                new AlertDialog.Builder(this)
                                        .setTitle("Remove Owner")
                                        .setMessage(
                                                "Remove " + owner.getUserName()
                                                        + " as owner of " + owner.getCompanyName() + "?\n\n"
                                                        + "⚠️ This will permanently delete the user account.\n"
                                                        + "The owner will need to be re-registered to access the system.")
                                        .setPositiveButton("Remove Permanently", (d, w) -> {
                                            deleteOwnerCompletely(owner);
                                        })
                                        .setNegativeButton("Cancel", null)
                                        .show()
                ));
            }
        });
    }

    /**
     * Delete owner completely - removes both company_owner record and user account
     */
    private void deleteOwnerCompletely(CompanyOwner owner) {
        String userId = owner.getUserId();
        String ownerId = owner.getId();
        String userName = owner.getUserName();

        // Show progress
        Toast.makeText(this, "Deleting owner account...", Toast.LENGTH_SHORT).show();

        // Step 1: Delete company_owner record
        firebaseHelper.deleteCompanyOwner(ownerId)
                .addOnSuccessListener(aVoid -> {
                    // Step 2: Delete user account
                    firebaseHelper.deleteUser(userId)
                            .addOnSuccessListener(aVoid2 -> {
                                Toast.makeText(this,
                                        "✅ " + userName + " has been permanently removed.\n"
                                                + "Their email can now be used for new registration.",
                                        Toast.LENGTH_LONG).show();
                                loadOwners();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this,
                                        "Owner removed but user account could not be deleted.\n"
                                                + "Please contact admin: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                                loadOwners();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this,
                            "Failed to remove owner: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}


