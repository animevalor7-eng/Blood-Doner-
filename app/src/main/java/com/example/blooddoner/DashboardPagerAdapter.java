package com.example.blooddoner;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * ViewPager2 adapter serving the 3 primary Dashboard tabs: Donors, Blood Requests, and History.
 */
public class DashboardPagerAdapter extends FragmentStateAdapter {

    public static final int TAB_DONORS = 0;
    public static final int TAB_REQUESTS = 1;
    public static final int TAB_HISTORY = 2;

    public DashboardPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == TAB_REQUESTS) {
            return new RequestsFragment();
        } else if (position == TAB_HISTORY) {
            return new HistoryFragment();
        }
        return new DonorsFragment();
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
