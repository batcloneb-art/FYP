package com.example.imagerecognitionapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.imagerecognitionapp.ui.checklist.ChecklistFragment;
import com.example.imagerecognitionapp.ui.history.HistoryFragment;
import com.example.imagerecognitionapp.ui.home.HomeFragment;
import com.example.imagerecognitionapp.ui.profile.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        setSupportActionBar(findViewById(R.id.toolbar));

        // The bottom nav pads itself for the navigation bar, so only pad the other sides here
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return insets;
        });

        BottomNavigationView nav = findViewById(R.id.bottom_nav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            updateTitle(id);
            if (id == R.id.nav_home) {
                show(new HomeFragment());
            } else if (id == R.id.nav_history) {
                show(new HistoryFragment());
            } else if (id == R.id.nav_checklist) {
                show(new ChecklistFragment());
            } else if (id == R.id.nav_profile) {
                show(new ProfileFragment());
            }
            return true;
        });
        // Tapping the current tab again does nothing (instead of reloading it)
        nav.setOnItemReselectedListener(item -> {
        });

        if (savedInstanceState == null) {
            // Home is already the selected tab, so selecting it here would only count as a
            // reselect. Show it directly instead.
            updateTitle(R.id.nav_home);
            show(new HomeFragment());
        } else {
            nav.post(() -> updateTitle(nav.getSelectedItemId()));
        }
    }

    private void updateTitle(int itemId) {
        if (itemId == R.id.nav_history) {
            setTitle(R.string.nav_history);
        } else if (itemId == R.id.nav_checklist) {
            setTitle(R.string.nav_checklist);
        } else if (itemId == R.id.nav_profile) {
            setTitle(R.string.nav_profile);
        } else {
            setTitle(R.string.app_name);
        }
    }

    private void show(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
