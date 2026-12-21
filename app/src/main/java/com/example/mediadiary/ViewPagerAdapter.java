package com.example.mediadiary;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class ViewPagerAdapter extends FragmentStateAdapter {

    private final String[] titles = {"想看", "在看", "已看完"};

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return new WishFragment();
            case 1: return new WatchingFragment();
            case 2: return new FinishedFragment();
            default: return new WishFragment();
        }
    }

    @Override
    public int getItemCount() {
        return titles.length;
    }

    public String getPageTitle(int position) {
        return titles[position];
    }
}