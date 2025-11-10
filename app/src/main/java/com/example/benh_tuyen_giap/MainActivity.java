package com.example.benh_tuyen_giap;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;


public class MainActivity extends AppCompatActivity {
    private ViewPager2 viewPager;
    private boolean userAction = true;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply theme before setContentView
        SharedPreferences prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean("dark_mode", false);
        AppCompatDelegate.setDefaultNightMode(isDarkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewPager = findViewById(R.id.view_pager);
        viewPager.setAdapter(new MainPagerAdapter(this));
        viewPager.setUserInputEnabled(true);
        viewPager.setOffscreenPageLimit(6);
        viewPager.setCurrentItem(1, false);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                userAction = false;
                int realPosition = position;
                if (position == 0) {
                    viewPager.setCurrentItem(4, false);
                    realPosition = 4;
                } else if (position == 5) {
                    viewPager.setCurrentItem(1, false);
                    realPosition = 1;
                }
                switch (realPosition) {
                    case 1:
                        bottomNav.setSelectedItemId(R.id.nav_home);
                        break;
                    case 2:
                        bottomNav.setSelectedItemId(R.id.nav_history);
                        Fragment currentFragment = getSupportFragmentManager()
                                .findFragmentByTag("f" + viewPager.getCurrentItem());
                        if (currentFragment instanceof HistoryFragment) {
                            ((HistoryFragment) currentFragment).refreshHistory();
                        }
                        break;
                    case 3:
                        bottomNav.setSelectedItemId(R.id.nav_knowledge);
                        break;
                    case 4:
                        bottomNav.setSelectedItemId(R.id.nav_settings);
                        break;
                }
                userAction = true;
            }
        });
        bottomNav.setOnItemSelectedListener(item -> {
            if (!userAction) return true;
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                viewPager.setCurrentItem(1, true);
                return true;
            } else if (itemId == R.id.nav_history) {
                viewPager.setCurrentItem(2, true);
                return true;
            } else if (itemId == R.id.nav_knowledge) {
                viewPager.setCurrentItem(3, true);
                return true;
            } else if (itemId == R.id.nav_settings) {
                viewPager.setCurrentItem(4, true);
                return true;
            }
            return false;
        });
        if (savedInstanceState == null) {
            viewPager.setCurrentItem(1, false);
        }
    }
}
