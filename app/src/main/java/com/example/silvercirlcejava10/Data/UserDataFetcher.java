package com.example.silvercirlcejava10.Data;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;

import com.example.silvercirlcejava10.Models.Utils;
import com.example.silvercirlcejava10.R;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserDataFetcher {

    public interface InterestCallback {
        void onFetched(List<String> interests);

        void onError(String error);
    }

    public interface UsersSnapshotCallback {
        void onFetched(DataSnapshot snapshot);

        void onError(String error);
    }

    public static void fetchCurrentUserInterests(InterestCallback callback) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);

        userRef.child("interests").get().addOnSuccessListener(snapshot -> {
            List<String> interests = new ArrayList<>();
            for (DataSnapshot item : snapshot.getChildren()) {
                String interest = item.getValue(String.class);
                if (interest != null) interests.add(interest);
            }
            callback.onFetched(interests);
        }).addOnFailureListener(e -> {
            Log.e("UserDataFetcher", "Failed to fetch interests", e);
            callback.onError("Could not fetch interests");
        });
    }

    public static void fetchAllUsers(UsersSnapshotCallback callback) {
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");

        usersRef.get().addOnSuccessListener(snapshot -> {
            callback.onFetched(snapshot);
        }).addOnFailureListener(e -> {
            Log.e("UserDataFetcher", "Failed to fetch users", e);
            callback.onError("Could not fetch users");
        });
    }

    public static void fetchNearbyUsers(double myLat, double myLon, double radius,
                                        boolean filterByInterest, GoogleMap map, Context context) {
        String currentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        fetchCurrentUserInterests(new InterestCallback() {
            @Override
            public void onFetched(List<String> currentUserInterests) {
                Set<String> interestSet = new HashSet<>(currentUserInterests);

                fetchAllUsers(new UsersSnapshotCallback() {
                    @Override
                    public void onFetched(DataSnapshot snapshot) {
                        for (DataSnapshot userSnap : snapshot.getChildren()) {
                            String uid = userSnap.getKey();
                            if (uid == null || uid.equals(currentUid)) continue;

                            Double lat = userSnap.child("latitude").getValue(Double.class);
                            Double lon = userSnap.child("longitude").getValue(Double.class);
                            String name = userSnap.child("name").getValue(String.class);

                            if (lat == null || lon == null || name == null) continue;

                            double distance = DistanceCalculator.calculateDistance(myLat, myLon, lat, lon);
                            if (distance > radius) continue;

                            if (filterByInterest) {
                                boolean shared = false;
                                for (DataSnapshot interestSnap : userSnap.child("interests").getChildren()) {
                                    String otherInterest = interestSnap.getValue(String.class);
                                    if (interestSet.contains(otherInterest)) {
                                        shared = true;
                                        break;
                                    }
                                }
                                if (!shared) continue;
                            }

                            LatLng pos = new LatLng(lat, lon);
                            String base64 = userSnap.child("profilepicture").getValue(String.class);
                            BitmapDescriptor icon;

                            if (base64 != null && !base64.isEmpty()) {
                                byte[] decoded = Base64.decode(base64, Base64.DEFAULT);
                                Bitmap bitmap = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
                                icon = Utils.createProfileMarker(context, bitmap, 150);
                            } else {
                                icon = Utils.createProfileMarker(context, R.drawable.default_profile, 150);
                            }

                            MarkerOptions marker = new MarkerOptions()
                                    .position(pos)
                                    .title(name)
                                    .icon(icon);

                            map.addMarker(marker).setTag(uid);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        Log.e("UserDataFetcher", "Error fetching users: " + error);
                    }
                });
            }

            @Override
            public void onError(String error) {
                Log.e("UserDataFetcher", "Error fetching interests: " + error);
            }
        });
    }
}