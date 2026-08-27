package com.example.gasordering.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gasordering.R;
import com.example.gasordering.adapters.CompanyAdapter;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.Company;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class ManageCompaniesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CompanyAdapter adapter;
    private FirebaseHelper firebaseHelper;
    private List<Company> companies = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_companies);

        firebaseHelper = FirebaseHelper.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> {
            Intent i = new Intent(this, AddEditCompanyActivity.class);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCompanies();
    }

    private void loadCompanies() {
        firebaseHelper.getAllCompanies().addOnSuccessListener(companyList -> {
            companies = companyList;
            adapter = new CompanyAdapter(companies,
                    company -> {
                        Intent i = new Intent(this, AddEditCompanyActivity.class);
                        i.putExtra("company_id", company.getId());
                        startActivity(i);
                    },
                    company -> {
                        new AlertDialog.Builder(this)
                                .setTitle("Delete Company")
                                .setMessage("Delete " + company.getName() + "?")
                                .setPositiveButton("Delete", (d, w) -> {
                                    firebaseHelper.deleteCompany(company.getId())
                                            .addOnSuccessListener(aVoid -> {
                                                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                                                loadCompanies();
                                            });
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    }
            );
            recyclerView.setAdapter(adapter);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}


