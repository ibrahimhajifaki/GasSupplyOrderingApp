package com.example.gasordering.agent;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gasordering.R;
import com.example.gasordering.database.FirebaseHelper;
import com.example.gasordering.models.Agent;
import com.example.gasordering.session.SessionManager;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;

public class AgentMapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private FirebaseHelper firebaseHelper;
    private SessionManager session;

    // ZANZIBAR COORDINATES
    private static final double ZANZIBAR_LAT = -6.1659;
    private static final double ZANZIBAR_LNG = 39.2026;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        setTitle("My Shop Location");

        firebaseHelper = FirebaseHelper.getInstance();
        session = new SessionManager(this);

        Button btn = findViewById(R.id.btnConfirm);
        btn.setText("← Back");
        btn.setOnClickListener(v -> finish());

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap map) {
        firebaseHelper.getAgentByUserId(session.getUserId()).addOnSuccessListener(agent -> {
                    if (agent != null && (agent.getLatitude() != 0 || agent.getLongitude() != 0)) {
                        LatLng pos = new LatLng(agent.getLatitude(), agent.getLongitude());
                        map.addMarker(new MarkerOptions()
                                .position(pos)
                                .title(agent.getShopName())
                                .snippet("My Shop")
                                .icon(BitmapDescriptorFactory.defaultMarker(
                                        BitmapDescriptorFactory.HUE_ORANGE)));
                        map.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 15));
                    } else {
                        // Default to Zanzibar
                        map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                                new LatLng(ZANZIBAR_LAT, ZANZIBAR_LNG), 11));
                    }
                })
                .addOnFailureListener(e -> {
                    // On error, default to Zanzibar
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                            new LatLng(ZANZIBAR_LAT, ZANZIBAR_LNG), 11));
                });
    }
}


