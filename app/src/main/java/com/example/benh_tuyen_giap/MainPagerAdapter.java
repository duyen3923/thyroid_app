package com.example.benh_tuyen_giap;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class MainPagerAdapter extends FragmentStateAdapter {
    public MainPagerAdapter(@NonNull FragmentActivity fa) {
        super(fa);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // Circular: 0=FakeLast(Settings), 1=Home, 2=History, 3=Knowledge, 4=Settings, 5=FakeFirst(Home)
        switch (position) {
            case 0:
                return new SettingsFragment(); // Fake last
            case 1:
                return new HomeFragment();
            case 2:
                return new HistoryFragment();
            case 3:
                return new KnowledgeFragment();
            case 4:
                return new SettingsFragment();
            case 5:
                return new HomeFragment(); // Fake first
            default:
                return new HomeFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 6; // 4 real + 2 fake
    }
}
