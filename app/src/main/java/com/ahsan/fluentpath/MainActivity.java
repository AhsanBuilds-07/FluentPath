package com.ahsan.fluentpath;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.ahsan.fluentpath.reminder.DailyReminderNotificationHelper;
import com.ahsan.fluentpath.reminder.DailyReminderScheduler;
import com.ahsan.fluentpath.ui.dictionary.DictionaryFragment;
import com.ahsan.fluentpath.ui.home.HomeFragment;
import com.ahsan.fluentpath.ui.mywords.MyWordsFragment;
import com.ahsan.fluentpath.ui.practice.PracticeFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Single-activity host that manages BottomNavigationView switching across FluentPath's 4 screens.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        DailyReminderNotificationHelper.ensureNotificationChannel(this);
        DailyReminderScheduler.ensureDailyWordSyncScheduled(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.fragmentContainer), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                showFragment(new HomeFragment());
                return true;
            } else if (itemId == R.id.nav_dictionary) {
                showFragment(new DictionaryFragment());
                return true;
            } else if (itemId == R.id.nav_my_words) {
                showFragment(new MyWordsFragment());
                return true;
            } else if (itemId == R.id.nav_practice) {
                showFragment(new PracticeFragment());
                return true;
            }
            return false;
        });

        // Only load the initial HomeFragment once when the Activity is first created
        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }

    public void navigateToPracticeTab() {
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_practice);
        }
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
