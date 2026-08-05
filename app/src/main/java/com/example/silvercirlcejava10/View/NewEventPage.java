package com.example.silvercirlcejava10.View;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import com.example.silvercirlcejava10.Controllers.EventController;
import com.example.silvercirlcejava10.Controllers.InterestController;
import com.example.silvercirlcejava10.Data.Event;
import com.example.silvercirlcejava10.R;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.libraries.places.api.Places;

import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Arrays;


public class NewEventPage extends AppCompatActivity implements View.OnClickListener {

    PlacesClient placesClient;
    EditText edtTxt_activity;
    EditText edtTxt_date;
    EditText edtTxt_month;
    EditText edtTxt_year;
    EditText edtTxt_timeMin;
    EditText edtTxt_timeHr;
    EditText edtTxt_description;
    String locationName = "";
    LatLng locationLatLng;
    private DatabaseReference databaseReference;
    Boolean from_interest = false;
    private InterestController interestController;
    private EventController eventController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_new_event_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        interestController = new InterestController(this);
        eventController = new EventController(this);


//      ------------------Auto complete google search---------------------------------------
        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), "AIzaSyBDxPjAekG2MpIy_qEkNawf1r_IcQjmZw0");
        }
        // Initialize the AutocompleteSupportFragment.
        AutocompleteSupportFragment autocompleteFragment = (AutocompleteSupportFragment)
                getSupportFragmentManager().findFragmentById(R.id.auto_location);

        // Specify the types of place data to return.
        autocompleteFragment.setPlaceFields(Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.LAT_LNG));
        autocompleteFragment.setCountries("SG");

        Intent intent = getIntent();
        if (intent.hasExtra("location")){
            from_interest = true;
            Log.d("NewEvent", "data being retrieved");
            locationName = intent.getStringExtra("location");
            double longitude = intent.getDoubleExtra("location_longitude", 0.0);
            double latitude = intent.getDoubleExtra("location_latitude", 0.0);
            locationLatLng = new LatLng(latitude, longitude);
            Log.d("NewEvent","set autocomplete: " + locationName);
            autocompleteFragment.setText(locationName);
        }

        // Set up a PlaceSelectionListener to handle the response.
        autocompleteFragment.setOnPlaceSelectedListener(new PlaceSelectionListener() {
            @Override
            public void onPlaceSelected(@NonNull Place place) {
                // TODO: Get info about the selected place.
                locationName = place.getName();
                locationLatLng = place.getLatLng();
                Log.i(TAG, "Place: " + place.getName() + ", " + place.getId());
            }


            @Override
            public void onError(@NonNull Status status) {
                // TODO: Handle the error.
                Log.i(TAG, "An error occurred: " + status);
            }
        });

//      --------------------------------------------------------------------------------------------

        Button btn_cancel = findViewById(R.id.btn_cancel);
        btn_cancel.setOnClickListener(this);

        Button btn_newEvent = findViewById(R.id.btn_createEvent);
        btn_newEvent.setOnClickListener(this);

        edtTxt_activity = findViewById(R.id.edtTxt_activity);
        edtTxt_activity.setOnClickListener(this);

        edtTxt_date = findViewById(R.id.edtTxt_date);
        edtTxt_date.setOnClickListener(this);

        edtTxt_month = findViewById(R.id.edtTxt_month);
        edtTxt_month.setOnClickListener(this);

        edtTxt_year = findViewById(R.id.edtTxt_year);
        edtTxt_year.setOnClickListener(this);

        edtTxt_timeMin = findViewById(R.id.edtTxt_timeMin);
        edtTxt_timeMin.setOnClickListener(this);

        edtTxt_timeHr = findViewById(R.id.edtTxt_timeHr);
        edtTxt_timeHr.setOnClickListener(this);

        edtTxt_description = findViewById(R.id.edtTxt_description);
        edtTxt_description.setOnClickListener(this);

        if (from_interest){
            String event = intent.getStringExtra("description");
            edtTxt_activity.setText(event);
        }

    }


    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_cancel){
            if (from_interest){
                interestController.goBack();
//                Intent intent = new Intent(NewEventPage.this, InterestsPage.class);
//                startActivity(intent);
            }
            else {
                eventController.goBack();
//                Intent intent = new Intent(NewEventPage.this, EventsPage.class);
//                startActivity(intent);
            }

        }

        if (v.getId() == R.id.btn_createEvent){
            String activity = edtTxt_activity.getText().toString();
            String date = edtTxt_date.getText().toString();
            String month = edtTxt_month.getText().toString();
            String year = edtTxt_year.getText().toString();
            String time_min = edtTxt_timeMin.getText().toString();
            String time_hr = edtTxt_timeHr.getText().toString();
            String description = edtTxt_description.getText().toString();

            if (activity.isEmpty()){
                Toast.makeText(this, "Enter a valid activity", Toast.LENGTH_SHORT).show();
            }

            else if (locationName.isEmpty()){
                Toast.makeText(this, "Enter a valid location", Toast.LENGTH_SHORT).show();
            }

            else if (date.isEmpty()){
                Toast.makeText(this, "Enter a valid date", Toast.LENGTH_SHORT).show();
            }

            else if (Integer.parseInt(date) < 1 || Integer.parseInt(date) > 31){
                Toast.makeText(this, "Enter a valid date", Toast.LENGTH_SHORT).show();
            }

            else if (month.isEmpty()){
                Toast.makeText(this, "Enter a valid month", Toast.LENGTH_SHORT).show();
            }

            else if (Integer.parseInt(month) < 1 || Integer.parseInt(month) > 12){
                Toast.makeText(this, "Enter a valid month", Toast.LENGTH_SHORT).show();
            }

            else if (year.isEmpty()){
                Toast.makeText(this, "Enter a valid year", Toast.LENGTH_SHORT).show();
            }

            else if (Integer.parseInt(year) < 2025 || Integer.parseInt(year) > 2026){
                Toast.makeText(this, "Enter a valid year", Toast.LENGTH_SHORT).show();
            }

            else if (time_hr.isEmpty() || time_min.isEmpty()){
                Toast.makeText(this, "Enter a valid time", Toast.LENGTH_SHORT).show();
            }

            else if (Integer.parseInt(time_min) < 0 || Integer.parseInt(time_min) > 59 ||
                    Integer.parseInt(time_hr) < 0 || Integer.parseInt(time_hr) > 23){
                Toast.makeText(this, "Enter a valid time", Toast.LENGTH_SHORT).show();
            }

            else if (description.isEmpty()){
                Toast.makeText(this, "Enter a valid description", Toast.LENGTH_SHORT).show();
            }


            else{
                databaseReference = FirebaseDatabase.getInstance().getReference("events");
                String eventID = databaseReference.push().getKey();
                String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
//                Event newEvent = new Event(edtTxt_activity.getText().toString(), edtTxt_date.getText().toString(), edtTxt_time.getText().toString(),
//                        locationLatLng.longitude, locationLatLng.latitude, locationName);
                Event newEvent = new Event(activity, date, month, year, time_hr, time_min,
                        description,locationLatLng.longitude,
                        locationLatLng.latitude, locationName, currentUserId);

                newEvent.adduser(currentUserId);
                databaseReference.child(eventID).setValue(newEvent)
                        .addOnSuccessListener(aVoid -> Log.d("Firebase", "Event added successfully"))
                        .addOnFailureListener(e -> Log.e("Firebase", "Failed to add event", e));
                Toast.makeText(NewEventPage.this, "Event added", Toast.LENGTH_SHORT).show();

                if (from_interest){
                    interestController.goBack();
//                    Intent toInterestPage = new Intent(NewEventPage.this, InterestsPage.class);
//                    startActivity(toInterestPage);
                }
                else {
                    eventController.goBack();
//                    Intent toEventPage = new Intent(NewEventPage.this, EventsPage.class);
//                    startActivity(toEventPage);
                }
            }
        }
    }
}