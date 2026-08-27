package com.example.gasordering.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gasordering.R;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;

public class MapPickerActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private LatLng selectedLocation;
    private Marker currentMarker;
    private Button btnConfirm;

    // ZANZIBAR COORDINATES
    // Stone Town (Zanzibar City) - Center of Zanzibar
    private static final double ZANZIBAR_LAT = -6.1659;
    private static final double ZANZIBAR_LNG = 39.2026;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_picker);

        btnConfirm = findViewById(R.id.btnConfirm);
        btnConfirm.setText("Tap on map to select your shop location");

        // Pre-load existing location if coming back to update
        double existingLat = getIntent().getDoubleExtra("existing_lat", 0.0);
        double existingLng = getIntent().getDoubleExtra("existing_lng", 0.0);
        if (existingLat != 0.0 || existingLng != 0.0) {
            selectedLocation = new LatLng(existingLat, existingLng);
        }

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.mapPickerFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnConfirm.setOnClickListener(v -> {
            if (selectedLocation == null) {
                Toast.makeText(this,
                        "Please tap on the map to select your location",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            Intent result = new Intent();
            result.putExtra("latitude", selectedLocation.latitude);
            result.putExtra("longitude", selectedLocation.longitude);
            setResult(RESULT_OK, result);
            finish();
        });
    }

    @Override
    public void onMapReady(GoogleMap map) {
        this.googleMap = map;

        map.getUiSettings().setZoomControlsEnabled(true);
        map.getUiSettings().setMyLocationButtonEnabled(false);
        map.getUiSettings().setMapToolbarEnabled(false);

        // ZANZIBAR - Default center (Stone Town area)
        LatLng defaultCenter = new LatLng(ZANZIBAR_LAT, ZANZIBAR_LNG);

        if (selectedLocation != null) {
            currentMarker = map.addMarker(new MarkerOptions()
                    .position(selectedLocation)
                    .title("My Shop")
                    .icon(BitmapDescriptorFactory.defaultMarker(
                            BitmapDescriptorFactory.HUE_ORANGE)));
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(selectedLocation, 15));
            btnConfirm.setText("✅ Confirm This Location");
        } else {
            // Default: Show Zanzibar at zoom level 11 (shows the whole island)
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultCenter, 11));
        }

        map.setOnMapClickListener(latLng -> {
            selectedLocation = latLng;
            if (currentMarker != null) currentMarker.remove();
            currentMarker = map.addMarker(new MarkerOptions()
                    .position(latLng)
                    .title("My Shop Location")
                    .icon(BitmapDescriptorFactory.defaultMarker(
                            BitmapDescriptorFactory.HUE_ORANGE)));
            btnConfirm.setText("✅ Confirm This Location");
        });
    }
}


