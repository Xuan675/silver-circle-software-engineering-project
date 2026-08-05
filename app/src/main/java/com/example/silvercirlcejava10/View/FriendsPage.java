package com.example.silvercirlcejava10.View;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.silvercirlcejava10.Adapters.FriendPagerAdapter;
import com.example.silvercirlcejava10.Controllers.FriendController;
import com.example.silvercirlcejava10.Controllers.NavController;
import com.example.silvercirlcejava10.R;
import com.example.silvercirlcejava10.ViewModel.RequestViewModel;
import com.example.silvercirlcejava10.ViewModel.FriendViewModel;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;

public class FriendsPage extends AppCompatActivity {

    private FriendController friendController;
    private TabLayout tabLayout;
    private ViewPager2 viewPager2;
    private FriendPagerAdapter friendPagerAdapter;

    // Declare the activity-scope viewmodels
    private FriendViewModel friendViewModel;
    private RequestViewModel requestViewModel;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_friends_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        friendController = new FriendController(this);

        //Back Button
        ImageView backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("Friends", "Go Back home page");
                friendController.goBack();
                finish();
            }
        });

//      ----------------------------- Call the method -----------------------------------------------
        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Initialize viewmodels with activity scope
        friendViewModel = new ViewModelProvider(this).get(FriendViewModel.class);
        requestViewModel = new ViewModelProvider(this).get(RequestViewModel.class);

        // Trigger data fetching for both ViewModels
        initializeData();

        tabLayout = findViewById(R.id.tab_layout);
        viewPager2 = findViewById(R.id.view_pager);
        friendPagerAdapter = new FriendPagerAdapter(this);
        viewPager2.setAdapter(friendPagerAdapter);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPager2.setCurrentItem(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                tabLayout.getTabAt(position).select();
            }
        });

/*//      ------------------------- Navigation Bar ------------------------------------------
        nav = findViewById(R.id.nav_bar);
        nav.setOnItemSelectedListener(this);
        nav.setSelectedItemId(R.id.shp_friends);

        // Initialize the Navigation Controller
        navController = new NavController(this);*/

        // Navigate back to the friend tab
        String fragmentToLoad = getIntent().getStringExtra("FRAGMENT_TO_LOAD");
        Log.d("FragmentNavigation", "Fragment to load: " + fragmentToLoad);
        if (fragmentToLoad != null) {
            if (fragmentToLoad.equals("friends")) {
                Log.d("FragmentNavigation", "Setting ViewPager to position 2");
                viewPager2.setCurrentItem(1); // Friends tab
            } else {
                Log.d("FragmentNavigation", "Setting ViewPager to position 1");
                viewPager2.setCurrentItem(0); // Requests tab by default
            }
        }
    }

    private void initializeData() {
        // Centralized method to fetch data for both fragments
        friendViewModel.fetchAllFriends(currentUserId);
        requestViewModel.fetchAllRequests(currentUserId);
    }
}