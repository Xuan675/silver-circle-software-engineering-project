package com.example.silvercirlcejava10.Interface;

// Interface to handle clicks in the Friend Adapter
public interface FriendListener {
    // Pass friend User ID and action
    void handleFriend(String friendUserId, String action, int position);
}
