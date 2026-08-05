package com.example.silvercirlcejava10.Models;

import com.google.firebase.database.Exclude;

public class Request {
    private String senderID;
    private String receiverID;
    private String status;
    private Boolean isAccepted;
    private Boolean isDeclined;
    @Exclude
    private User friend;

    // Empty constructor for database
    public Request() {
    }

    public Request(String senderID, String receiverID, String status, User friend) {
        this.senderID = senderID;
        this.receiverID = receiverID;
        this.status = status;
        this.friend = friend;
        this.isAccepted = false;
        this.isDeclined = false;
    }

    public String getSenderID() {
        return senderID;
    }

    public void setSenderID(String senderID) {
        this.senderID = senderID;
    }

    public String getReceiverID() {
        return receiverID;
    }

    public void setReceiverID(String receiverID) {
        this.receiverID = receiverID;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public User getFriend() {
        return friend;
    }

    public void setFriend(User friend) {
        this.friend = friend;
    }

    public Boolean getDeclined() {
        return isDeclined;
    }

    public void setDeclined(Boolean declined) {
        isDeclined = declined;
    }

    public Boolean getAccepted() {
        return isAccepted;
    }

    public void setAccepted(Boolean accepted) {
        isAccepted = accepted;
    }
}
