package com.example.simplemessenger;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.simplemessenger.databinding.ActivityMainBinding;
import com.example.simplemessenger.ui.fragment.ChatsFragment;
import com.example.simplemessenger.ui.fragment.CallsFragment;
import com.example.simplemessenger.ui.fragment.SettingsFragment;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MainPagerAdapter pagerAdapter;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Check if user is signed in
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            // No user signed in, redirect to login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Update user online status
        updateUserOnlineStatus(true);

        setupViewPager();
        setupTabLayout();
        setupFAB();
        setupTopBar();
    }

    private void setupTopBar() {
        binding.searchBtn.setOnClickListener(v -> {
            // Open search activity
            Intent intent = new Intent(this, UserSearchActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        binding.moreBtn.setOnClickListener(v -> {
            showMoreMenu();
        });
    }

    private void showMoreMenu() {
        android.widget.PopupMenu popup = new android.widget.PopupMenu(this, binding.moreBtn);
        popup.getMenuInflater().inflate(R.menu.main_menu, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            } else if (id == R.id.action_settings) {
                // Switch to settings tab
                binding.viewPager.setCurrentItem(2, true);
                return true;
            } else if (id == R.id.action_logout) {
                showLogoutDialog();
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void showLogoutDialog() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Sign Out", (dialog, which) -> {
                    // Update status to offline
                    updateUserOnlineStatus(false);
                    // Sign out
                    mAuth.signOut();
                    // Go to login
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateUserOnlineStatus(boolean isOnline) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            DatabaseReference userRef = FirebaseDatabase.getInstance()
                    .getReference("users").child(user.getUid());

            Map<String, Object> updates = new HashMap<>();
            updates.put("isOnline", isOnline);
            updates.put("lastSeen", System.currentTimeMillis());

            userRef.updateChildren(updates);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUserOnlineStatus(true);
    }

    @Override
    protected void onPause() {
        super.onPause();
        updateUserOnlineStatus(false);
    }

    private void setupViewPager() {
        pagerAdapter = new MainPagerAdapter(this);
        binding.viewPager.setAdapter(pagerAdapter);
        binding.viewPager.setOffscreenPageLimit(3);
    }

    private void setupTabLayout() {
        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText(getString(R.string.tab_chats));
                    break;
                case 1:
                    tab.setText(getString(R.string.tab_calls));
                    break;
                case 2:
                    tab.setText(getString(R.string.tab_settings));
                    break;
            }
        }).attach();
    }

    private void setupFAB() {
        binding.fab.setOnClickListener(v -> {
            // Navigate to user search to start new chat
            Intent intent = new Intent(this, UserSearchActivity.class);
            startActivity(intent);
        });
    }

    private static class MainPagerAdapter extends FragmentStateAdapter {

        public MainPagerAdapter(AppCompatActivity activity) {
            super(activity);
        }

        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new ChatsFragment();
                case 1:
                    return new CallsFragment();
                case 2:
                    return new SettingsFragment();
                default:
                    return new ChatsFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 3;
        }
    }
}