package com.example.gasordering.admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.gasordering.R;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.Company;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddEditCompanyActivity extends AppCompatActivity {

    private TextInputEditText etName, etAddress;
    private MaterialButton btnSave;
    private FirebaseHelper firebaseHelper;
    private String companyId = null;
    private Company editingCompany;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_company);

        firebaseHelper = FirebaseHelper.getInstance();
        etName = findViewById(R.id.etName);
        etAddress = findViewById(R.id.etAddress);
        btnSave = findViewById(R.id.btnSave);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        companyId = getIntent().getStringExtra("company_id");
        if (companyId != null) {
            firebaseHelper.getCompanyById(companyId).addOnSuccessListener(company -> {
                if (company != null) {
                    editingCompany = company;
                    etName.setText(company.getName());
                    etAddress.setText(company.getAddress());
                    toolbar.setTitle("Edit Company");
                }
            });
        }

        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Required");
            return;
        }

        if (companyId == null) {
            firebaseHelper.insertCompany(new Company(name, address))
                    .addOnSuccessListener(id -> {
                        Toast.makeText(this, "Company added!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to add company", Toast.LENGTH_SHORT).show();
                    });
        } else {
            editingCompany.setName(name);
            editingCompany.setAddress(address);
            firebaseHelper.updateCompany(editingCompany)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Company updated!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to update company", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}


