package com.example.silvercirlcejava10.Controllers;

import android.content.Context;
import android.content.Intent;

import com.example.silvercirlcejava10.View.HomePage;

public class NavController {

    private final Context context;
    private final HomeController homeController;
//    private final ProfileController profileController;
    private final InterestController interestController;
    private final EventController eventController;
//    private final FriendController friendController;

    public NavController(Context context) {
        this.context = context;
        this.homeController = new HomeController(context);
//        this.profileController = new ProfileController(context);
        this.interestController = new InterestController(context);
        this.eventController = new EventController(context);
//        this.friendController = new FriendController(context);
    }

    public void navigateToHome() {
        homeController.openHomePage();
    }

//    public void navigateToProfile() {
//        profileController.openProfilePage();
//    }
//
//    // To be removed when navigation drawer is linked
//    public void navigateToFriends() {
//        friendController.openFriendsPage();
//    }

    public void navigateToInterest() {
        interestController.openInterestsPage();
    }

    public void navigateToEvent() {
        eventController.openEventsPage();
    }


}
