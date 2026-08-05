package com.example.silvercirlcejava10.Controllers;

import android.content.Context;
import android.content.Intent;

import com.example.silvercirlcejava10.View.FriendsPage;
import com.example.silvercirlcejava10.View.HomePage;
import com.example.silvercirlcejava10.View.InterestsPage;
import com.example.silvercirlcejava10.View.ProfilePage;

public class ProfileController {

    private final Context context;

    public ProfileController(Context context) {
        this.context = context;
    }

    public void openProfilePage() {
        Intent intent = new Intent(context, ProfilePage.class);
        context.startActivity(intent);
    }

    public void goBackHome() {
        Intent intent = new Intent(context, HomePage.class);
        context.startActivity(intent);
    }

    public void goBackFriend() {
        Intent intent = new Intent(context, FriendsPage.class);
        intent.putExtra("FRAGMENT_TO_LOAD", "friends");
        context.startActivity(intent);
    }

    public void goBackRequest() {
        Intent intent = new Intent(context, FriendsPage.class);
        intent.putExtra("FRAGMENT_TO_LOAD", "requests");
        context.startActivity(intent);
    }

    public void goBackInterest() {
        Intent intent = new Intent(context, InterestsPage.class);
        context.startActivity(intent);
    }

}
