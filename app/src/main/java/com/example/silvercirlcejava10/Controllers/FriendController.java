package com.example.silvercirlcejava10.Controllers;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.example.silvercirlcejava10.View.FriendsPage;
import com.example.silvercirlcejava10.View.HomePage;
import com.example.silvercirlcejava10.View.ProfilePage;

public class FriendController {

    private final Context context;

    public FriendController(Context context) {
        this.context = context;
    }

    public void openFriendsPage() {
        Intent intent = new Intent(context, FriendsPage.class);
        context.startActivity(intent);
    }

    public void viewFriendProfile(String userId, String sourceContext) {
        Intent intent = new Intent(context, ProfilePage.class);
        Log.d("FragmentNavigation", "Navigating to profile: " + userId);
        intent.putExtra("USER_ID", userId);
        intent.putExtra("CONTEXT", sourceContext);
        context.startActivity(intent);
    }

    public void goBack() {
        Intent intent = new Intent(context, HomePage.class);
        context.startActivity(intent);
    }
}
