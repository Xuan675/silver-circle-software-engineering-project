package com.example.silvercirlcejava10.View;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.example.silvercirlcejava10.Adapters.EventsViewPagerAdapter;
import com.example.silvercirlcejava10.Controllers.EventController;
import com.example.silvercirlcejava10.Controllers.NavController;
import com.example.silvercirlcejava10.R;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.database.DatabaseReference;

public class EventsPage extends AppCompatActivity implements View.OnClickListener, NavigationBarView.OnItemSelectedListener {

    NavigationBarView nav;
    private NavController navController;
    private EventController eventController;
    private DatabaseReference databaseReference;
    long eventCount;
    TabLayout tabLayout;
    ViewPager2 viewPager2;
    EventsViewPagerAdapter eventsViewPagerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_events_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //-------------------------- Tab Layout --------------------------------------
        tabLayout = findViewById(R.id.tab_layout);
        viewPager2 = findViewById(R.id.viewPager_event);
        eventsViewPagerAdapter = new EventsViewPagerAdapter(this);
        viewPager2.setAdapter(eventsViewPagerAdapter);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Log.d("tab","tab selected");
                viewPager2.setCurrentItem(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                tabLayout.getTabAt(position).select();
            }
        });

        // ------------------------- Navigation Bar ------------------------------------------
        nav = findViewById(R.id.nav_bar);
        nav.setOnItemSelectedListener(this);
        nav.setSelectedItemId(R.id.shp_events);

        // Initialize the Navigation Controller
        navController = new NavController(this);
        eventController = new EventController(this);

        Button btn_newEvent = findViewById(R.id.btn_newEvent);
        btn_newEvent.setOnClickListener(this);

        Button btn_map = findViewById(R.id.btn_map);
        btn_map.setOnClickListener(this);

//        applyView();
    }

//    private void applyView() {
//        Log.d("applyViewEvent", "entered");
//        LinearLayout container = findViewById(R.id.container);
//        container.removeAllViews(); // Clear previous views
//
//        databaseReference = FirebaseDatabase.getInstance().getReference("events");
//        Log.d("applyViewEvent", "database referenced");
//        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
//            @Override
//            public void onDataChange(@NonNull DataSnapshot snapshot) {
//                for (DataSnapshot eventSnapshot : snapshot.getChildren()) {
//                    // Read event data
//                    String activity = eventSnapshot.child("activity").getValue(String.class);
//                    String locationName = eventSnapshot.child("locationName").getValue(String.class);
//                    String date = eventSnapshot.child("date").getValue(String.class);
//                    String time = eventSnapshot.child("time").getValue(String.class);
//                    double longitude = eventSnapshot.child("longtitude").getValue(Double.class);
//                    double latitude = eventSnapshot.child("latitude").getValue(Double.class);
//                    Log.d("applyViewEvent", "data retrieved");
//                    if (activity != null && locationName != null) {
//                        createEventBox(container, activity, locationName, date, time, longitude, latitude);
//                    }
//                }
//            }
//
//            @Override
//            public void onCancelled(@NonNull DatabaseError error) {
//                Log.e("Firebase", "Failed to read events", error.toException());
//            }
//        });
//    }
//
//    private void createEventBox(LinearLayout container, String activity, String locationName, String date, String time, double longitude, double latitude) {
//        // Parent LinearLayout for the event box
//        LinearLayout shapeLayout = new LinearLayout(this);
//        shapeLayout.setOrientation(LinearLayout.VERTICAL);
//        shapeLayout.setPadding(50, 50, 50, 50);
//        shapeLayout.setBackgroundResource(R.drawable.interest_page_round);
//        shapeLayout.setLayoutParams(new LinearLayout.LayoutParams(
//                LinearLayout.LayoutParams.MATCH_PARENT,
//                LinearLayout.LayoutParams.WRAP_CONTENT
//        ));
//
//        // Increase the fixed height of the event box to 600 pixels for proper fit.
//        LinearLayout.LayoutParams shapeParams = new LinearLayout.LayoutParams(
//                ViewGroup.LayoutParams.MATCH_PARENT,
//                600
//        );
//        shapeParams.setMargins(20, 20, 20, 20);
//        shapeLayout.setLayoutParams(shapeParams);
//
//        // Title TextView (Activity)
//        TextView titleText = new TextView(this);
//        titleText.setText(activity);
//        titleText.setTextSize(30f);
//        titleText.setTextColor(Color.BLACK);
//        titleText.setGravity(Gravity.CENTER);
//
//        // Location Name TextView
//        TextView locationText = new TextView(this);
//        locationText.setText(locationName);
//        locationText.setTextSize(16f);
//        locationText.setTextColor(Color.DKGRAY);
//        locationText.setGravity(Gravity.CENTER);
//
//        // Fixed height for buttons: convert 50dp to pixels
//        float scale = getResources().getDisplayMetrics().density;
//        int fixedHeightPx = (int) (50 * scale + 0.5f);
//
//        // Create "View Details" button
//        Button actionButton = new Button(this);
//        actionButton.setText("View Details");
//        actionButton.setTextSize(14f);
//        actionButton.setPadding(80, 20, 80, 20);
//        // Use the rounded drawable for button shape
//        actionButton.setBackgroundResource(R.drawable.blue_button);
//        actionButton.setTextColor(Color.WHITE);
//        // Set layout parameters with equal weight
//        LinearLayout.LayoutParams weightedParams = new LinearLayout.LayoutParams(0, fixedHeightPx, 1f);
//        actionButton.setLayoutParams(weightedParams);
//        actionButton.setOnClickListener(v -> {
//            Intent intent = new Intent(EventsPage.this, EventDetailsPage.class);
//            intent.putExtra("activity", activity);
//            intent.putExtra("locationName", locationName);
//            intent.putExtra("date", date);
//            intent.putExtra("time", time);
//            intent.putExtra("longitude", longitude);
//            intent.putExtra("latitude", latitude);
//            startActivity(intent);
//        });
//
//        // Create "Join" button using the same background drawable for consistent rounded shape
//        Button joinButton = new Button(this);
//        joinButton.setText("Join");
//        joinButton.setTextSize(14f);
//        joinButton.setPadding(80, 20, 80, 20);
//        joinButton.setBackgroundResource(R.drawable.blue_button);
//        // Tint the button to a dark green initially
//        joinButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#006400")));
//        joinButton.setTextColor(Color.WHITE);
//        // Set same layout parameters with equal weight
//        joinButton.setLayoutParams(new LinearLayout.LayoutParams(0, fixedHeightPx, 1f));
//
//        // Tag to track join state
//        joinButton.setTag("not_joined");
//        joinButton.setOnClickListener(v -> {
//            if ("not_joined".equals(joinButton.getTag())) {
//                joinButton.setText("Joined");
//                joinButton.setBackgroundTintList(ColorStateList.valueOf(Color.MAGENTA));
//                joinButton.setTag("joined");
//                Toast.makeText(EventsPage.this, "Successfully joined", Toast.LENGTH_SHORT).show();
//            } else {
//                joinButton.setText("Join");
//                joinButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#006400")));
//                joinButton.setTag("not_joined");
//            }
//        });
//
//        // Create a horizontal layout to contain the two buttons side by side
//        LinearLayout buttonLayout = new LinearLayout(this);
//        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
//        LinearLayout.LayoutParams buttonLayoutParams = new LinearLayout.LayoutParams(
//                LinearLayout.LayoutParams.MATCH_PARENT,
//                fixedHeightPx
//        );
//        buttonLayout.setLayoutParams(buttonLayoutParams);
//        // Add both buttons to this horizontal layout
//        buttonLayout.addView(actionButton);
//        buttonLayout.addView(joinButton);
//
//        // Add views to the event box layout
//        shapeLayout.addView(titleText);
//        shapeLayout.addView(locationText);
//        shapeLayout.addView(buttonLayout);  // Add horizontal button layout
//
//        // Add the event box to the container
//        container.addView(shapeLayout);
//    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.shp_home) {
            navController.navigateToHome();
        } else if (item.getItemId() == R.id.shp_interests) {
            navController.navigateToInterest();
        }
        return true;
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_newEvent) {
            eventController.viewNewEvent();
        }

        if (v.getId() == R.id.btn_map){
            eventController.viewEventMap();
        }
    }
}
