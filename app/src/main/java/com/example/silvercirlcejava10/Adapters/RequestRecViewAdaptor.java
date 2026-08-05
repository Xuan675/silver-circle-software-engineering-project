package com.example.silvercirlcejava10.Adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.silvercirlcejava10.Interface.FriendRequestListener;
import com.example.silvercirlcejava10.Models.Request;
import com.example.silvercirlcejava10.R;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class RequestRecViewAdaptor extends RecyclerView.Adapter<RequestRecViewAdaptor.ViewHolder> {

    private List<Request> requests = new ArrayList<>();
    private Context context;
    private FriendRequestListener listener;
    public RequestRecViewAdaptor(Context context, FriendRequestListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setFilteredList(List<Request> filteredList){
        this.requests = filteredList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Create an instance of view holder class for every item in the recycler view
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.friend_request_item, parent, false);
        ViewHolder holder = new ViewHolder(view);
        return holder;
    }

    // final keyword added because position is used inside the interface, View.OnClickListener()
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") final int position) {
        Log.d("Friend Request Adapter", "Friend Name: " + requests.get(position).getFriend().getName());
        holder.user_profile_name.setText(requests.get(position).getFriend().getName());
        fetchProfileImage(holder.user_profile_pic, requests.get(position).getFriend().getProfileImage());
        Log.d("Requests", "Profile pic: " + requests.get(position).getFriend().getProfileImage());
        holder.user_profile_pic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.handleFriendRequest(requests.get(position).getFriend().getUserId(), "profile", position);
                }
            }
        });
        holder.accept_button.setVisibility(View.VISIBLE);
        holder.decline_button.setVisibility(View.VISIBLE);

        // Handle accept button
        holder.accept_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    Log.d("Debug", "Friend ID: " + requests.get(position).getFriend().getName());
                    listener.handleFriendRequest(requests.get(position).getFriend().getUserId(), "accepted", position);
                }
            }
        });

        // Handle decline button
        holder.decline_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    Log.d("Debug", "Friend ID: " + requests.get(position).getFriend().getName());
                    listener.handleFriendRequest(requests.get(position).getFriend().getUserId(), "declined", position);
                }
            }
        });
    }

    public void updateAcceptStatus(int userPosition) {
        // To display friend request accepted
        Toast.makeText(context, "Friend Request accepted", Toast.LENGTH_SHORT).show();
        // Refresh UI
        requests.remove(userPosition);
        notifyItemRemoved(userPosition);
        notifyItemRangeChanged(userPosition, requests.size());
        Log.d("Adapter", "Refresh UI");
        Log.d("Adapter", "Request Accepted");
    }

    public void updateDeclineStatus(int userPosition) {
        // To display friend request accepted
        Toast.makeText(context, "Friend Request declined", Toast.LENGTH_SHORT).show();
        // Refresh UI
        requests.remove(userPosition);
        notifyItemRemoved(userPosition);
        notifyItemRangeChanged(userPosition, requests.size());
        Log.d("Adapter", "Refresh UI");
        Log.d("Adapter", "Request Declined");
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    public void setRequests(ArrayList<Request> requests) {
        this.requests = requests;
        // Notify the adaptor that the dataset has been changed
        notifyDataSetChanged();
    }

    public void updateRequestList(List<Request> updatedRequests) {
        Log.d("AdapterUpdate", "Clearing list. Current size: " + requests.size());
        requests.clear();  // Clear the old list
        requests.addAll(updatedRequests);  // Add the new list
        Log.d("AdapterUpdate", "New list size: " + requests.size());
        notifyDataSetChanged();  // Notify the adapter to refresh the entire view
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        // Add the elements as the fields for the inner class to access them
        private CircleImageView user_profile_pic;
        private TextView user_profile_name;
        private Button accept_button;
        private Button decline_button;

        // Responsible for generating the view objects
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            user_profile_pic = itemView.findViewById(R.id.user_profile_pic);
            user_profile_name = itemView.findViewById(R.id.user_profile_name);
            accept_button = itemView.findViewById(R.id.accept_button);
            decline_button = itemView.findViewById(R.id.decline_button);
        }
    }

    private void fetchProfileImage(CircleImageView user_profile_image, Bitmap profileImage) {
        if (profileImage != null) {
            // Set bitmap to ImageView
            user_profile_image.setImageBitmap(profileImage);
            Log.d("Profile", "Base64 image decoded and displayed");
        }
        else {
            // Display placeholder image
            user_profile_image.setImageResource(R.drawable.default_profile_picture);
        }
    }
}
