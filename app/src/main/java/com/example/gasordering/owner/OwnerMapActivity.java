package com.example.gasordering.owner;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gasordering.R;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.AgentCompany;
import com.example.gasordering.models.CompanyOwner;
import com.example.gasordering.session.SessionManager;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;

public class OwnerMapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private FirebaseHelper firebaseHelper;
    private SessionManager session;
    private String companyId;
    private String companyName;

    // ZANZIBAR COORDINATES
    private static final double ZANZIBAR_LAT = -6.1659;
    private static final double ZANZIBAR_LNG = 39.2026;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        setTitle("My Company Agents");

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        // Get owner details
        firebaseHelper.getOwnerByUserId(session.getUserId()).addOnSuccessListener(owner -> {
            if (owner == null) {
                Toast.makeText(this, "No company assigned to this account", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            companyId = owner.getCompanyId();
            companyName = owner.getCompanyName();

            // Update title with company name
            setTitle("Agents - " + companyName);

            // Load the map
            SupportMapFragment mapFragment = (SupportMapFragment)
                    getSupportFragmentManager().findFragmentById(R.id.mapFragment);
            if (mapFragment != null) {
                mapFragment.getMapAsync(this);
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to load company: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        });

        Button btn = findViewById(R.id.btnConfirm);
        btn.setText("← Back");
        btn.setOnClickListener(v -> finish());
    }

    @Override
    public void onMapReady(GoogleMap map) {
        // Enable zoom controls
        map.getUiSettings().setZoomControlsEnabled(true);
        map.getUiSettings().setMyLocationButtonEnabled(true);

        // Check if companyId is loaded
        if (companyId == null || companyId.isEmpty()) {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(ZANZIBAR_LAT, ZANZIBAR_LNG), 10));
            Toast.makeText(this, "Company ID not loaded", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get all agent applications for this company
        firebaseHelper.getAgentApplicationsByCompany(companyId)
                .addOnSuccessListener(applications -> {
                    boolean hasValidLocation = false;
                    LatLng firstValidLocation = null;
                    int approvedCount = 0;
                    int pendingCount = 0;
                    int totalMarkers = 0;

                    for (AgentCompany ac : applications) {
                        // Check if agent has a valid location
                        if (ac.getLatitude() != 0 || ac.getLongitude() != 0) {
                            LatLng pos = new LatLng(ac.getLatitude(), ac.getLongitude());

                            // Choose marker color based on status
                            float markerColor;
                            String statusText;
                            if (ac.getStatus().equals("APPROVED")) {
                                markerColor = BitmapDescriptorFactory.HUE_GREEN;
                                statusText = "✅ APPROVED";
                                approvedCount++;
                            } else if (ac.getStatus().equals("REJECTED")) {
                                markerColor = BitmapDescriptorFactory.HUE_RED;
                                statusText = "❌ REJECTED";
                            } else {
                                markerColor = BitmapDescriptorFactory.HUE_YELLOW;
                                statusText = "⏳ PENDING";
                                pendingCount++;
                            }

                            // Create marker
                            String title = ac.getShopName() + " (" + ac.getAgentName() + ")";
                            String snippet = statusText + "\n📞 " + ac.getPhone();

                            map.addMarker(new MarkerOptions()
                                    .position(pos)
                                    .title(title)
                                    .snippet(snippet)
                                    .icon(BitmapDescriptorFactory.defaultMarker(markerColor)));

                            if (!hasValidLocation) {
                                firstValidLocation = pos;
                                hasValidLocation = true;
                            }
                            totalMarkers++;
                        }
                    }

                    // Center map based on markers found
                    if (hasValidLocation && firstValidLocation != null) {
                        if (totalMarkers == 1) {
                            map.moveCamera(CameraUpdateFactory.newLatLngZoom(firstValidLocation, 15));
                        } else {
                            map.moveCamera(CameraUpdateFactory.newLatLngZoom(firstValidLocation, 11));
                        }
                    } else {
                        // No markers - default to Zanzibar
                        map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                                new LatLng(ZANZIBAR_LAT, ZANZIBAR_LNG), 10));
                    }

                    // Show summary toast
                    String summary = "📍 " + totalMarkers + " agents shown";
                    if (approvedCount > 0) {
                        summary += "\n✅ Approved: " + approvedCount;
                    }
                    if (pendingCount > 0) {
                        summary += "\n⏳ Pending: " + pendingCount;
                    }
                    Toast.makeText(this, summary, Toast.LENGTH_LONG).show();

                }).addOnFailureListener(e -> {
                    // On error, default to Zanzibar
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                            new LatLng(ZANZIBAR_LAT, ZANZIBAR_LNG), 10));
                    Toast.makeText(this, "Failed to load agents: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }
}


