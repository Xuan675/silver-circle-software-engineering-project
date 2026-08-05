package com.example.silvercirlcejava10.View;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.silvercirlcejava10.Controllers.EventController;
import com.example.silvercirlcejava10.Models.Utils;
import com.example.silvercirlcejava10.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import android.widget.RadioGroup;

public class EventsMap extends AppCompatActivity implements OnMapReadyCallback, View.OnClickListener {

    private EventController eventController;
    GoogleMap myMap;
    LatLng myLocation;
    private double currentRadius = 1.0;
    private double myLat = 0, myLon = 0;
    private Spinner radiusSpinner;
    private boolean showAllEvents = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_events_map);
        radiusSpinner = findViewById(R.id.radius_spinner);
        RadioGroup eventFilterGroup = findViewById(R.id.eventFilterGroup);
        eventFilterGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radio_all) {
                showAllEvents = true;
            } else if (checkedId == R.id.radio_joined) {
                showAllEvents = false;
            }

            if (myMap != null && myLat != 0 && myLon != 0) {
                myMap.clear();
                showCurrentUserMarker();
                loadNearbyEvents(); // load with new filter
            }
        });
        String[] radiusOptions = {"0.5", "1.0", "1.5", "2.0", "3.0", "5.0"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, radiusOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        radiusSpinner.setAdapter(adapter);

        radiusSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentRadius = Double.parseDouble(radiusOptions[position]);
                if (myMap != null && myLat != 0 && myLon != 0) {
                    myMap.clear();
                    showCurrentUserMarker();
                    loadNearbyEvents(); // custom function to fetch filtered events
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btn_back = findViewById(R.id.btn_back);
        btn_back.setOnClickListener(this);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;
        myMap.getUiSettings().setZoomControlsEnabled(true);
        myMap.getUiSettings().setCompassEnabled(true);

        String currUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users").child(currUserId);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Double lat = snapshot.child("latitude").getValue(Double.class);
                    Double lng = snapshot.child("longitude").getValue(Double.class);

                    if (lat != null && lng != null) {
                        myLat = lat;
                        myLon = lng;
                    } else {
                        myLat = 1.3527;
                        myLon = 103.7039;
                    }
                } else {
                    myLat = 1.3527;
                    myLon = 103.7039;
                }

                myLocation = new LatLng(myLat, myLon);

                BitmapDescriptor icon = Utils.bitmapDescriptorFromVector(EventsMap.this, R.drawable.user_location);
                myMap.addMarker(new MarkerOptions()
                        .position(myLocation)
                        .title("Current Location")
                        .icon(icon));
                myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(myLocation, 15f));

                // ✅ Now load nearby filtered events
                loadNearbyEvents();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseData", "Database error: " + error.getMessage());
            }
        });
    }


    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_back){
            eventController = new EventController(this);
            eventController.goBack();
//            Intent toEventsPage = new Intent(EventsMap.this, EventsPage.class);
//            startActivity(toEventsPage);
        }
    }

    private void loadNearbyEvents() {
        String currUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseDatabase.getInstance().getReference("events")
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    for (DataSnapshot eventSnapshot : snapshot.getChildren()) {
                        Double latitude = eventSnapshot.child("latitude").getValue(Double.class);
                        Double longitude = eventSnapshot.child("longtitude").getValue(Double.class);
                        String locationName = eventSnapshot.child("locationName").getValue(String.class);
                        String activity = eventSnapshot.child("activity").getValue(String.class);

                        if (latitude != null && longitude != null) {
                            double distance = com.example.silvercirlcejava10.Data.DistanceCalculator
                                    .calculateDistance(myLat, myLon, latitude, longitude);

                            if (distance <= currentRadius) {
                                DataSnapshot usersSnapshot = eventSnapshot.child("users");
                                boolean isJoined = false;

                                if (usersSnapshot.exists()) {
                                    for (DataSnapshot userSnapshot : usersSnapshot.getChildren()) {
                                        if (userSnapshot.getValue(String.class).equals(currUserId)) {
                                            isJoined = true;
                                            break;
                                        }
                                    }
                                }

                                // ✅ Skip events not joined if filter is 'joined only'
                                if (!showAllEvents && !isJoined) {
                                    continue;
                                }

                                LatLng eventLatLng = new LatLng(latitude, longitude);

                                float markerColor = isJoined
                                        ? BitmapDescriptorFactory.HUE_RED
                                        : BitmapDescriptorFactory.HUE_BLUE;

                                myMap.addMarker(new MarkerOptions()
                                        .position(eventLatLng)
                                        .title(activity != null ? activity : "Event")
                                        .snippet(locationName != null ? locationName : "")
                                        .icon(BitmapDescriptorFactory.defaultMarker(markerColor)));
                            }

                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e("EventsMap", "Failed to load events: " + error.getMessage());
                }
            });
    }

    private void showCurrentUserMarker() {
        BitmapDescriptor icon = Utils.bitmapDescriptorFromVector(this, R.drawable.user_location);
        myMap.addMarker(new MarkerOptions()
                .position(myLocation)
                .title("Current Location")
                .icon(icon));
        myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(myLocation, 15f));
    }

}