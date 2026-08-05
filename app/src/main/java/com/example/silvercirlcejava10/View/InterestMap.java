package com.example.silvercirlcejava10.View;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.ImageButton;


import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.silvercirlcejava10.Controllers.InterestController;
import com.example.silvercirlcejava10.Data.Event;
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
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.CircularBounds;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.api.net.SearchNearbyRequest;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.maps.android.PolyUtil;
import com.google.maps.android.SphericalUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InterestMap extends AppCompatActivity implements OnMapReadyCallback, View.OnClickListener {

    private InterestController interestController;
    GoogleMap myMap;
    LatLng myLocation;
    String apiKey = "AIzaSyBDxPjAekG2MpIy_qEkNawf1r_IcQjmZw0";
    PlacesClient placesClient;
    List<LatLng> locations = new ArrayList<>();
    int search_radius = 3000;
    int num_of_results = 5;
    private Map<LatLng, Polyline> polylines = new HashMap<>();
    String travelMethod = "WALK"; //(DRIVE)
    String user2;
    LatLng user2Location;
    private DatabaseReference databaseReference;
    LatLng bestLocation = null;
    String bestLocationName;
    TextView txt_description;
    String activity;
    String currUserId;
    String user2Id;
//test

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_interest_map);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        interestController = new InterestController(this);
        currUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        Log.d("InterestMap", "currUserId: " + currUserId);



//      -------------------------------------- Map function calls -----------------------------------


        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users").child(currUserId);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Double lat = snapshot.child("latitude").getValue(Double.class);
                    Double lng = snapshot.child("longitude").getValue(Double.class);

                    if (lat != null && lng != null) {
                        myLocation = new LatLng(lat, lng);
                    } else {
                        myLocation = new LatLng(1.3527376206128572, 103.70389938354494);
                    }
                } else {
                    myLocation = new LatLng(1.3527376206128572, 103.70389938354494);
                }
                Log.d("InterestMap", "myLocation retrieved");
                Log.d("InterestMap", "lat: " + myLocation.latitude + ", lng: " + myLocation.longitude);
                continueMapLogic();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseError", "Failed to read data", error.toException());
            }
        });


    }

    private void continueMapLogic() {
        Log.d("InterestMap", "myLocation retrieved");
        Log.d("InterestMap", "lat: " + myLocation.latitude + ", lng: " + myLocation.longitude);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // Initialize Places SDK
        Places.initializeWithNewPlacesApiEnabled(getApplicationContext(), apiKey);
        placesClient = Places.createClient(this);

        Intent intent = getIntent();
        String description = intent.getStringExtra("description");
        user2 = intent.getStringExtra("username");
        double lat = intent.getDoubleExtra("latitude", 0.0);
        double lon = intent.getDoubleExtra("longitude", 0.0);
        user2Id = intent.getStringExtra("userID");
        user2Location = new LatLng(lat, lon);

        String location = getSearchKeyword(description);
        getNearbyLocation(location); // now safe to call
        activity = description;

        txt_description = findViewById(R.id.txt_description);
        txt_description.setOnClickListener(this);
        ImageButton btn_back = findViewById(R.id.btn_back);
        btn_back.setOnClickListener(this);

        findViewById(R.id.txt_add).setOnClickListener(v -> {
            interestController.viewNewEvent(bestLocationName, bestLocation, description);
        });
    }


    private String getSearchKeyword(String description) {
        switch (description) {
            case "Eating":
            case "eating":
                return "restaurant";
            case "Walking":
            case "walking":
                return "park";
            case "Reading":
            case "reading":
                return "library";
            case "Swimming":
            case "swimming":
                return "pool";
            default:
                return "park";
        }
    }

    //  ------------------------- Route Mapping and Display --------------------------------
    private void getNearbyLocation(String location) {
        Log.d("getNearbyLocation", "entered method, location: " + location);
        // Define a list of fields to include in the response for each returned place.
        List<Place.Field> placeFields = Arrays.asList(Place.Field.ID, Place.Field.DISPLAY_NAME);
        LatLng center = myLocation;
        CircularBounds circle = CircularBounds.newInstance(center, search_radius);

        // Define a list of types to include.
        List<String> includedTypes = Arrays.asList(location);
        Log.d("getNearbyLocation", "test1");
        // Use the builder to create a SearchNearbyRequest object.
        SearchNearbyRequest searchNearbyRequest =
                SearchNearbyRequest.builder(/* location restriction = */ circle, placeFields)
                        .setIncludedTypes(includedTypes)
                        .setMaxResultCount(num_of_results)
                        .build();
        Log.d("getNearbyLocation", "test2");
        // Call placesClient.searchNearby() to perform the search.
        // Define a response handler to process the returned List of Place objects.
        placesClient.searchNearby(searchNearbyRequest)
                .addOnSuccessListener(response -> {
                    List<Place> places = response.getPlaces();
                    Log.d("getNearbyLocatio", "response got");
                    if (places.isEmpty()) {
                        Log.d("getNearbyLocation", "No places found");
                        return;
                    }
//                    if (places.get(0).getLocation() == null) {
//                        Log.d("getNearbyLocation", "Place location is null");
//                        return;
//                    }
                    List<String> locationNames = new ArrayList<>();
                    Log.d("getNearbyLocation", "id: " + places.get(0).getId());
                    Log.d("getNearbyLocation", "size: " + String.valueOf(places.size()));
                    for (int i = 0; i < places.size(); i++) {
                        String name = places.get(i).getDisplayName();
                        Log.d("getNearbyLocation", "name: " + name);
                        if (name != null) {
                            locationNames.add(name);
                            Log.d("test", "name added to list");
                            getAddress(name);
                        }
                    }
                    Toast.makeText(this, "Nearby " + location, Toast.LENGTH_SHORT).show();
                    Log.d("test", "entering findNearestToBoth");
                    findNearestToBoth(myLocation, user2Location, locations, locationNames);
                });
    }

    //given the name of the place, coordinates are searched and marker displayed at location
    private void getAddress(String locationName) {
        Geocoder geocoder = new Geocoder(InterestMap.this);
        List<Address> addressList = null;
        try {
            addressList = geocoder.getFromLocationName(locationName, 1);
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (addressList.size() == 0) {
            return;
        }

        Address address = addressList.get(0);

        LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());
        locations.add(latLng);
        Log.d("getAddress", "lat: " + String.valueOf(latLng.latitude) + ", lat: " + String.valueOf(latLng.longitude));

    }

    private void addMarkerBasedOnName() {
//        int id;
//        id = R.drawable.default_profile_picture;
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users").child(user2Id);

        usersRef.get().addOnSuccessListener(snapshot -> {
            String base64 = snapshot.child("profilepicture").getValue(String.class);
            BitmapDescriptor icon;

            if (base64 != null && !base64.isEmpty()) {
                byte[] decoded = android.util.Base64.decode(base64, android.util.Base64.DEFAULT);
                Bitmap bitmap = android.graphics.BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
                icon = Utils.createProfileMarker(this, bitmap, 150); // bitmap overload
            } else {
                icon = Utils.createProfileMarker(this, R.drawable.default_profile, 150); // fallback
            }

            myMap.addMarker(new MarkerOptions()
                    .position(user2Location)
                    .title(user2)
                    .icon(icon));
        }).addOnFailureListener(e -> Log.e("InterestMap", "Error fetching user markers", e));
    }

    public void findNearestToBoth(LatLng location1, LatLng location2, List<LatLng> locations, List<String> locationNames) {
        if (locations == null || locationNames == null || locations.isEmpty()) {
            Log.d("findNearestToBoth", "Invalid input");
            return;
        }

        Log.d("findNearestToBoth", "Entered method");
        double minDifference = Double.MAX_VALUE;
        double minTotalDistance = Double.MAX_VALUE;

        // Iterate through the list to find the best location considering similarity and shortest distance
        for (int i = 0; i < locations.size(); i++) {
            LatLng candidate = locations.get(i);
            double distance1 = SphericalUtil.computeDistanceBetween(location1, candidate);
            double distance2 = SphericalUtil.computeDistanceBetween(location2, candidate);
            double difference = Math.abs(distance1 - distance2);
            double totalDistance = distance1 + distance2;

            // Prioritize the smallest difference, but also consider the shortest total distance
            if (totalDistance < minTotalDistance || (totalDistance == minTotalDistance && difference < minDifference)) {
                minTotalDistance = totalDistance;
                minDifference = difference;
                bestLocation = candidate;
                bestLocationName = locationNames.get(i);
            }
        }

        if (bestLocation == null) {
            Log.d("findNearestToBoth", "No suitable location found");
            return;
        }

        Log.d("findNearestToBoth", "Best location found");
        Log.d("bestLocation", "lat: " + bestLocation.latitude + ", lng: " + bestLocation.longitude);

        myMap.addMarker(new MarkerOptions()
                .position(bestLocation)
                .title(bestLocationName)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));

        addMarkerBasedOnName();
        txt_description.setText(activity + ", " + bestLocationName);
        txt_description.setTextSize(30);
        txt_description.setTextColor(Color.BLACK);
        txt_description.setGravity(1);

        List<LatLng> coordinates = new ArrayList<>();
        coordinates.add(myLocation);
        coordinates.add(user2Location);
        fetchRoutes(coordinates, bestLocation);

        myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(bestLocation, 14f));

    }


    private void fetchRoutes(List<LatLng> origins, LatLng destination) {
        String url = "https://routes.googleapis.com/directions/v2:computeRoutes";

        RequestQueue queue = Volley.newRequestQueue(this);

        // Loop over the origins and request routes for each
        for (int i = 0; i < origins.size(); i++) {
            LatLng origin = origins.get(i);
            int routeColor = (i == 0) ? Color.BLUE : Color.RED; // Blue for first origin, Red for second origin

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
                    response -> drawRoute(response, origin, routeColor), // Pass origin and color to track routes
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
    }

    private void drawRoute(JSONObject response, LatLng origin, int color) {
        try {
            JSONArray routes = response.getJSONArray("routes");
            if (routes.length() > 0) {
                String encodedPolyline = routes.getJSONObject(0).getJSONObject("polyline").getString("encodedPolyline");
                List<LatLng> decodedPath = PolyUtil.decode(encodedPolyline);

                // Remove previous route if exists (only if needed)
                if (polylines.containsKey(origin)) {
                    polylines.get(origin).remove();
                }

                // Add the new polyline with the specified color
                Polyline newPolyline = myMap.addPolyline(new PolylineOptions()
                        .addAll(decodedPath)
                        .color(color)  // Set the color of the polyline
                        .width(10));

                // Store reference to polyline for future removal
                polylines.put(origin, newPolyline);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }


//  ---------------------------------------------------------------------------------------


    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
//        myMap = googleMap;
//        BitmapDescriptor icon = Utils.bitmapDescriptorFromVector(this, R.drawable.user_location);
//        myMap.addMarker(new MarkerOptions()
//                .position(myLocation)
//                .title("Current Location")
//                .icon(icon));
//        myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(myLocation, 15f));
//
//        myMap.getUiSettings().setZoomControlsEnabled(true);
//        myMap.getUiSettings().setCompassEnabled(true);
        myMap = googleMap;


        BitmapDescriptor icon = Utils.bitmapDescriptorFromVector(InterestMap.this, R.drawable.user_location);
        myMap.addMarker(new MarkerOptions()
                .position(myLocation)
                .title("Current Location")
                .icon(icon));

        myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(myLocation, 15f));
        myMap.getUiSettings().setZoomControlsEnabled(true);
        myMap.getUiSettings().setCompassEnabled(true);
    }


    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_back) {
            interestController.goBack();
//            Intent toInterestPage = new Intent(InterestMap.this, InterestsPage.class);
//            startActivity(toInterestPage);
        }
    }

}