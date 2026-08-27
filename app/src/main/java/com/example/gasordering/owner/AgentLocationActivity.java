package com.example.gasordering.owner;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gasordering.R;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;

public class AgentLocationActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    public static final String EXTRA_LAT        = "lat";
    public static final String EXTRA_LNG        = "lng";
    public static final String EXTRA_SHOP_NAME  = "shop_name";
    public static final String EXTRA_AGENT_NAME = "agent_name";
    public static final String EXTRA_PHONE      = "phone";
    public static final String EXTRA_STATUS     = "status";

    private double lat, lng;
    private String shopName, agentName, phone, status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agent_location);

        lat       = getIntent().getDoubleExtra(EXTRA_LAT, 0);
        lng       = getIntent().getDoubleExtra(EXTRA_LNG, 0);
        shopName  = getIntent().getStringExtra(EXTRA_SHOP_NAME);
        agentName = getIntent().getStringExtra(EXTRA_AGENT_NAME);
        phone     = getIntent().getStringExtra(EXTRA_PHONE);
        status    = getIntent().getStringExtra(EXTRA_STATUS);

        // Info card
        TextView tvShop   = findViewById(R.id.tvShopName);
        TextView tvAgent  = findViewById(R.id.tvAgentName);
        TextView tvPhone  = findViewById(R.id.tvPhone);
        TextView tvStatus = findViewById(R.id.tvStatus);

        tvShop.setText(shopName != null ? shopName : "—");
        tvAgent.setText(agentName != null ? agentName : "—");
        tvPhone.setText(phone != null ? phone : "—");

        if (status != null) {
            tvStatus.setText(status);
            switch (status) {
                case "APPROVED":
                    tvStatus.setBackgroundResource(R.drawable.bg_status_approved);
                    break;
                case "REJECTED":
                    tvStatus.setBackgroundResource(R.drawable.bg_status_rejected);
                    break;
                default:
                    tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
            }
        } else {
            tvStatus.setVisibility(android.view.View.GONE);
        }

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.agentLocationMap);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap map) {
        if (lat == 0 && lng == 0) return;

        LatLng pos = new LatLng(lat, lng);
        map.addMarker(new MarkerOptions()
                .position(pos)
                .title(shopName)
                .snippet(agentName + " | " + phone)
                .icon(BitmapDescriptorFactory.defaultMarker(
                        BitmapDescriptorFactory.HUE_ORANGE)));
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 16));
        map.getUiSettings().setZoomControlsEnabled(true);
        map.getUiSettings().setMapToolbarEnabled(false);
    }
}


