package com.example.silvercirlcejava10.Controllers;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.example.silvercirlcejava10.View.HomePage;
import com.example.silvercirlcejava10.View.ProfilePage;

public class HomeController {
    private final Context context;
//    private final ProfileController profileController;
//    private final FriendController friendController;

    public HomeController(Context context) {
        this.context = context;
//        this.profileController = new ProfileController(context);
//        this.friendController = new FriendController(context);
    }

    public void openHomePage() {
        Intent intent = new Intent(context, HomePage.class);
        context.startActivity(intent);
    }

    public void viewFriendProfile(String userId, String sourceContext) {
        Intent intent = new Intent(context, ProfilePage.class);
        intent.putExtra("USER_ID", userId);
        intent.putExtra("CONTEXT", sourceContext);
        Log.d("onMarkerClick", "userID: " + userId);
        context.startActivity(intent);
    }

    public void navigateToProfile() {
        ProfileController profileController = new ProfileController(context);
        profileController.openProfilePage();
    }

    public void navigateToFriend() {
        FriendController friendController = new FriendController(context);
        friendController.openFriendsPage();
    }
}
