package com.example.silvercirlcejava10.View;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.silvercirlcejava10.Controllers.EventController;
import com.example.silvercirlcejava10.Models.Utils;
import com.example.silvercirlcejava10.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.maps.android.PolyUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventDetailsPage extends AppCompatActivity implements OnMapReadyCallback, View.OnClickListener {

    private EventController eventController;
    GoogleMap myMap;
    LatLng myLocation;
    double longitude;
    double latitude;
    String locationName;
    String currUserId;
    String eventId;
    String ownerId;
    String apiKey = "AIzaSyBDxPjAekG2MpIy_qEkNawf1r_IcQjmZw0";
    private Map<LatLng, Polyline> polylines = new HashMap<>();
    Boolean joined = false;
    TextView txt_join;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_event_details_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txt_join = findViewById(R.id.txt_join);
        txt_join.setEnabled(false);  // Disable initially
        txt_join.setOnClickListener(this);

        ImageButton btn_back = findViewById(R.id.btn_back);
        btn_back.setOnClickListener(this);

        currUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        eventId = getIntent().getStringExtra("eventId");

        // Get event details
        String activity = getIntent().getStringExtra("activity");
        locationName = getIntent().getStringExtra("locationName");
        String date = getIntent().getStringExtra("date");
        String month = getIntent().getStringExtra("month");
        String year = getIntent().getStringExtra("year");
        String time_hr = getIntent().getStringExtra("time_hr");
        String time_min = getIntent().getStringExtra("time_min");
        longitude = getIntent().getDoubleExtra("longitude", 0.0);
        latitude = getIntent().getDoubleExtra("latitude", 0.0);
        String description = getIntent().getStringExtra("description");

        findViewById(R.id.tvActivity).setPadding(30, 0, 0, 0);
        findViewById(R.id.tvLocation).setPadding(30, 0, 0, 0);
        findViewById(R.id.tvDate).setPadding(30, 0, 0, 0);
        findViewById(R.id.tvTime).setPadding(30, 0, 0, 0);
        findViewById(R.id.tvDescription).setPadding(30, 0, 0, 0);

        ((TextView) findViewById(R.id.tvActivity)).setText("Activity: " + activity);
        ((TextView) findViewById(R.id.tvLocation)).setText("\uD83D\uDCCD " + locationName);
        ((TextView) findViewById(R.id.tvDate)).setText("🗓️ " + date + "/" + month + "/" + year);
        ((TextView) findViewById(R.id.tvTime)).setText("🕒 " + time_hr + ":" + time_min);
        ((TextView) findViewById(R.id.tvDescription)).setText("\uD83D\uDCC4 Description: " + description);

        // Check if user is the owner or joined
        DatabaseReference eventRef = FirebaseDatabase.getInstance()
                .getReference("events")
                .child(eventId);

        eventRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ownerId = snapshot.child("ownerID").getValue(String.class);
                DataSnapshot usersSnapshot = snapshot.child("users");

                for (DataSnapshot child : usersSnapshot.getChildren()) {
                    String userId = child.getValue(String.class);
                    if (userId != null && userId.equals(currUserId)) {
                        joined = true;
                        break;
                    }
                }

                if (currUserId.equals(ownerId)) {
                    txt_join.setText("Delete");
                    txt_join.setBackgroundColor(Color.RED);
                } else if (joined) {
                    txt_join.setText("Quit");
                    txt_join.setBackgroundColor(Color.parseColor("#CA2525"));
                } else {
                    txt_join.setText("Join");
                    txt_join.setBackgroundColor(Color.parseColor("#39e75f"));
                }
                txt_join.setEnabled(true);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error checking join status: " + error.getMessage());
            }
        });

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users").child(currUserId);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Double lat = snapshot.child("latitude").getValue(Double.class);
                    Double lng = snapshot.child("longitude").getValue(Double.class);
                    myLocation = (lat != null && lng != null) ? new LatLng(lat, lng) : new LatLng(1.3521, 103.8198);
                } else {
                    myLocation = new LatLng(1.3521, 103.8198);
                }

                BitmapDescriptor icon = Utils.bitmapDescriptorFromVector(EventDetailsPage.this, R.drawable.user_location);
                myMap.addMarker(new MarkerOptions().position(myLocation).title("Current Location").icon(icon));
                myMap.addMarker(new MarkerOptions().position(new LatLng(latitude, longitude)).title(locationName));

                fetchRoute(myLocation, new LatLng(latitude, longitude));
                myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), 15f));
                myMap.getUiSettings().setZoomControlsEnabled(true);
                myMap.getUiSettings().setCompassEnabled(true);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseData", "Database error: " + error.getMessage());
            }
        });
    }

    private void fetchRoute(LatLng origin, LatLng destination) {
        String url = "https://routes.googleapis.com/directions/v2:computeRoutes";
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("origin", new JSONObject().put("location", new JSONObject()
                    .put("latLng", new JSONObject().put("latitude", origin.latitude).put("longitude", origin.longitude))));
            requestBody.put("destination", new JSONObject().put("location", new JSONObject()
                    .put("latLng", new JSONObject().put("latitude", destination.latitude).put("longitude", destination.longitude))));
            requestBody.put("travelMode", "WALK");
            requestBody.put("computeAlternativeRoutes", false);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, requestBody,
                response -> drawRoute(response, origin, Color.BLUE),
                error -> Log.e("RouteError", "Error fetching route: " + error.getMessage())) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                headers.put("X-Goog-Api-Key", apiKey);
                headers.put("X-Goog-FieldMask", "routes.polyline");
                return headers;
            }
        };

        queue.add(request);
    }

    private void drawRoute(JSONObject response, LatLng origin, int color) {
        try {
            JSONArray routes = response.getJSONArray("routes");
            if (routes.length() > 0) {
                String encodedPolyline = routes.getJSONObject(0).getJSONObject("polyline").getString("encodedPolyline");
                List<LatLng> decodedPath = PolyUtil.decode(encodedPolyline);

                if (polylines.containsKey(origin)) {
                    polylines.get(origin).remove();
                }

                Polyline newPolyline = myMap.addPolyline(new PolylineOptions().addAll(decodedPath).color(color).width(10));
                polylines.put(origin, newPolyline);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_back) {
            eventController = new EventController(this);
            eventController.goBack();
        }

        if (v.getId() == R.id.txt_join) {
            txt_join.setEnabled(false);

            if (currUserId.equals(ownerId)) {
                // Owner deleting the event
                new AlertDialog.Builder(this)
                        .setTitle("Delete Event")
                        .setMessage("Are you sure you want to delete this event?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            FirebaseDatabase.getInstance().getReference("events").child(eventId)
                                    .removeValue()
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(this, "Event deleted", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(this, EventsPage.class));
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "Failed to delete event", Toast.LENGTH_SHORT).show();
                                        Log.e("DeleteError", e.getMessage());
                                        txt_join.setEnabled(true);
                                    });
                        })
                        .setNegativeButton("Cancel", (dialog, which) -> txt_join.setEnabled(true))
                        .setCancelable(false)
                        .show();
                return;
            }

            // Not owner – Join/Quit logic
            DatabaseReference usersRef = FirebaseDatabase.getInstance()
                    .getReference("events")
                    .child(eventId)
                    .child("users");

            usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    List<String> userList = new ArrayList<>();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        String userId = child.getValue(String.class);
                        if (userId != null) userList.add(userId);
                    }

                    if (!joined && !userList.contains(currUserId)) {
                        userList.add(currUserId);
                        usersRef.setValue(userList).addOnSuccessListener(unused -> {
                            txt_join.setText("Quit");
                            txt_join.setBackgroundColor(Color.parseColor("#CA2525"));
                            joined = true;
                            txt_join.setEnabled(true);
                        });
                    } else if (joined && userList.contains(currUserId)) {
                        userList.remove(currUserId);
                        usersRef.setValue(userList).addOnSuccessListener(unused -> {
                            txt_join.setText("Join");
                            txt_join.setBackgroundColor(Color.parseColor("#39e75f"));
                            joined = false;
                            txt_join.setEnabled(true);
                        });
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e("UserListError", "Database error: " + error.getMessage());
                    txt_join.setEnabled(true);
                }
            });
        }
    }
}
