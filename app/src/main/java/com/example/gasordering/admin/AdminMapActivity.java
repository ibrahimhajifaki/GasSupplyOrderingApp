package com.example.gasordering.admin;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gasordering.R;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.Agent;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import java.util.List;

public class AdminMapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private FirebaseHelper firebaseHelper;

    // ZANZIBAR COORDINATES
    private static final double ZANZIBAR_LAT = -6.1659;
    private static final double ZANZIBAR_LNG = 39.2026;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        firebaseHelper = FirebaseHelper.getInstance();
        setTitle("All Agent Locations");

        Button btnConfirm = findViewById(R.id.btnConfirm);
        btnConfirm.setText("← Back");
        btnConfirm.setOnClickListener(v -> finish());

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap map) {
        // Enable zoom controls
        map.getUiSettings().setZoomControlsEnabled(true);
        map.getUiSettings().setMyLocationButtonEnabled(true);

        firebaseHelper.getAllAgents().addOnSuccessListener(agents -> {
            // Add markers for all agents with valid locations
            boolean hasValidLocation = false;
            LatLng firstValidLocation = null;
            int agentCount = 0;

            for (Agent agent : agents) {
                if (agent.getLatitude() != 0 || agent.getLongitude() != 0) {
                    LatLng pos = new LatLng(agent.getLatitude(), agent.getLongitude());

                    // Create marker with shop name and agent details
                    String title = agent.getShopName() + " (" + agent.getUserName() + ")";
                    String snippet = "📞 " + agent.getPhone() + "\n📍 " + agent.getAddress();

                    map.addMarker(new MarkerOptions()
                            .position(pos)
                            .title(title)
                            .snippet(snippet)
                            .icon(BitmapDescriptorFactory.defaultMarker(
                                    BitmapDescriptorFactory.HUE_ORANGE)));

                    if (!hasValidLocation) {
                        firstValidLocation = pos;
                        hasValidLocation = true;
                    }
                    agentCount++;
                }
            }

            // Center map based on agents found
            if (hasValidLocation && firstValidLocation != null) {
                // If only one agent, zoom in to that location
                if (agentCount == 1) {
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(firstValidLocation, 15));
                } else {
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(firstValidLocation, 11));
                }
            } else {
                // No agents with valid locations - default to Zanzibar
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                        new LatLng(ZANZIBAR_LAT, ZANZIBAR_LNG), 10));
            }

            // Show toast with agent count
            if (agentCount > 0) {
                android.widget.Toast.makeText(this,
                        "📍 Showing " + agentCount + " agent locations",
                        android.widget.Toast.LENGTH_SHORT).show();
            } else {
                android.widget.Toast.makeText(this,
                        "No agents with locations found",
                        android.widget.Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            // On error, default to Zanzibar
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(ZANZIBAR_LAT, ZANZIBAR_LNG), 10));
            android.widget.Toast.makeText(this,
                    "Failed to load agents: " + e.getMessage(),
                    android.widget.Toast.LENGTH_SHORT).show();
        });
    }
}



