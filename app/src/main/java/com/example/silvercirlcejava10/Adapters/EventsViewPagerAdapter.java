package com.example.silvercirlcejava10.Adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.silvercirlcejava10.Fragments.EventsAll;
import com.example.silvercirlcejava10.Fragments.EventsJoined;

public class EventsViewPagerAdapter extends FragmentStateAdapter {
    public EventsViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position){
            case 0: return new EventsAll();
            case 1: return new EventsJoined();
            default: return new EventsAll();
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
