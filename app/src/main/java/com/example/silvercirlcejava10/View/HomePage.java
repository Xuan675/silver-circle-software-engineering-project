package com.example.silvercirlcejava10.View;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.*;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.silvercirlcejava10.Controllers.*;
import com.example.silvercirlcejava10.Data.*;
import com.example.silvercirlcejava10.Drawer.*;
import com.example.silvercirlcejava10.Models.Utils;
import com.example.silvercirlcejava10.R;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.google.android.material.navigation.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.*;

public class HomePage extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener, OnMapReadyCallback, GoogleMap.OnMarkerClickListener {

    private GoogleMap myMap;
    private NavController navController;
    private HomeController homeController;

    private int LOCATION_PERMISSION_REQUEST_CODE = 1;
    LatLng myLocation;
    private double currentRadius = 1.0;
    private double myLat = 0, myLon = 0;
    private boolean showSimilarInterestsOnly = false;
    private String currentUserProfileBase64 = null;
//    private LatLng myLocation = new LatLng(1.3527, 103.7039);
    private NavigationBarView nav;
    private Spinner radiusSpinner;
    private Button toggleInterestButton;
    private boolean isFirstZoom = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_page);
        applyWindowInsets();

        setupNavigationDrawer();
        setupNavigationBar();
        setupSpinnerAndButton();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        getLocationPermission();

        homeController = new HomeController(this);
    }

    private void applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupNavigationDrawer() {
        DrawerLayout drawerLayout = findViewById(R.id.drawer);
        NavigationView navigationView = findViewById(R.id.navigationView);

        findViewById(R.id.home_dp).setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        View headerView = navigationView.getHeaderView(0);
        View headerContainer = headerView.findViewById(R.id.header_container);
        ViewCompat.setOnApplyWindowInsetsListener(headerContainer, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    v.getPaddingLeft(),
                    systemBars.top,
                    v.getPaddingRight(),
                    v.getPaddingBottom()
            );
            return insets;
        });
        setupDrawerHeader(headerView);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.d_home) startActivity(new Intent(this, HomePage.class));
            else if (id == R.id.d_edit_profile) homeController.navigateToProfile();// startActivity(new Intent(this, ProfilePage.class));
            else if (id == R.id.d_friends) homeController.navigateToFriend(); //startActivity(new Intent(this, FriendsPage.class));
//             else if (id == R.id.d_edit_profile) {
//                 String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
//                 Intent intent = new Intent(this, ProfilePage.class);
//                 intent.putExtra("USER_ID", uid);
//                 intent.putExtra("SOURCE", "drawer");
//                 startActivity(intent);
//             }
//             else if (id == R.id.d_friends) startActivity(new Intent(this, FriendsPage.class));
            else if (id == R.id.d_share) shareApp();
            else if (id == R.id.d_contact) startActivity(new Intent(this, D_contact.class));
            else if (id == R.id.d_about) startActivity(new Intent(this, D_about.class));
            else if (id == R.id.btn_logout) logout();
            drawerLayout.closeDrawers();
            return true;
        });
    }

    private void setupDrawerHeader(View headerView) {
        ImageView profilePic = headerView.findViewById(R.id.d_header_dp);
        TextView nameText = headerView.findViewById(R.id.et_name_cp);
        TextView interestText = headerView.findViewById(R.id.et_name_interest);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (uid == null) {
            uid = FirebaseAuth.getInstance().getCurrentUser().getUid(); // fallback
        }
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);

        userRef.get().addOnSuccessListener(snapshot -> {
            String name = snapshot.child("name").getValue(String.class);
            String base64 = snapshot.child("profilepicture").getValue(String.class);
            nameText.setText(name != null ? name : "Unnamed");
            interestText.setText(buildInterestList(snapshot.child("interests")));
            if (base64 != null && !base64.isEmpty()) {
                byte[] decoded = Base64.decode(base64, Base64.DEFAULT);
                profilePic.setImageBitmap(BitmapFactory.decodeByteArray(decoded, 0, decoded.length));
            } else {
                profilePic.setImageResource(R.drawable.default_profile);
            }
        });
    }

    private String buildInterestList(DataSnapshot interestsSnap) {
        if (!interestsSnap.exists()) return "No interests";
        StringBuilder interestBuilder = new StringBuilder();
        for (DataSnapshot interest : interestsSnap.getChildren()) {
            String value = interest.getValue(String.class);
            if (value != null && !value.isEmpty()) interestBuilder.append(value).append(", ");
        }
        return interestBuilder.length() > 0 ? interestBuilder.substring(0, interestBuilder.length() - 2) : "No interests";
    }

    private void shareApp() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Share");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Download SilverCircle from the Play Store Now!");
        startActivity(Intent.createChooser(shareIntent, "Share using"));
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void setupNavigationBar() {
        nav = findViewById(R.id.nav_bar);
        nav.setOnItemSelectedListener(this);
        nav.setSelectedItemId(R.id.shp_home);
        navController = new NavController(this);
    }

    private void setupSpinnerAndButton() {
        radiusSpinner = findViewById(R.id.radius_spinner);
        toggleInterestButton = findViewById(R.id.btn_toggle_interest);
        String[] radiusOptions = {"0.5", "1.0", "1.5", "2.0", "3.0", "5.0"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, radiusOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        radiusSpinner.setAdapter(adapter);
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        currentRadius = prefs.getFloat("selected_radius", 0.5f);

        for (int i = 0; i < radiusOptions.length; i++) {
            if (Double.parseDouble(radiusOptions[i]) == currentRadius) {
                radiusSpinner.setSelection(i);
                break;
            }
        }

        toggleInterestButton.setOnClickListener(v -> {
            showSimilarInterestsOnly = !showSimilarInterestsOnly;
            toggleInterestButton.setText(showSimilarInterestsOnly ? "Show All Users" : "Show Similar Interests");
            refreshMap();
        });

        radiusSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentRadius = Double.parseDouble(radiusOptions[position]);

                getSharedPreferences("prefs", MODE_PRIVATE)
                        .edit()
                        .putFloat("selected_radius", (float) currentRadius)
                        .apply();

                refreshMap();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

    }

    private void refreshMap() {
        if (myMap != null && myLat != 0 && myLon != 0) {
            myMap.clear();
            showCurrentUserMarker();
            UserDataFetcher.fetchNearbyUsers(myLat, myLon, currentRadius, showSimilarInterestsOnly, myMap, HomePage.this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;
        myMap.setOnMarkerClickListener(this);
        myMap.getUiSettings().setZoomControlsEnabled(true);
        myMap.getUiSettings().setCompassEnabled(true);

        UserLocationFetcher.fetchCurrentUserLocation(new UserLocationFetcher.Callback() {
            @Override
            public void onUserLocationFetched(double lat, double lon, String base64ProfilePicture) {
                myLat = lat;
                myLon = lon;
                myLocation = new LatLng(lat, lon);
                currentUserProfileBase64 = base64ProfilePicture;
                showCurrentUserMarker();
                UserDataFetcher.fetchNearbyUsers(lat, lon, currentRadius, showSimilarInterestsOnly, myMap, HomePage.this);
            }
            @Override
            public void onFailure(String message) {
                Toast.makeText(HomePage.this, message, Toast.LENGTH_SHORT).show();
            }
        });

        myMap.setOnCameraIdleListener(() -> {
            if (myMap != null) {
                float currentZoom = myMap.getCameraPosition().zoom;

                if (currentZoom >= 10f && currentZoom <= 21f) {
                    getSharedPreferences("prefs", MODE_PRIVATE)
                            .edit()
                            .putFloat("map_zoom_level", currentZoom)
                            .apply();
                }
            }
        });
    }

    private void showCurrentUserMarker() {
        if (myLocation == null || myMap == null) return;

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        BitmapDescriptor icon = Utils.bitmapDescriptorFromVector(HomePage.this, R.drawable.user_location);
        myMap.addMarker(new MarkerOptions().position(myLocation).title("You").icon(icon)).setTag(uid);

        if (isFirstZoom) {
            SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
            float savedZoom = prefs.getFloat("map_zoom_level", 15f);

            // Clamp the zoom level for safety
            if (savedZoom < 10f || savedZoom > 21f) savedZoom = 15f;

            myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(myLocation, savedZoom));
            isFirstZoom = false;
        }
    }

    @Override
    public boolean onMarkerClick(@NonNull Marker marker) {
        Object tag = marker.getTag();
        if (tag != null) {
            homeController.viewFriendProfile(tag.toString(), "fromMap");
            return true;
        }
        return false;
    }

    private void getLocationPermission() {
        String[] permissions = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION};
        ActivityCompat.requestPermissions(this, permissions, LOCATION_PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults, int deviceId) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults, deviceId);

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            UserLocationFetcher.fetchCurrentUserLocation(new UserLocationFetcher.Callback() {
                @Override
                public void onUserLocationFetched(double lat, double lon, String base64ProfilePicture) {
                    myLat = lat;
                    myLon = lon;
                    myLocation = new LatLng(lat, lon);
                    currentUserProfileBase64 = base64ProfilePicture;

                    showCurrentUserMarker();
                    UserDataFetcher.fetchNearbyUsers(lat, lon, currentRadius, showSimilarInterestsOnly, myMap, HomePage.this);
                }

                @Override
                public void onFailure(String message) {
                    Toast.makeText(HomePage.this, "Failed to get location after permission", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(this, "Location permission denied!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.shp_interests) navController.navigateToInterest();
        else if (item.getItemId() == R.id.shp_events) navController.navigateToEvent();
        return true;
    }
}
