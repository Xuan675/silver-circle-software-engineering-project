    package com.example.silvercirlcejava10.Data;

    import android.renderscript.Sampler;
    import android.util.Log;

    import androidx.annotation.NonNull;

    import com.google.android.gms.tasks.OnCompleteListener;
    import com.google.android.gms.tasks.Tasks;
    import com.google.firebase.database.*;

    import java.util.HashMap;
    import java.util.function.Consumer;
    import com.example.silvercirlcejava10.Models.User;

    public class FirebaseRepository {

        private final DatabaseReference database;

        public FirebaseRepository() {
            database = FirebaseDatabase.getInstance().getReference();
        }

/*        public void addUser(String userId, String name, String email, String phone, double longitude, double latitude) {
            User user = new User(name, email, phone, longitude, latitude);
            database.child("users").child(userId).setValue(user);
        }*/

        public void addUser(String userId, String name, String email, String gender, String phone, double longitude, double latitude) {
            User user = new User(name, email, phone, gender, longitude, latitude);
            database.child("users").child(userId).setValue(user);
        }

        // Write a message to Firebase
        public void writeMessage(String path, String message) {
            database.child(path).setValue(message);
        }

        // Real-time updates
        public void listenToRealtimeUpdates(String path, OnDataReceived listener) {
            database.child(path).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    listener.onDataReceived(snapshot);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    listener.onDataReceived(null);
                }
            });
        }

        public interface OnDataReceived {
            void onDataReceived(DataSnapshot snapshot);
        }

        // Check email exists
        public void verifyEmail(String email, ValueEventListener listener) {
            database.child("users").orderByChild("email").equalTo(email).addListenerForSingleValueEvent(listener);
        }
        // Retrieve users
        public void retrieveAllUsers(ValueEventListener listener) {
            database.child("users").addValueEventListener(listener);
        }

        // Remove friend requests and add to database
/*        public void addFriend(String currentUserId, String friendUserID, OnCompleteListener listener) {
            database.child("friends").child(currentUserId).child(friendUserID).setValue("message");
            database.child("friends").child(friendUserID).child(currentUserId).setValue("message");
            database.child("requests").child(friendUserID).child(currentUserId).removeValue().addOnCompleteListener(listener);
            Log.d("Database", "Friend added to database");
        }*/

        public void addFriend(String currentUserId, String friendUserID, OnCompleteListener listener) {
            // Add each other as friends
            database.child("friends").child(currentUserId).child(friendUserID).setValue("message");
            database.child("friends").child(friendUserID).child(currentUserId).setValue("message");

            // Remove both request paths (A ➝ B and B ➝ A) in case of mutual request
            database.child("requests").child(currentUserId).child(friendUserID).removeValue();
            database.child("requests").child(friendUserID).child(currentUserId).removeValue().addOnCompleteListener(listener);

            // Check if the friend also requested
            database.child("requests").child(currentUserId).child(friendUserID)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            // Only remove if it exists
                            snapshot.getRef().removeValue().addOnCompleteListener(listener);
                            Log.d("Database", "Friend request removed after acceptance");
                        } else {
                            Log.d("Database", "No friend request to remove");
                            listener.onComplete(Tasks.forResult(null)); // Still notify the listener if you need
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("Database", "Error checking friend request existence", error.toException());
                    }
                });


            Log.d("Database", "Friend added to database & mutual requests cleared");
        }

        public void removeRequest(String currentUserId, String friendUserID, OnCompleteListener listener) {
            database.child("requests").child(friendUserID).child(currentUserId).removeValue().addOnCompleteListener(listener);
            Log.d("Database", "Friend Request removed from database");
        }

        public void removeFriend(String currentUserId, String friendUserId, OnCompleteListener listener) {
            database.child("friends").child(friendUserId).child(currentUserId).removeValue().addOnCompleteListener(listener);
            database.child("friends").child(currentUserId).child(friendUserId).removeValue().addOnCompleteListener(listener);
            Log.d("Database", "Friend removed from database");
        }

        // Send friend requests and add to database
        public void sendFriendRequests(String currentUserId, String friendUserId, OnCompleteListener listener) {
            HashMap<String, Object> map = new HashMap<>();
            map.put("status", "Sent");
            Log.d("Debug", "Friend ID in Database: " + friendUserId);
            Log.d("Debug", "Current ID in Database: " + currentUserId);
            database.child("requests").child(currentUserId).child(friendUserId).updateChildren(map).addOnCompleteListener(listener);
        }

        // Cancel friend requests and remove from database
        public void cancelFriendRequests(String currentUserId, String friendUserId, OnCompleteListener listener) {
            database.child("requests").child(currentUserId).child(friendUserId).removeValue().addOnCompleteListener(listener);
        }

        // Get friend requests status
        public void checkRequestStatus(String currentUserId, String friendUserId, ValueEventListener listener) {
            database.child("requests").child(currentUserId).child(friendUserId).addListenerForSingleValueEvent(listener);
        }

        // Check friendship
        public void checkFriendship(String currentUserId, String friendUserID, ValueEventListener listener) {
            database.child("friends").child(currentUserId).child(friendUserID).addListenerForSingleValueEvent(listener);
        }
    }
