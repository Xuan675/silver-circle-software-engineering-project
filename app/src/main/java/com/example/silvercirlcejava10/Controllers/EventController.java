package com.example.silvercirlcejava10.Controllers;

import android.content.Context;
import android.content.Intent;

import com.example.silvercirlcejava10.View.EventDetailsPage;
import com.example.silvercirlcejava10.View.EventsMap;
import com.example.silvercirlcejava10.View.EventsPage;
import com.example.silvercirlcejava10.View.NewEventPage;

public class EventController {

    private final Context context;

    public EventController(Context context) {
        this.context = context;
    }

    public void openEventsPage() {
        Intent intent = new Intent(context, EventsPage.class);
        context.startActivity(intent);
    }

    public void viewEventDetails(String eventId, String activity, String locationName, String date, String month, String year, String timeHr, String timeMin, Double longitude, Double latitude, String description, String ownerID) {
        Intent intent = new Intent(context, EventDetailsPage.class);
        intent.putExtra("eventId", eventId);
        intent.putExtra("activity", activity);
        intent.putExtra("locationName", locationName);
        intent.putExtra("date", date);
        intent.putExtra("month", month);
        intent.putExtra("year", year);
        intent.putExtra("time_hr", timeHr);
        intent.putExtra("time_min", timeMin);
        intent.putExtra("description", description);
        intent.putExtra("longitude", longitude);
        intent.putExtra("latitude", latitude);
        intent.putExtra("ownerID", ownerID);
        context.startActivity(intent);
    }

    public void viewNewEvent() {
        Intent intent = new Intent(context, NewEventPage.class);
        context.startActivity(intent);
    }

    public void viewEventMap() {
        Intent intent = new Intent(context, EventsMap.class);
        context.startActivity(intent);
    }

    public void goBack() {
        Intent toEventsPage = new Intent(context, EventsPage.class);
        context.startActivity(toEventsPage);
    }

}
