package com.example.silvercirlcejava10.Data;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class UserLocationFetcher {
    public interface Callback {
        void onUserLocationFetched(double lat, double lon, String base64ProfilePicture);
        void onFailure(String message);
    }

    public static void fetchCurrentUserLocation(Callback callback) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        userRef.get().addOnSuccessListener(snapshot -> {
            Double lat = snapshot.child("latitude").getValue(Double.class);
            Double lon = snapshot.child("longitude").getValue(Double.class);
            String base64ProfilePicture = snapshot.child("profilepicture").getValue(String.class);
            Log.d("UserLocationFetcher", "Fetched base64ProfilePicture: " + base64ProfilePicture);
            if (lat != null && lon != null) {
                callback.onUserLocationFetched(lat, lon, base64ProfilePicture);
            } else {
                callback.onFailure("Latitude or longitude missing");
            }
        }).addOnFailureListener(e -> callback.onFailure("Database error"));
    }
}