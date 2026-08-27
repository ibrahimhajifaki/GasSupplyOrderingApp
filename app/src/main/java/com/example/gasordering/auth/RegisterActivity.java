package com.example.gasordering.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gasordering.R;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.Agent;
import com.example.gasordering.models.User;
import com.example.gasordering.services.NotificationHelper;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity implements OnMapReadyCallback {

    private TextInputEditText etFullName, etEmail, etPassword;
    private TextInputEditText etShopName, etPhone, etAddress;
    private MaterialButton btnRegister, btnBack, btnPickLocation;
    private TextView tvLocationStatus, tvLocationBadge;
    private View layoutNoLocation;

    private MapView miniMapView;
    private Bundle mapViewBundle = null;

    private FirebaseHelper firebaseHelper;
    private double selectedLat = 0.0;
    private double selectedLng = 0.0;
    private boolean locationSelected = false;

    private static final int REQUEST_LOCATION = 100;
    private static final String MAP_VIEW_BUNDLE_KEY = "MapViewBundleKey";

    private GoogleMap miniMap;
    private Marker miniMarker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        firebaseHelper = FirebaseHelper.getInstance();

        // Bind all views
        etFullName   = findViewById(R.id.etFullName);
        etEmail      = findViewById(R.id.etEmail);
        etPassword   = findViewById(R.id.etPassword);
        etShopName   = findViewById(R.id.etShopName);
        etPhone      = findViewById(R.id.etPhone);
        etAddress    = findViewById(R.id.etAddress);

        btnRegister     = findViewById(R.id.btnRegister);
        btnBack         = findViewById(R.id.btnBack);
        btnPickLocation = findViewById(R.id.btnPickLocation);

        tvLocationStatus = findViewById(R.id.tvLocationStatus);
        tvLocationBadge  = findViewById(R.id.tvLocationBadge);
        layoutNoLocation = findViewById(R.id.layoutNoLocation);

        // MapView safe init
        if (savedInstanceState != null) {
            mapViewBundle = savedInstanceState.getBundle(MAP_VIEW_BUNDLE_KEY);
        }

        miniMapView = findViewById(R.id.miniMapView);
        miniMapView.onCreate(mapViewBundle);

        try {
            MapsInitializer.initialize(getApplicationContext(),
                    MapsInitializer.Renderer.LATEST, null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        miniMapView.getMapAsync(this);

        // Listeners
        miniMapView.setOnClickListener(v -> openMapPicker());
        btnPickLocation.setOnClickListener(v -> openMapPicker());
        btnRegister.setOnClickListener(v -> register());
        btnBack.setOnClickListener(v -> finish());
    }

    // MapView lifecycle methods
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        Bundle mapBundle = outState.getBundle(MAP_VIEW_BUNDLE_KEY);
        if (mapBundle == null) {
            mapBundle = new Bundle();
            outState.putBundle(MAP_VIEW_BUNDLE_KEY, mapBundle);
        }
        miniMapView.onSaveInstanceState(mapBundle);
    }

    @Override
    protected void onResume() {
        super.onResume();
        miniMapView.onResume();
    }

    @Override
    protected void onStart() {
        super.onStart();
        miniMapView.onStart();
    }

    @Override
    protected void onStop() {
        super.onStop();
        miniMapView.onStop();
    }

    @Override
    protected void onPause() {
        miniMapView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        miniMapView.onDestroy();
        super.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        miniMapView.onLowMemory();
    }

    @Override
    public void onMapReady(GoogleMap map) {
        this.miniMap = map;
        map.getUiSettings().setAllGesturesEnabled(false);

        // ZANZIBAR - Default center for the mini-map preview
        double zanzibarLat = -6.1659;
        double zanzibarLng = 39.2026;

        map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                new LatLng(zanzibarLat, zanzibarLng), 11));

        if (locationSelected) {
            updateMiniMap(selectedLat, selectedLng);
        }
    }

    private void openMapPicker() {
        Intent intent = new Intent(this, MapPickerActivity.class);
        if (locationSelected) {
            intent.putExtra("existing_lat", selectedLat);
            intent.putExtra("existing_lng", selectedLng);
        }
        startActivityForResult(intent, REQUEST_LOCATION);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_LOCATION && resultCode == RESULT_OK && data != null) {
            selectedLat = data.getDoubleExtra("latitude", 0.0);
            selectedLng = data.getDoubleExtra("longitude", 0.0);
            locationSelected = true;

            tvLocationStatus.setText("✅ Location selected");
            tvLocationStatus.setTextColor(getResources().getColor(R.color.status_approved));
            updateMiniMap(selectedLat, selectedLng);
        }
    }

    private void updateMiniMap(double lat, double lng) {
        if (miniMap == null) return;
        LatLng pos = new LatLng(lat, lng);
        if (miniMarker != null) miniMarker.remove();
        miniMarker = miniMap.addMarker(new MarkerOptions()
                .position(pos)
                .title("My Shop")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)));
        miniMap.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 15));
        layoutNoLocation.setVisibility(View.GONE);
        tvLocationBadge.setVisibility(View.VISIBLE);
        tvLocationBadge.setText(String.format("📍 %.4f, %.4f", lat, lng));
    }

    private void register() {
        String fullName = etFullName.getText().toString().trim();
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String shopName = etShopName.getText().toString().trim();
        String phone    = etPhone.getText().toString().trim();
        String address  = etAddress.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Full name is required");
            etFullName.requestFocus(); return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus(); return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus(); return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus(); return;
        }
        if (password.length() < 4) {
            etPassword.setError("Minimum 4 characters");
            etPassword.requestFocus(); return;
        }
        if (TextUtils.isEmpty(shopName)) {
            etShopName.setError("Shop name is required");
            etShopName.requestFocus(); return;
        }
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Phone number is required");
            etPhone.requestFocus(); return;
        }
        if (!locationSelected) {
            Toast.makeText(this, "Please select your shop location on the map", Toast.LENGTH_LONG).show();
            return;
        }

        // Check if email exists
        firebaseHelper.isEmailExists(email).addOnSuccessListener(exists -> {
            if (exists) {
                etEmail.setError("This email is already registered");
                etEmail.requestFocus();
                return;
            }

            // Insert user
            User user = new User(fullName, email, password, "AGENT");
            firebaseHelper.insertUser(user).addOnSuccessListener(userId -> {
                // Insert agent profile
                Agent agent = new Agent(userId, shopName, phone, address, selectedLat, selectedLng);
                firebaseHelper.insertAgent(agent).addOnSuccessListener(agentId -> {
                    // Success message
                    String msg = "Account created successfully!\nYou can now apply to companies from your dashboard.";
                    Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_LONG).show();

                    // SEND WELCOME EMAIL (no companies applied)
                    NotificationHelper.notifyAgentRegistration(RegisterActivity.this, user, shopName, phone, "");

                    finish();
                }).addOnFailureListener(e -> {
                    Toast.makeText(RegisterActivity.this, "Failed to save agent profile.", Toast.LENGTH_SHORT).show();
                });
            }).addOnFailureListener(e -> {
                Toast.makeText(RegisterActivity.this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
            });
        });
    }
}


