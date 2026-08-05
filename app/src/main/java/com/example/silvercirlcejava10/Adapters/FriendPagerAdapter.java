package com.example.silvercirlcejava10.Adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.silvercirlcejava10.Fragments.FriendRequests;
import com.example.silvercirlcejava10.Fragments.FriendLists;

public class FriendPagerAdapter extends FragmentStateAdapter {

    public FriendPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new FriendRequests();

            case 1:
                return new FriendLists();

            default:
                return new FriendLists();
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }


}
