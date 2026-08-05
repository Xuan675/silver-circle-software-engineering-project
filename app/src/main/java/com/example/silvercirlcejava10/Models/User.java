package com.example.silvercirlcejava10.Models;

import android.graphics.Bitmap;
import java.util.List;

public class User {
    private String userId;
    private String name;
    private String email;
    private String gender;
    private String phone;
    private double longitude;
    private double latitude;
    private List<String> interest;
    private Bitmap profileImage;

    // Empty constructor required for Firebase
    public User() {
    }

    public User(String name, String email, String gender, String phone, double longitude, double latitude) {
        this.name = name;
        this.email = email;
        this.gender = gender;
        this.phone = phone;
        this.longitude = longitude;
        this.latitude = latitude;
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<String> getInterest() {
        return interest != null ? interest : java.util.Collections.emptyList();
    }

    public void setInterest(List<String> interest) {
        this.interest = interest;
    }

    public Bitmap getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(Bitmap profileImage) {
        this.profileImage = profileImage;
    }

    public double getLongitude() {return longitude;}

    public void setLongitude(double longitude) {this.longitude = longitude;}

    public double getLatitude() {return latitude;}

    public void setLatitude(double latitude) {this.latitude = latitude;}
}
