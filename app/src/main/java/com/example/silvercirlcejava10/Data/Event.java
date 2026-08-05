package com.example.silvercirlcejava10.Data;

import java.util.ArrayList;

public class Event {
    public String activity;
    public String date;
    public String month;
    public String year;
    public String time_min;
    public String time_hr;
    public String description;
    public double longtitude;
    public double latitude;
    public String locationName;
    public ArrayList<String> users = new ArrayList<>();
    public String ownerID;

    // Empty constructor required for Firebase
    public Event() {}

    public Event(String activity, String date, String month, String year, String time_hr, String time_min, String description, double longtitude, double latitude, String locationName, String ownerID) {
        this.activity = activity;
        this.date = date;
        this.month = month;
        this.year = year;
        this.time_hr = time_hr;
        this.time_min = time_min;
        this.description = description;
        this.longtitude = longtitude;
        this.latitude = latitude;
        this.locationName = locationName;
        this.ownerID = ownerID;
    }

    public void adduser(String userId){
        users.add(userId);
    }
}