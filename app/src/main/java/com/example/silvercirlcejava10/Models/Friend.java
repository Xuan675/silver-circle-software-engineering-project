package com.example.silvercirlcejava10.Models;

import com.google.firebase.database.Exclude;

public class Friend {

    private String myID;
    private String friendID;
    private String message;
    @Exclude
    private User friend;

    // Empty constructor
    public Friend(){}

    public Friend(String myID, String friendID, String message, User friend) {
        this.myID = myID;
        this.friendID = friendID;
        this.message = message;
        this.friend = friend;
    }

    public String getMyID() {
        return myID;
    }
    public void setMyID(String myID) {
        this.myID = myID;
    }
    public String getFriendID() {
        return friendID;
    }
    public void setFriendID(String friendID) {
        this.friendID = friendID;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public User getFriend() {
        return friend;
    }

    public void setFriend(User friend) {
        this.friend = friend;
    }
}
