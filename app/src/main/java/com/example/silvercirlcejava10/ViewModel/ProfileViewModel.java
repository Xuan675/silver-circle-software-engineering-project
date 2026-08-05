package com.example.silvercirlcejava10.ViewModel;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.silvercirlcejava10.Data.FirebaseRepository;
import com.example.silvercirlcejava10.Models.User;
import com.example.silvercirlcejava10.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileViewModel extends ViewModel {
    private final FirebaseRepository repository;
    private MutableLiveData<User> currentUser;
    private MutableLiveData<User> friendProfile;

    public ProfileViewModel() {
        this.repository = new FirebaseRepository();
        this.currentUser = new MutableLiveData<>();
        this.friendProfile = new MutableLiveData<>();
    }

    // Observe changes to the current user
    public LiveData<User> getCurrentUser() {
        return currentUser;
    }

    public LiveData<User> getFriendProfile() {
        return friendProfile;
    }

    // Fetch the info of the current user
    public void fetchCurrentUser(String currentUserId) {
        repository.retrieveAllUsers(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        User user = dataSnapshot.getValue(User.class);
                        String userId = dataSnapshot.getKey();
                        if (user != null && currentUserId.equals(userId)) {
                            user.setUserId(userId);
                            Log.d("Users", "User ID: " + userId);
                            retrieveImage(user, dataSnapshot);
                            retrieveInterest(user, dataSnapshot);
                            Log.d("Users", "Interest: " + user.getInterest());
                            currentUser.postValue(user);
                            Log.d("Users", "Friend: " + user.getName());
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("FirebaseError", error.getMessage());
            }
        });
    }

    public void fetchFriendProfile(String friendUserId) {
        repository.retrieveAllUsers(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        User user = dataSnapshot.getValue(User.class);
                        String userId = dataSnapshot.getKey();
                        if (user != null && friendUserId.equals(userId)) {
                            user.setUserId(userId);
                            retrieveImage(user, dataSnapshot);
                            retrieveInterest(user, dataSnapshot);
                            friendProfile.postValue(user);
                            Log.d("Users", "Friend: " + user.getName());
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("FirebaseError", error.getMessage());
            }
        });
    }

    // To retrieve user's interest from database
    private void retrieveInterest(User user, DataSnapshot dataSnapshot) {
        ArrayList<String> interests = new ArrayList<>();
        DataSnapshot interestNode = dataSnapshot.child("interests");
        for (DataSnapshot item : interestNode.getChildren()) {
            interests.add(item.getValue(String.class));
        }
        user.setInterest(interests);
        Log.d("Profile", "Retrieve interest from database");
    }

    // To retrieve user's profile picture from database
    private void retrieveImage(User user, DataSnapshot dataSnapshot) {
        DataSnapshot imageNode = dataSnapshot.child("profilepicture");
        String profileImage = imageNode.getValue(String.class);
        // Profile image is saved as Base 64
        if (profileImage != null) {
            // Confirm it is a Base 64 string
            if (profileImage.contains(",")) {
                profileImage = profileImage.split(",")[1];
            }
            // Decode Base 64 to bitmap to be loaded into imageView
            byte[] decodedBytes = Base64.decode(profileImage, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);

            user.setProfileImage(bitmap);
            }
        Log.d("Profile", "Retrieve image from database");
    }

}
