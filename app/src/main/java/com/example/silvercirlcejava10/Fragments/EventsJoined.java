package com.example.silvercirlcejava10.Fragments;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.silvercirlcejava10.Controllers.EventController;
import com.example.silvercirlcejava10.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.*;

public class EventsJoined extends Fragment {

    private LinearLayout container;
    private SearchView searchView;
    private DatabaseReference databaseReference;
    private EventController eventController;
    private List<Map<String, Object>> joinedEventList = new ArrayList<>();
    private String currentUserId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_events_joined, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        container = view.findViewById(R.id.container);
        searchView = view.findViewById(R.id.searchView);
        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Remove underline from SearchView
        int searchPlateId = searchView.getContext().getResources()
                .getIdentifier("android:id/search_plate", null, null);
        View searchPlate = searchView.findViewById(searchPlateId);
        if (searchPlate != null) {
            searchPlate.setBackgroundColor(Color.TRANSPARENT);
        }

        loadJoinedEvents();

        // Add search filter functionality
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterEvents(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterEvents(newText);
                return false;
            }
        });
    }

    private void loadJoinedEvents() {
        databaseReference = FirebaseDatabase.getInstance().getReference("events");

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                container.removeAllViews();
                joinedEventList.clear();

                for (DataSnapshot eventSnapshot : snapshot.getChildren()) {
                    String eventId = eventSnapshot.getKey();
                    List<String> users = (List<String>) eventSnapshot.child("users").getValue();

                    if (users != null && users.contains(currentUserId)) {
                        String activity = eventSnapshot.child("activity").getValue(String.class);
                        String locationName = eventSnapshot.child("locationName").getValue(String.class);
                        String date = eventSnapshot.child("date").getValue(String.class);
                        String month = eventSnapshot.child("month").getValue(String.class);
                        String year = eventSnapshot.child("year").getValue(String.class);
                        String timeHr = eventSnapshot.child("time_hr").getValue(String.class);
                        String timeMin = eventSnapshot.child("time_min").getValue(String.class);
                        Double longitude = eventSnapshot.child("longtitude").getValue(Double.class);
                        Double latitude = eventSnapshot.child("latitude").getValue(Double.class);
                        String description = eventSnapshot.child("description").getValue(String.class);
                        String ownerId = eventSnapshot.child("ownerID").getValue(String.class);

                        Map<String, Object> event = new HashMap<>();
                        event.put("eventId", eventId);
                        event.put("activity", activity);
                        event.put("locationName", locationName);
                        event.put("date", date);
                        event.put("month", month);
                        event.put("year", year);
                        event.put("time_hr", timeHr);
                        event.put("time_min", timeMin);
                        event.put("longtitude", longitude);
                        event.put("latitude", latitude);
                        event.put("description", description);
                        event.put("users", users);
                        event.put("ownerId", ownerId);

                        joinedEventList.add(event);

                        createEventBox(eventId, activity, locationName, date, month, year, timeHr, timeMin, longitude, latitude, description, ownerId);
                    }
                }

                if (joinedEventList.isEmpty()) {
                    showEmptyMessage("You have not joined any events yet.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error loading joined events", error.toException());
            }
        });
    }

    private void filterEvents(String query) {
        container.removeAllViews();
        String lowerQuery = query.toLowerCase().trim();

        for (Map<String, Object> event : joinedEventList) {
            String activity = (String) event.get("activity");
            String locationName = (String) event.get("locationName");
            String eventId = (String) event.get("eventId");

            if ((activity != null && activity.toLowerCase().contains(lowerQuery)) ||
                    (locationName != null && locationName.toLowerCase().contains(lowerQuery))) {

                createEventBox(
                        eventId,
                        activity,
                        locationName,
                        (String) event.get("date"),
                        (String) event.get("month"),
                        (String) event.get("year"),
                        (String) event.get("time_hr"),
                        (String) event.get("time_min"),
                        (Double) event.get("longtitude"),
                        (Double) event.get("latitude"),
                        (String) event.get("description"),
                        (String) event.get("ownerID")
                );
            }
        }

        if (container.getChildCount() == 0) {
            showEmptyMessage("No matching joined events found.");
        }
    }

    private void createEventBox(String eventId, String activity, String locationName, String date, String month, String year, String time_hr, String time_min, Double longitude, Double latitude, String description, String ownerId) {
        LinearLayout shapeLayout = new LinearLayout(requireContext());
        shapeLayout.setOrientation(LinearLayout.VERTICAL);
        shapeLayout.setPadding(50, 50, 50, 50);
        shapeLayout.setBackgroundResource(R.drawable.interest_page_round);

        LinearLayout.LayoutParams shapeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        shapeParams.setMargins(20, 20, 20, 20);
        shapeLayout.setLayoutParams(shapeParams);

        LinearLayout rowLayout = new LinearLayout(requireContext());
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        rowLayout.setGravity(Gravity.CENTER);

        TextView titleText = new TextView(requireContext());
        titleText.setText(activity);
        titleText.setTextSize(30f);
        titleText.setTextColor(Color.BLACK);
        titleText.setGravity(Gravity.CENTER);
        rowLayout.addView(titleText);
        // If owner, add the image
        if (currentUserId.equals(ownerId)) {
            ImageView starIcon = new ImageView(requireContext());
            starIcon.setImageResource(R.drawable.event_owner); // your PNG/SVG here
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            iconParams.width = 50;
            iconParams.height = 50;
            starIcon.setLayoutParams(iconParams);
            iconParams.setMargins(20, 0, 0, 0);
            rowLayout.addView(starIcon);
        }

        TextView locationText = new TextView(requireContext());
        locationText.setText("📍" + locationName);
        locationText.setTextSize(20f);
        locationText.setTextColor(Color.DKGRAY);
        locationText.setGravity(Gravity.CENTER);

        TextView dateTimeText = new TextView(requireContext());
        String dateTime = "🗓️ " + date + "/" + month + "/" + year + "  🕒 " + time_hr + ":" + time_min;
        dateTimeText.setText(dateTime);
        dateTimeText.setTextSize(20f);
        dateTimeText.setTextColor(Color.DKGRAY);
        dateTimeText.setGravity(Gravity.CENTER);

        float scale = getResources().getDisplayMetrics().density;
        int fixedHeightPx = (int) (35 * scale + 0.5f);

        Button detailsButton = new Button(requireContext());
        detailsButton.setText("View Details");
        detailsButton.setTextSize(14f);
        detailsButton.setPadding(80, 20, 80, 20);
        detailsButton.setBackgroundResource(R.drawable.blue_button);
        detailsButton.setTextColor(Color.WHITE);
        detailsButton.setLayoutParams(new LinearLayout.LayoutParams(0, fixedHeightPx, 1f));
        detailsButton.setOnClickListener(v -> {
            eventController = new EventController(getActivity());
            eventController.viewEventDetails(eventId, activity, locationName, date, month, year, time_hr, time_min, longitude, latitude, description, ownerId);
        });

        Button actionButton = new Button(requireContext());
        actionButton.setTextSize(14f);
        actionButton.setPadding(80, 20, 80, 20);
        actionButton.setBackgroundResource(R.drawable.blue_button);
        actionButton.setTextColor(Color.WHITE);
        actionButton.setLayoutParams(new LinearLayout.LayoutParams(0, fixedHeightPx, 1f));

        if (currentUserId.equals(ownerId)) {
            actionButton.setText("Delete");
            actionButton.setBackgroundTintList(ColorStateList.valueOf(Color.RED));
            actionButton.setOnClickListener(v -> showCancelDialog(eventId));
        } else {
            actionButton.setText("Quit");
            actionButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#CA2525")));
            actionButton.setOnClickListener(v -> {
                DatabaseReference eventRef = FirebaseDatabase.getInstance().getReference("events").child(eventId).child("users");
                eventRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<String> users = (List<String>) snapshot.getValue();
                        if (users != null && users.contains(currentUserId)) {
                            users.remove(currentUserId);
                            eventRef.setValue(users);
                            Toast.makeText(requireContext(), "You have quit the event.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("Firebase", "Error quitting event", error.toException());
                    }
                });
            });
        }

        LinearLayout buttonLayout = new LinearLayout(requireContext());
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams buttonRowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        buttonRowParams.setMargins(0, 30, 0, 0);
        buttonLayout.setLayoutParams(buttonRowParams);
        buttonLayout.setGravity(Gravity.CENTER_HORIZONTAL);

        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(0, fixedHeightPx, 1f);
        detailsParams.setMarginEnd(50);
        detailsButton.setLayoutParams(detailsParams);

        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(0, fixedHeightPx, 1f);
        actionButton.setLayoutParams(actionParams);

        buttonLayout.addView(detailsButton);
        buttonLayout.addView(actionButton);

        shapeLayout.addView(rowLayout);
        shapeLayout.addView(locationText);
        shapeLayout.addView(dateTimeText);
        shapeLayout.addView(buttonLayout);

        container.addView(shapeLayout);
    }

    private void showEmptyMessage(String message) {
        TextView emptyText = new TextView(requireContext());
        emptyText.setText(message);
        emptyText.setTextSize(18f);
        emptyText.setTextColor(Color.GRAY);
        emptyText.setGravity(Gravity.CENTER);
        container.addView(emptyText);
    }

    private void showCancelDialog(String eventId) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Cancel Event")
                .setMessage("Are you sure you want to cancel this event?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    FirebaseDatabase.getInstance().getReference("events").child(eventId)
                            .removeValue()
                            .addOnSuccessListener(aVoid ->
                                    Toast.makeText(requireContext(), "Event cancelled", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(requireContext(), "Failed to cancel event", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("No", null)
                .show();
    }
}