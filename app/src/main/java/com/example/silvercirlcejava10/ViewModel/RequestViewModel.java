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
import com.example.silvercirlcejava10.Models.Request;
import com.example.silvercirlcejava10.Models.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class RequestViewModel extends ViewModel {

    private final FirebaseRepository repository;
    // For friend requests
    private final MutableLiveData<List<Request>> allRequests;
    private final MutableLiveData<List<Request>> filteredRequests;
    private final MutableLiveData<String> requestStatus;
    private ArrayList<Request> requests;
    private ArrayList<User> friends;

    // Constructor
    public RequestViewModel() {
        repository = new FirebaseRepository();
        allRequests = new MutableLiveData<>();
        requests = new ArrayList<>();
        filteredRequests = new MutableLiveData<>();
        friends = new ArrayList<>();
        requestStatus = new MutableLiveData<>();
    }

    // Observe new requests
    public LiveData<List<Request>> getRequests() {
        return allRequests;
    }

    // Observe queried users
    public LiveData<List<Request>> getFilteredRequests() {
        return filteredRequests;
    }

    // Observe friend requests
    public LiveData<String> getRequestStatus() {
        return requestStatus;
    }

    // Retrieve all users from the database
    public void fetchAllRequests(String currentUserId) {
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
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("FirebaseError", error.getMessage());
            }
        });
        fetchRequests(currentUserId, friends);
    }


    // Fetch all friend requests from the database
    private void fetchRequests(String currentUserId, ArrayList<User> friends) {
        repository.listenToRealtimeUpdates("requests", snapshot -> {

            // Create a new list for this update instead of reusing the same list
            ArrayList<Request> newRequests = new ArrayList<>();

            if (snapshot != null && snapshot.exists()) {
                for (DataSnapshot sender : snapshot.getChildren()) {
                    String senderId = sender.getKey();
                    Log.d("DEBUG", "Sender: " + senderId);
                    // Iterate through each receiverID under this senderID
                    for (DataSnapshot receiver : sender.getChildren()) {
                        Log.d("DEBUG", "Receiver: " + receiver);
                        // Check if the receiver id is the same as the current user id
                        if (currentUserId.equals(receiver.getKey())) {
                            Request request = new Request();
                            request.setSenderID(senderId);
                            request.setReceiverID(receiver.getKey());
                            Log.d("DEBUG", "Receiver: " + receiver.getKey());
                            // Set the status to pending
                            request.setStatus("pending");
                            for (User user : friends) {
                                // User will be the sender
                                if (senderId.equals(user.getUserId())) {
                                    Log.d("Debug", "User found");
                                    request.setFriend(user);
                                }
                            }
                            // Add to the new list, not the global list
                            newRequests.add(request);
                            Log.d("LiveDataObserver", "Received LiveData list of size: " + newRequests.size());
                        }
                    }
                }
            }
            Log.d("Calling new fetch", "Starting size: " + requests.size());
            Log.d("Calling new fetch", "Starting size: " + newRequests.size());
            requests = newRequests;
            // Update observers in FriendsPage
            allRequests.postValue(requests);
        });
    }


    // To display the list when queried by taking in a list of users to filter
    public void filterRequests(String text) {
        List<Request> filteredList = new ArrayList<>();
        for (Request person : requests){
            if (person.getFriend().getName().toLowerCase().contains(text.toLowerCase())){
                filteredList.add(person);
            }
        }

        if (filteredList.isEmpty()){
            // You can notify the view about no results, but no Toast in ViewModel
            filteredRequests.postValue(new ArrayList<>());  // Empty list means no results
        }
        else
            filteredRequests.postValue(filteredList);
    }

    private void removeFromLiveData(String friendUserId) {
        List<Request> currentList = allRequests.getValue();
        Log.d("DebugBeforeLiveData", "Old size: " + allRequests.getValue().size());
        if (currentList != null) {
            List<Request> updated = new ArrayList<>(currentList);
            updated.removeIf(r -> r.getFriend().getUserId().equals(friendUserId));
            allRequests.setValue(updated);
        }
        Log.d("BeforeNewLiveData", "Current size before new fetch: " + allRequests.getValue().size());
    }

    public void acceptRequest(String currentUserId, String friendUserId) {
        repository.addFriend(currentUserId, friendUserId, new OnCompleteListener() {
            @Override
            public void onComplete(@NonNull Task task) {
                Log.d("Debug", "OnCompleteListener called");
                // Friend request accepted successfully
                if (task.isSuccessful()) {
                    removeFromLiveData(friendUserId);
                    requestStatus.postValue("accepted");
                    Log.d("DatabaseSuccess", "Request sent successfully");
                }
                else {
                    requestStatus.postValue("Error:" + task.getException().getMessage());
                    Log.e("DatabaseError", "Error: " + task.getException().getMessage());
                }
            }
        });
    }

    public void declineRequest(String currentUserId, String friendUserId) {
        repository.removeRequest(currentUserId, friendUserId, new OnCompleteListener() {
            @Override
            public void onComplete(@NonNull Task task) {
                // Friend request declined successfully
                if (task.isSuccessful()) {
                    removeFromLiveData(friendUserId);
                    requestStatus.postValue("declined");
                }
                else {
                    requestStatus.postValue("Error:" + task.getException().getMessage());
                }
            }
        });
    }


    // To send and cancel friend requests
    public void sendFriendRequest(String currentUserId, String friendUserId) {
        Log.d("Debug", "Friend ID in ViewModel: " + friendUserId);
        Log.d("Debug", "Current ID in ViewModel: " + currentUserId);
        repository.sendFriendRequests(currentUserId, friendUserId, new OnCompleteListener() {
            @Override
            public void onComplete(@NonNull Task task) {
                Log.d("Debug", "OnCompleteListener called");
                // Friend request sent successfully
                if (task.isSuccessful()) {
                    requestStatus.postValue("Sent");
//                    requestStatus.setValue("Sent");
                    Log.d("DatabaseSuccess", "Request sent successfully");
                }
                else {
                    requestStatus.postValue("Error:" + task.getException().getMessage());
                    Log.e("DatabaseError", "Error: " + task.getException().getMessage());
                }
            }
        });
    }

    public void cancelFriendRequest(String currentUserId, String friendUserId) {
        repository.cancelFriendRequests(currentUserId, friendUserId, new OnCompleteListener() {
            @Override
            public void onComplete(@NonNull Task task) {
                // Friend request cancelled successfully
                if (task.isSuccessful()) {
                    requestStatus.postValue("New");
//                    requestStatus.setValue("New");
                }
                else {
                    requestStatus.postValue("Error:" + task.getException().getMessage());
                }
            }
        });
    }

    // Check request status
//    public void checkRequestStatus(String currentUserId, String friendUserId) {
//        repository.checkRequestStatus(currentUserId, friendUserId, new ValueEventListener() {
//            @Override
//            public void onDataChange(@NonNull DataSnapshot snapshot) {
//                if (snapshot.exists()) {
//                    requestStatus.setValue("Sent");
//                } else {
//                    requestStatus.setValue("New");
//                }
//            }
//
//            @Override
//            public void onCancelled(@NonNull DatabaseError error) {
//                Log.d("FirebaseError", error.getMessage());
//            }
//        });
//    }

    // Check request status
    public void checkRequestStatus(String currentUserId, String friendUserId) {
        // First check if they're already friends
        repository.checkFriendship(currentUserId, friendUserId, new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // They're already friends
                    requestStatus.setValue("accepted");
                } else {
                    // Not friends, check for pending requests
                    repository.checkRequestStatus(currentUserId, friendUserId, new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                requestStatus.setValue("Sent");
                            } else {
                                requestStatus.setValue("New");
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Log.d("FirebaseError", error.getMessage());
                        }
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("FirebaseError", error.getMessage());
            }
        });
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
