package com.example.silvercirlcejava10.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.silvercirlcejava10.Adapters.FriendRecViewAdapter;
import com.example.silvercirlcejava10.Controllers.FriendController;
import com.example.silvercirlcejava10.Interface.FriendListener;
import com.example.silvercirlcejava10.Models.Friend;
import com.example.silvercirlcejava10.R;
import com.example.silvercirlcejava10.View.ProfilePage;
import com.example.silvercirlcejava10.ViewModel.FriendViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class FriendLists extends Fragment implements FriendListener {

    private RecyclerView friendsRecView;
    private SearchView searchView;
    private FriendViewModel friendViewModel;
    private FriendRecViewAdapter friendRecViewAdapter;

    private ArrayList<Friend> friends;
    String currentUserId;

    public FriendLists() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        //Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_friends, container, false);
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Null checks
        if (getActivity() == null) {
            Log.e("Friends Fragment", "Activity is null");
            return;
        }

        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        TextView emptyMessage = view.findViewById(R.id.emptyMessage);

//      ------------------------- Friends Recycler View and Search View ---------------------------------------
        friendsRecView = view.findViewById(R.id.friendsRecView);
        searchView = view.findViewById(R.id.searchView);

        int searchPlateId = searchView.getContext().getResources()
                .getIdentifier("android:id/search_plate", null, null);
        View searchPlate = searchView.findViewById(searchPlateId);
        if (searchPlate != null) {
            searchPlate.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        }

//      -------------------------- Initialize variables ------------------------------------------------------
        friends = new ArrayList<>();

        // Get viewmodel with activity scope
        friendViewModel = new ViewModelProvider(requireActivity()).get(FriendViewModel.class);
        friendRecViewAdapter = new FriendRecViewAdapter(requireContext(), this);

//      -------------------------- Search Query ----------------------------------------------------------------
        // Observer to listen for filtered list when searching
        friendViewModel.getFilteredFriends().observe(getViewLifecycleOwner(), new Observer<List<Friend>>() {
            @Override
            public void onChanged(List<Friend> filteredList) {
                // Can find users
                if (!filteredList.isEmpty()) {
                    // Update FriendsPage using the adapter
                    friendRecViewAdapter.setFilteredList(filteredList);
                }
                // Empty list
                else {
                    // Clear the view
                    friendRecViewAdapter.setFilteredList(filteredList);
//                    Toast.makeText(getContext(), "No such name", Toast.LENGTH_SHORT).show();
                }
            }
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                friendViewModel.filterFriends(newText);
                return true;
            }
        });

//      ------------------------- Fetch all friend requests -------------------------------------------
        // Observe all requests and update status
        friendViewModel.getFriends().observe(getViewLifecycleOwner(), new Observer<List<Friend>>() {
            @Override
            public void onChanged(List<Friend> updatedFriends) {
                if (updatedFriends != null && !updatedFriends.isEmpty()) {
                    friendRecViewAdapter.updateFriendList(updatedFriends);
                    emptyMessage.setVisibility(View.GONE); // hide when friends exist
                } else {
                    friendRecViewAdapter.updateFriendList(new ArrayList<>());
                    emptyMessage.setVisibility(View.VISIBLE); // show when no friends
                }
            }
        });

//      ------------------------- Set Requests ---------------------------------------
        friendRecViewAdapter.setFriends(friends);

//      ------------------------- Display the layout ---------------------------------------
        friendsRecView.setAdapter(friendRecViewAdapter);
        friendsRecView.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    // Callback function to navigate to the profile page
    public void handleFriend(String friendUserId, String action, int position) {
        if ("profile".equals(action)) {
            // Check if the fragment is still attached to an activity
            if (getActivity() != null) {
                FriendController friendController = new FriendController(getActivity());
                friendController.viewFriendProfile(friendUserId, "FriendLists");
            }
        }
        else if ("remove".equals(action)) {
            friendViewModel.removeFriend(currentUserId, friendUserId);
            friendRecViewAdapter.updateFriendStatus(position);
        }
    }

}
