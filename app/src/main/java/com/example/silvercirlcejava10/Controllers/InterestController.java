package com.example.silvercirlcejava10.Controllers;


import android.content.Context;
import android.content.Intent;

import com.example.silvercirlcejava10.View.InterestMap;
import com.example.silvercirlcejava10.View.InterestsPage;
import com.example.silvercirlcejava10.View.NewEventPage;
import com.example.silvercirlcejava10.View.ProfilePage;
import com.google.android.gms.maps.model.LatLng;

public class InterestController {

    private final Context context;

    public InterestController(Context context) {
        this.context = context;
    }

    public void openInterestsPage() {
        Intent intent = new Intent(context, InterestsPage.class);
        context.startActivity(intent);
    }

    public void viewInterestMap(String userID, String description, String item, Double longitude, Double latitude) {
        Intent toInterestMap = new Intent(context, InterestMap.class);
        toInterestMap.putExtra("description", description);
        toInterestMap.putExtra("username", item);
        toInterestMap.putExtra("longitude", longitude);
        toInterestMap.putExtra("latitude", latitude);
        toInterestMap.putExtra("userID", userID);
        context.startActivity(toInterestMap);
    }

    public void viewNewEvent(String bestLocationName, LatLng bestLocation, String description) {
        Intent toNewEventsPage = new Intent(context, NewEventPage.class);
        toNewEventsPage.putExtra("location", bestLocationName);
        toNewEventsPage.putExtra("location_longitude", bestLocation.longitude);
        toNewEventsPage.putExtra("location_latitude", bestLocation.latitude);
        toNewEventsPage.putExtra("description", description);
        context.startActivity(toNewEventsPage);
    }

    public void viewFriendProfile(String userId, String sourceContext) {
        Intent intent = new Intent(context, ProfilePage.class);
        intent.putExtra("USER_ID", userId);
        intent.putExtra("CONTEXT", sourceContext);
        context.startActivity(intent);
    }

    public void goBack() {
        Intent toInterestPage = new Intent(context, InterestsPage.class);
        context.startActivity(toInterestPage);
    }
}
