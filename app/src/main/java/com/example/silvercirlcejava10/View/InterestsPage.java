package com.example.silvercirlcejava10.View;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.silvercirlcejava10.Controllers.InterestController;
import com.example.silvercirlcejava10.Controllers.NavController;
import com.example.silvercirlcejava10.R;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InterestsPage extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {

    NavigationBarView nav;
    private NavController navController;
    private InterestController interestController;
    private String globalDescription = "";
    List<String> userList = new ArrayList<>();
    List<String> descriptionList = new ArrayList<>();
    private Map<String, String> userProfiles = new HashMap<>();
    private DatabaseReference databaseReference;
    private SearchView searchView;
    private List<String> filteredUserList = new ArrayList<>();
    private List<String> filteredDescriptionList = new ArrayList<>();
    private List<Double> longitudeList = new ArrayList<>();
    private List<Double> latitudeList = new ArrayList<>();
    String currentUserID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_interests_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

//      ------------------------- Navigation Bar ------------------------------------------
        nav = findViewById(R.id.nav_bar);
        nav.setOnItemSelectedListener(this);
        nav.setSelectedItemId(R.id.shp_interests);

        // Initialize the Navigation Controller
        navController = new NavController(this);
        interestController = new InterestController(this);
//      ----------------------------------------------------------------

//      --------- firebase retrieval----------------
//      - Retrieve the users that are nearby
//      - Get the interests database
//      - From interests db, check if their name is in nearby and display name and common interest
//      - Go on to the next interest in 'interest' db if not found
//      - If no similar interest, display "No common interest"
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        currentUserID = FirebaseAuth.getInstance().getCurrentUser().getUid();

        usersRef.child(currentUserID).get().addOnSuccessListener(currentUserSnapshot -> {
            List<String> currentUserInterests = new ArrayList<>();
            for (DataSnapshot interestSnap : currentUserSnapshot.child("interests").getChildren()) {
                String interest = interestSnap.getValue(String.class);
                if (interest != null) {
                    currentUserInterests.add(interest);
                }
            }

            usersRef.get().addOnSuccessListener(allUsersSnapshot -> {
                for (DataSnapshot userSnap : allUsersSnapshot.getChildren()) {
                    String uid = userSnap.getKey();
                    if (uid.equals(currentUserID)) continue; // Skip self

                    String name = userSnap.child("name").getValue(String.class);
                    Double lat = userSnap.child("latitude").getValue(Double.class);
                    Double lon = userSnap.child("longitude").getValue(Double.class);

                    // Create a hash map to store the username and the uid
                    userProfiles.put(name, uid);

                    if (lat == null || lon == null) continue; // Skip if missing location

                    List<String> otherUserInterests = new ArrayList<>();
                    for (DataSnapshot interestSnap : userSnap.child("interests").getChildren()) {
                        String interest = interestSnap.getValue(String.class);
                        if (interest != null) {
                            otherUserInterests.add(interest);
                        }
                    }

                    String commonInterest = null;
                    for (String interest : currentUserInterests) {
                        if (otherUserInterests.contains(interest)) {
                            commonInterest = interest;
                            break; // Stop after finding the first match
                        }
                    }

                    if (commonInterest != null) {
                        // ✅ This user has exactly ONE reported common interest
                        Log.d("MATCH", "User: " + name + ", Lat: " + lat + ", Lon: " + lon + ", Common Interest: " + commonInterest);
                        // You can also create an object and add to a list
                        userList.add(name);
                        descriptionList.add(commonInterest);
                        longitudeList.add(lon);
                        latitudeList.add(lat);

                    }
                }
                Log.d("size","size of userList: " + userList.size());
                Log.d("size","size of descriptionList: " + descriptionList.size());
                applyView();
            });
        });

//      ------------------- Search Bar ---------------------------
        searchView = findViewById(R.id.searchView);

        int searchPlateId = searchView.getContext().getResources()
                .getIdentifier("android:id/search_plate", null, null);
        View searchPlate = searchView.findViewById(searchPlateId);
        if (searchPlate != null) {
            searchPlate.setBackgroundColor(Color.TRANSPARENT);
        }

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterList(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterList(newText);
                return true;
            }
        });
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterList(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterList(newText);
                return true;
            }
        });
    }


    private void applyView() {
        filteredUserList = new ArrayList<>(userList);
        filteredDescriptionList = new ArrayList<>(descriptionList);
        applyFilteredView();  // Load the initial list
    }

    private void filterList(String query) {
        filteredUserList.clear();
        filteredDescriptionList.clear();

        for (int i = 0; i < userList.size(); i++) {
            if (userList.get(i).toLowerCase().contains(query.toLowerCase()) ||
                    descriptionList.get(i).toLowerCase().contains(query.toLowerCase())) {
                filteredUserList.add(userList.get(i));
                filteredDescriptionList.add(descriptionList.get(i));
            }
        }

        applyFilteredView(); // Refresh UI
    }

    private void applyFilteredView() {
        LinearLayout container = findViewById(R.id.container);
        container.removeAllViews(); // Clear old views

        for (int i = 0; i < filteredUserList.size(); i++) {
            final String item = filteredUserList.get(i);
            final String description = filteredDescriptionList.get(i);
            final double longitude = longitudeList.get(i);
            final double latitude = latitudeList.get(i);
            String userId = userProfiles.get(item);

            LinearLayout shapeLayout = new LinearLayout(this);
            shapeLayout.setOrientation(LinearLayout.VERTICAL);
            shapeLayout.setPadding(50, 50, 50, 50);
            shapeLayout.setBackgroundResource(R.drawable.interest_page_round);
            LinearLayout.LayoutParams shapeParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            shapeParams.setMargins(20, 20, 20, 20); // Adds spacing between boxes
            shapeLayout.setLayoutParams(shapeParams);

            TextView titleText = new TextView(this);
            titleText.setText(description);
            titleText.setTextSize(30f);
            titleText.setTextColor(Color.BLACK);
            titleText.setGravity(Gravity.CENTER);

            TextView descriptionText = new TextView(this);
            descriptionText.setText("\uD83D\uDC64 " + item);
            descriptionText.setTextSize(20f);
            descriptionText.setTextColor(Color.DKGRAY);
            descriptionText.setGravity(Gravity.CENTER);

            float scale = getResources().getDisplayMetrics().density;
            int fixedHeightPx = (int) (35 * scale + 0.5f);

            Button viewButton = new Button(this);
            viewButton.setText("Recommendation");
            viewButton.setTextSize(13f);
            viewButton.setPadding(80, 20, 80, 20);
            viewButton.setBackgroundResource(R.drawable.blue_button);
            viewButton.setTextColor(Color.WHITE);
            viewButton.setLayoutParams(new LinearLayout.LayoutParams(0, fixedHeightPx, 1f));
            viewButton.setOnClickListener(v -> {
                globalDescription = description;
                Toast.makeText(this, globalDescription, Toast.LENGTH_SHORT).show();
                interestController.viewInterestMap(userId, description, item, longitude, latitude);
            });


            // Create "View Details" button
            Button actionButton = new Button(this);
            actionButton.setText("View Profile");
            actionButton.setTextSize(14f);
            actionButton.setPadding(80, 20, 80, 20);
            actionButton.setBackgroundResource(R.drawable.blue_button);
            actionButton.setTextColor(Color.WHITE);
            actionButton.setBackgroundTintList(ColorStateList.valueOf(Color.GRAY));
            actionButton.setLayoutParams(new LinearLayout.LayoutParams(0, fixedHeightPx, 1f));

            actionButton.setOnClickListener(v -> {
                interestController.viewFriendProfile(userId, "InterestsPage");
            });

            LinearLayout buttonLayout = new LinearLayout(this);
            buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams buttonRowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            buttonRowParams.setMargins(0, 30, 0, 0); // Optional: space above button row
            buttonLayout.setLayoutParams(buttonRowParams);
            buttonLayout.setGravity(Gravity.CENTER_HORIZONTAL);

            LinearLayout.LayoutParams viewBtnParams = new LinearLayout.LayoutParams(0, fixedHeightPx, 1f);
            viewBtnParams.setMarginEnd(50);  // Add horizontal spacing
            viewButton.setLayoutParams(viewBtnParams);

            LinearLayout.LayoutParams profileBtnParams = new LinearLayout.LayoutParams(0, fixedHeightPx, 1f);
            actionButton.setLayoutParams(profileBtnParams);

            buttonLayout.addView(viewButton);
            buttonLayout.addView(actionButton);

            shapeLayout.addView(titleText);
            shapeLayout.addView(descriptionText);
            shapeLayout.addView(buttonLayout);
            container.addView(shapeLayout);
        }
    }



    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        if (item.getItemId() == R.id.shp_home){
//            Intent toInterestsPage = new Intent(InterestsPage.this, HomePage.class);
//            startActivity(toInterestsPage);
            navController.navigateToHome();
        }

        else if (item.getItemId() == R.id.shp_events){
//            Intent toEventsPage = new Intent(InterestsPage.this, EventsPage.class);
//            startActivity(toEventsPage);
            navController.navigateToEvent();
        }

        return true;
    }


}