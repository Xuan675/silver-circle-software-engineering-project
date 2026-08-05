package com.example.silvercirlcejava10.Adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.silvercirlcejava10.Interface.FriendListener;
import com.example.silvercirlcejava10.Models.Friend;
import com.example.silvercirlcejava10.R;

import java.util.ArrayList;
import java.util.List;
import android.widget.PopupMenu;
import android.widget.Toast;

import de.hdodenhof.circleimageview.CircleImageView;

public class FriendRecViewAdapter extends RecyclerView.Adapter<FriendRecViewAdapter.ViewHolder> {

    private Context context;
    private FriendListener listener;

    private List<Friend> friends = new ArrayList<>();

    public FriendRecViewAdapter(Context context, FriendListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Create an instance of view holder class for every item in the recycler view
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.friend_item, parent, false);
        ViewHolder holder = new ViewHolder(view);
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.username.setText(friends.get(position).getFriend().getName());
//        holder.user_profile_image.setImageURI(friends.get(position).getFriend().getProfileImage());
        fetchProfileImage(holder.user_profile_image, friends.get(position).getFriend().getProfileImage());
        holder.user_profile_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.handleFriend(friends.get(position).getFriend().getUserId(), "profile", position);
                }
            }
        });
        holder.friendBox.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                // Create a popup menu
                PopupMenu popupMenu = new PopupMenu(v.getContext(), v, Gravity.RIGHT);

                // Inflate the menu resource
                popupMenu.getMenuInflater().inflate(R.menu.remove_friend, popupMenu.getMenu());

                // Set click listener for menu items
                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        if (item.getItemId() == R.id.unfriend) {
                            if (listener != null) {
                                // Get the friend at this position
                                listener.handleFriend(friends.get(position).getFriend().getUserId(), "remove", position);
                            }
                            return true;
                        }
                        return false;
                    }
                });
                // Show the popup menu
                popupMenu.show();

                // Return true to indicate the long click was handled
                return true;
            }
        });
    }

    @Override
    public int getItemCount() {
        return friends.size();
    }

    public void setFriends(ArrayList<Friend> friends) {
        this.friends = friends;
        // Notify the adaptor that the dataset has been changed
        notifyDataSetChanged();
    }

    public void setFilteredList(List<Friend> filteredList) {
        this.friends = filteredList;
        notifyDataSetChanged();
    }

    public void updateFriendList(List<Friend> updatedFriends) {
        friends.clear();
        friends.addAll(updatedFriends);
        notifyDataSetChanged();
    }

    public void updateFriendStatus(int position) {
        // To display unfriend message
        Toast.makeText(context, "Unfriend", Toast.LENGTH_SHORT).show();
        // Refresh UI
        friends.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, friends.size());
        Log.d("Adapter", "Refresh UI");
        Log.d("Adapter", "Request Accepted");
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private CircleImageView user_profile_image;
        private TextView username;
        private LinearLayout friendBox;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            user_profile_image = itemView.findViewById(R.id.user_profile_image);
            username = itemView.findViewById(R.id.user_name);
            friendBox = itemView.findViewById(R.id.friendParent);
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
