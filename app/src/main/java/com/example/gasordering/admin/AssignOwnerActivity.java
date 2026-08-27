package com.example.gasordering.admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.gasordering.R;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.Company;
import com.example.gasordering.models.CompanyOwner;
import com.example.gasordering.models.User;
import com.example.gasordering.services.NotificationHelper;
import com.example.gasordering.session.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.ArrayList;
import java.util.List;

public class AssignOwnerActivity extends AppCompatActivity {

    private TextInputEditText etFullName, etEmail, etPassword;
    private TextInputLayout passwordLayout;
    private TextView tvPasswordHint;
    private Spinner spinnerCompany;
    private MaterialButton btnRegisterOwner;
    private TextView tvNoCompanies, tvTitle;
    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private List<Company> companies = new ArrayList<>();
    private String companyName;

    // Edit mode variables
    private boolean isEditMode = false;
    private String ownerId;
    private String userId;
    private String currentCompanyId;
    private String fullName;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assign_owner);

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Initialize views
        etFullName       = findViewById(R.id.etFullName);
        etEmail          = findViewById(R.id.etEmail);
        etPassword       = findViewById(R.id.etPassword);
        passwordLayout   = findViewById(R.id.passwordLayout);
        tvPasswordHint   = findViewById(R.id.tvPasswordHint);
        spinnerCompany   = findViewById(R.id.spinnerCompany);
        btnRegisterOwner = findViewById(R.id.btnRegisterOwner);
        tvNoCompanies    = findViewById(R.id.tvNoCompanies);
        tvTitle          = findViewById(R.id.tvTitle);

        // Check if editing
        checkEditMode();

        loadCompanies();

        btnRegisterOwner.setOnClickListener(v -> registerAndAssign());
    }

    private void checkEditMode() {
        ownerId = getIntent().getStringExtra("owner_id");
        userId = getIntent().getStringExtra("user_id");
        currentCompanyId = getIntent().getStringExtra("company_id");
        fullName = getIntent().getStringExtra("full_name");
        email = getIntent().getStringExtra("email");
        companyName = getIntent().getStringExtra("company_name");

        if (ownerId != null && !ownerId.isEmpty()) {
            isEditMode = true;
            tvTitle.setText("✏️ Edit Company Owner");
            btnRegisterOwner.setText("Update Owner");
            etFullName.setText(fullName);
            etEmail.setText(email);
            etEmail.setEnabled(false);

            passwordLayout.setHint("Password");
            etPassword.setHint(null);
            etPassword.setText("");

            tvPasswordHint.setText("💡 Leave blank to keep current password");
            tvPasswordHint.setVisibility(View.VISIBLE);

        } else {
            isEditMode = false;
            tvTitle.setText("📝 Register Company Owner");
            btnRegisterOwner.setText("Register & Assign Owner");

            passwordLayout.setHint("Password");
            etPassword.setHint(null);

            tvPasswordHint.setVisibility(View.GONE);
        }
    }

    private void loadCompanies() {
        firebaseHelper.getAllCompanies().addOnSuccessListener(companyList -> {
            // ✅ FIX: Clear and reload companies
            companies.clear();
            companies.addAll(companyList);

            if (companies.isEmpty()) {
                spinnerCompany.setVisibility(View.GONE);
                tvNoCompanies.setVisibility(View.VISIBLE);
                btnRegisterOwner.setEnabled(false);
                return;
            }

            spinnerCompany.setVisibility(View.VISIBLE);
            tvNoCompanies.setVisibility(View.GONE);
            btnRegisterOwner.setEnabled(true);

            // ✅ FIX: Create a list for display with placeholder
            final List<String> displayNames = new ArrayList<>();

            // Add placeholder first
            displayNames.add("-- Select Company --");

            // Add all company names
            for (Company company : companies) {
                displayNames.add(company.getName());
            }

            // ✅ FIX: Use simple ArrayAdapter with display names
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this, android.R.layout.simple_spinner_item, displayNames);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCompany.setAdapter(adapter);

            // ✅ FIX: In edit mode, select the company position (add 1 because placeholder is at 0)
            if (isEditMode && currentCompanyId != null) {
                int companyIndex = -1;
                for (int i = 0; i < companies.size(); i++) {
                    if (companies.get(i).getId().equals(currentCompanyId)) {
                        companyIndex = i;
                        break;
                    }
                }

                if (companyIndex >= 0) {
                    // Select the company (position + 1 because placeholder is at 0)
                    spinnerCompany.setSelection(companyIndex + 1);
                } else {
                    spinnerCompany.setSelection(0);
                }
            } else {
                // For new mode, select placeholder
                spinnerCompany.setSelection(0);
            }

        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to load companies: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void registerAndAssign() {
        String fullName = etFullName.getText().toString().trim();
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Full name is required");
            etFullName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        // Password validation
        if (!isEditMode) {
            if (TextUtils.isEmpty(password)) {
                etPassword.setError("Password is required");
                etPassword.requestFocus();
                return;
            }
            if (password.length() < 4) {
                etPassword.setError("Minimum 4 characters");
                etPassword.requestFocus();
                return;
            }
        } else if (!TextUtils.isEmpty(password) && password.length() < 4) {
            etPassword.setError("Minimum 4 characters");
            etPassword.requestFocus();
            return;
        }

        if (companies.isEmpty()) {
            Toast.makeText(this, "No companies available. Add a company first.", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ FIX: Get selected position and map to company index
        int selectedPosition = spinnerCompany.getSelectedItemPosition();
        if (selectedPosition <= 0) {
            Toast.makeText(this, "Please select a company", Toast.LENGTH_SHORT).show();
            return;
        }

        // Company index is selectedPosition - 1 (because placeholder is at 0)
        int companyIndex = selectedPosition - 1;
        if (companyIndex < 0 || companyIndex >= companies.size()) {
            Toast.makeText(this, "Please select a valid company", Toast.LENGTH_SHORT).show();
            return;
        }

        Company selectedCompany = companies.get(companyIndex);

        if (isEditMode) {
            updateOwner(fullName, email, password, selectedCompany);
        } else {
            registerNewOwner(fullName, email, password, selectedCompany);
        }
    }

    private void registerNewOwner(String fullName, String email, String password, Company selectedCompany) {
        firebaseHelper.isEmailExists(email).addOnSuccessListener(exists -> {
            if (exists) {
                etEmail.setError("This email is already registered");
                etEmail.requestFocus();
                return;
            }

            User user = new User(fullName, email, password, "COMPANY_OWNER");
            firebaseHelper.insertUser(user).addOnSuccessListener(userId -> {
                CompanyOwner owner = new CompanyOwner(userId, selectedCompany.getId());
                firebaseHelper.insertCompanyOwner(owner).addOnSuccessListener(ownerId -> {
                    String adminName = session.getUserName();
                    if (adminName == null || adminName.isEmpty()) {
                        adminName = "System Administrator";
                    }

                    NotificationHelper.notifyOwnerRegistration(
                            AssignOwnerActivity.this,
                            fullName,
                            email,
                            password,
                            selectedCompany.getName(),
                            adminName
                    );

                    Toast.makeText(this,
                            "✅ Owner registered!\n"
                                    + fullName + " assigned to " + selectedCompany.getName()
                                    + "\nLogin: " + email + " / " + password
                                    + "\n\nEmail notification sent to " + email,
                            Toast.LENGTH_LONG).show();
                    finish();
                }).addOnFailureListener(e -> {
                    Toast.makeText(this, "Account created but assignment failed.", Toast.LENGTH_LONG).show();
                });
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Failed to create account. Try again.", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void updateOwner(String fullName, String email, String password, Company selectedCompany) {
        // First, get current user
        firebaseHelper.getUserById(userId).addOnSuccessListener(user -> {
            if (user == null) {
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update user's full name
            firebaseHelper.updateUserName(userId, fullName)
                    .addOnSuccessListener(aVoid -> {
                        // Update password if provided
                        if (!TextUtils.isEmpty(password)) {
                            firebaseHelper.updateUserPassword(userId, password)
                                    .addOnSuccessListener(aVoid2 -> {
                                        updateOwnerCompany(selectedCompany);
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "Failed to update password: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        } else {
                            updateOwnerCompany(selectedCompany);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to update name: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });

        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to get user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void updateOwnerCompany(Company selectedCompany) {
        // Delete old owner assignment and create new one
        firebaseHelper.deleteCompanyOwner(ownerId)
                .addOnSuccessListener(aVoid -> {
                    CompanyOwner owner = new CompanyOwner(userId, selectedCompany.getId());
                    owner.setId(ownerId);
                    firebaseHelper.insertCompanyOwner(owner)
                            .addOnSuccessListener(aVoid2 -> {
                                Toast.makeText(this,
                                        "✅ Owner updated successfully!\n"
                                                + fullName + " now assigned to " + selectedCompany.getName(),
                                        Toast.LENGTH_LONG).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed to update owner: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to update owner: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}



