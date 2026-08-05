package com.example.silvercirlcejava10.Interface;

// Interface to handle button clicks in the Request Adapter
public interface FriendRequestListener {
    // Pass friend User ID and status
    void handleFriendRequest(String friendUserId, String action, int position);
}
