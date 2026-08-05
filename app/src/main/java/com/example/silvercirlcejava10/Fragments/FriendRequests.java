package com.example.silvercirlcejava10.Fragments;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.TextView;

import com.example.silvercirlcejava10.Controllers.FriendController;
import com.example.silvercirlcejava10.Interface.FriendRequestListener;
import com.example.silvercirlcejava10.Models.Request;
import com.example.silvercirlcejava10.R;
import com.example.silvercirlcejava10.Adapters.RequestRecViewAdaptor;
import com.example.silvercirlcejava10.ViewModel.RequestViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;


public class FriendRequests extends Fragment implements FriendRequestListener {

    private RecyclerView requestRecView;
    private SearchView searchView;
    private ArrayList<Request> requests;
    private RequestViewModel requestViewModel;
    private RequestRecViewAdaptor adapter;
    String currentUserId;

    public FriendRequests() {
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_friend_requests, container, false);

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        TextView emptyMessage = view.findViewById(R.id.emptyMessage);

//      ------------------------- Friends Recycler View and Search View ---------------------------------------
        requestRecView = view.findViewById(R.id.requestRecView);
        searchView = view.findViewById(R.id.searchView);

        int searchPlateId = searchView.getContext().getResources()
                .getIdentifier("android:id/search_plate", null, null);
        View searchPlate = searchView.findViewById(searchPlateId);
        if (searchPlate != null) {
            searchPlate.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        }

//      -------------------------- Initialize variables ------------------------------------------------------
        requests = new ArrayList<>();
        requestViewModel = new ViewModelProvider(requireActivity()).get(RequestViewModel.class);
//        friendViewModel = new ViewModelProvider(this).get(FriendViewModel.class);
        adapter = new RequestRecViewAdaptor(requireContext(), this);

//      -------------------------- Search Query ----------------------------------------------------------------
        // Observer to listen for filtered list when searching
        requestViewModel.getFilteredRequests().observe(getViewLifecycleOwner(), new Observer<List<Request>>() {
            @Override
            public void onChanged(List<Request> filteredList) {
                // Can find users
                if (!filteredList.isEmpty()) {
                    adapter.setFilteredList(filteredList);
                }
                // Empty list
                else {
                    adapter.setFilteredList(filteredList);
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
                requestViewModel.filterRequests(newText);
                return true;
            }
        });

//      ------------------------- Fetch all friend requests -------------------------------------------
        // Call this once
        requestViewModel.fetchAllRequests(currentUserId);

        // Observe all requests and update status
        requestViewModel.getRequests().observe(getViewLifecycleOwner(), new Observer<List<Request>>() {
            @Override
            public void onChanged(List<Request> updatedRequests) {
                Log.d("LiveDataObserver", "Received LiveData list of size in main: " + updatedRequests.size());

                adapter.updateRequestList(updatedRequests);

                if (updatedRequests == null || updatedRequests.isEmpty()) {
                    emptyMessage.setVisibility(View.VISIBLE);
                    requestRecView.setVisibility(View.GONE); // Optional: hide RecyclerView
                } else {
                    emptyMessage.setVisibility(View.GONE);
                    requestRecView.setVisibility(View.VISIBLE);
                }
            }
        });

//      ------------------------- Set Requests ---------------------------------------
        adapter.setRequests(requests);

//      ------------------------- Display the layout ---------------------------------------
        requestRecView.setAdapter(adapter);
        requestRecView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    // Callback function when the button is clicked
    public void handleFriendRequest(String friendUserId, String action, int position) {
        try {
            if ("accepted".equals(action)) {
                Log.d("FriendPage", "OnCallback");
                requestViewModel.acceptRequest(currentUserId, friendUserId);
                adapter.updateAcceptStatus(position);
            } else if ("declined".equals(action)) {
                requestViewModel.declineRequest(currentUserId, friendUserId);
                adapter.updateDeclineStatus(position);
            } else if ("profile".equals(action)) {
                // Check if the fragment is still attached to an activity
                if (getActivity() != null) {
                    FriendController friendController = new FriendController(getActivity());
                    friendController.viewFriendProfile(friendUserId, "FriendRequests");
                }
            }
        } catch (Exception e) {
            Log.e("CallbackCrash", "Error in handleFriendRequest: " + e.getMessage());
            Log.e("CallbackCrash", "Current Id: " + currentUserId);
            Log.e("CallbackCrash", "Friend Id: " + friendUserId);
        }
    }
}
