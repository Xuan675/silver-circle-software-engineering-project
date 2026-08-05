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
import com.example.silvercirlcejava10.Models.Friend;
import com.example.silvercirlcejava10.Models.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FriendViewModel extends ViewModel {

    private final FirebaseRepository repository;
    private final MutableLiveData<List<Friend>> allFriends;
    private final MutableLiveData<List<Friend>> filteredUsers;
    private final MutableLiveData<String> friendStatus;
    private ArrayList<User> friends;
    private ArrayList<Friend> peer;

    // Constructor
    public FriendViewModel() {
        repository = new FirebaseRepository();;
        allFriends = new MutableLiveData<>();
        friends = new ArrayList<>();
        peer = new ArrayList<>();
        filteredUsers = new MutableLiveData<>();
        friendStatus = new MutableLiveData<>();
    }

    // Observe new friends
    public LiveData<List<Friend>> getFriends() {
        return allFriends;
    }

    // Observe queried users
    public LiveData<List<Friend>> getFilteredFriends() {
        return filteredUsers;
    }

    // Retrieve all users from the database
    public void fetchAllFriends(String currentUserId) {
        repository.retrieveAllUsers(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        User user = dataSnapshot.getValue(User.class);
                        String userId = dataSnapshot.getKey();
                        if (user != null && !currentUserId.equals(userId)) {
                            user.setUserId(userId);
                            retrieveImage(user, dataSnapshot);
                            friends.add(user);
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
        fetchFriends(currentUserId, friends);
    }

    // Retrieve all the friends from the database
    private void fetchFriends(String currentUserId, ArrayList<User> friends) {
        repository.listenToRealtimeUpdates("friends", snapshot -> {
            // Create a new list for this update instead of reusing the same list
            ArrayList<Friend> newFriends = new ArrayList<>();

            if (snapshot != null && snapshot.exists()) {
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    // The current user id
                    if (dataSnapshot.getKey().equals(currentUserId)) {
                        // Iterate through the current user id to fetch all friends
                        for (DataSnapshot data : dataSnapshot.getChildren()) {
                            Friend person = new Friend();
                            person.setMyID(dataSnapshot.getKey());
                            person.setFriendID(data.getKey());
                            person.setMessage((String) data.getValue());
                            Log.d("Friend List", "User found");
                            for (User user : friends) {
                                // User will be the sender
                                if (data.getKey().equals(user.getUserId())) {
                                    Log.d("Debug", "User found");
                                    person.setFriend(user);
                                }
                            }

                            newFriends.add(person);
                        }
                        // Break the outermost for loop
                        break;
                    }
                }
            }
            peer = newFriends;
            // Update observers with the friend lists
            allFriends.postValue(peer);

        });
    }

    // To display the list when queried by taking in a list of users to filter
    public void filterFriends(String text) {
        List<Friend> filteredList = new ArrayList<>();
        for (Friend person : peer){
            if (person.getFriend().getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(person);
            }
        }

        if (filteredList.isEmpty()){
            // You can notify the view about no results, but no Toast in ViewModel
            filteredUsers.postValue(new ArrayList<>());  // Empty list means no results
        }
        else
            filteredUsers.postValue(filteredList);
    }

    public void removeFriend(String currentUserId, String friendUserId) {
        repository.removeFriend(currentUserId, friendUserId, new OnCompleteListener() {
            @Override
            public void onComplete(@NonNull Task task) {
                // Unfriend successfully
                if (task.isSuccessful()) {
                    friendStatus.postValue("unfriend");
                }
                else {
                    friendStatus.postValue("Error:" + task.getException().getMessage());
                }
            }
        });
    }

//    // To retrieve user's profile picture from database
//    private void retrieveImage(User user, DataSnapshot dataSnapshot) {
//        DataSnapshot imageNode = dataSnapshot.child("profilepicture");
//        String profileImage = imageNode.getValue(String.class);
//        if (profileImage != null) {
//            Uri image = Uri.parse(profileImage);
//            user.setProfileImage(image);
//        }
//        Log.d("Profile", "Retrieve image from database");
//    }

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
