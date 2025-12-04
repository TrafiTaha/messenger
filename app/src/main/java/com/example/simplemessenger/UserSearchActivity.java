package com.example.simplemessenger;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.simplemessenger.databinding.ActivityUserSearchBinding;
import com.example.simplemessenger.data.model.Conversation;
import com.example.simplemessenger.data.model.User;
import com.example.simplemessenger.ui.adapter.UserAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserSearchActivity extends AppCompatActivity implements UserAdapter.OnUserClickListener {

    private ActivityUserSearchBinding binding;
    private UserAdapter adapter;
    private List<User> allUsers = new ArrayList<>();
    private List<User> filteredUsers = new ArrayList<>();

    private DatabaseReference usersRef;
    private DatabaseReference conversationsRef;
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserSearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        usersRef = FirebaseDatabase.getInstance().getReference("users");
        conversationsRef = FirebaseDatabase.getInstance().getReference("conversations");

        setupBackButton();
        setupRecyclerView();
        setupSearchInput();
        loadUsers();
    }

    private void setupBackButton() {
        binding.backButton.setOnClickListener(v -> {
            // Close keyboard if open
            android.view.inputmethod.InputMethodManager imm =
                (android.view.inputmethod.InputMethodManager) getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            if (imm != null && getCurrentFocus() != null) {
                imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
            }
            finish();
        });
    }

    private void setupRecyclerView() {
        adapter = new UserAdapter(this);
        binding.usersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.usersRecyclerView.setAdapter(adapter);
    }

    private void setupSearchInput() {
        // Auto-focus search input
        binding.searchInput.requestFocus();

        // Show keyboard
        binding.searchInput.postDelayed(() -> {
            android.view.inputmethod.InputMethodManager imm =
                (android.view.inputmethod.InputMethodManager) getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(binding.searchInput, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
            }
        }, 200);

        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterUsers(s.toString());
                // Show/hide clear button
                binding.clearButton.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Clear button
        binding.clearButton.setOnClickListener(v -> {
            binding.searchInput.setText("");
            binding.searchInput.requestFocus();
        });

        // Handle search action on keyboard
        binding.searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                // Hide keyboard
                android.view.inputmethod.InputMethodManager imm =
                    (android.view.inputmethod.InputMethodManager) getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
                return true;
            }
            return false;
        });
    }

    private void loadUsers() {
        binding.progressBar.setVisibility(View.VISIBLE);

        android.util.Log.d("UserSearch", "Loading users from Firebase...");
        android.util.Log.d("UserSearch", "Current user ID: " + currentUser.getUid());

        usersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                binding.progressBar.setVisibility(View.GONE);

                android.util.Log.d("UserSearch", "Firebase snapshot received");
                android.util.Log.d("UserSearch", "Snapshot exists: " + snapshot.exists());
                android.util.Log.d("UserSearch", "Snapshot children count: " + snapshot.getChildrenCount());

                allUsers.clear();
                int userCount = 0;
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    android.util.Log.d("UserSearch", "Processing user snapshot: " + userSnapshot.getKey());

                    User user = userSnapshot.getValue(User.class);
                    if (user != null) {
                        android.util.Log.d("UserSearch", "User found: " + user.displayName + " (ID: " + user.userId + ")");

                        // Check if userId is null (shouldn't happen, but Firebase data might be incomplete)
                        if (user.userId == null) {
                            android.util.Log.e("UserSearch", "User has null userId, skipping: " + userSnapshot.getKey());
                            continue;
                        }

                        // Don't include current user
                        if (!user.userId.equals(currentUser.getUid())) {
                            allUsers.add(user);
                            userCount++;
                            android.util.Log.d("UserSearch", "User added to list: " + user.displayName);
                        } else {
                            android.util.Log.d("UserSearch", "Skipping current user");
                        }
                    } else {
                        android.util.Log.e("UserSearch", "User is null for snapshot: " + userSnapshot.getKey());
                    }
                }

                android.util.Log.d("UserSearch", "Total users loaded: " + userCount);
                android.util.Log.d("UserSearch", "All users list size: " + allUsers.size());

                filterUsers(binding.searchInput.getText().toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBar.setVisibility(View.GONE);
                android.util.Log.e("UserSearch", "Failed to load users: " + error.getMessage());
                android.util.Log.e("UserSearch", "Error code: " + error.getCode());
                android.util.Log.e("UserSearch", "Error details: " + error.getDetails());

                Toast.makeText(UserSearchActivity.this,
                    "Failed to load users: " + error.getMessage(),
                    Toast.LENGTH_LONG).show();
            }
        });
    }

    private void filterUsers(String query) {
        filteredUsers.clear();

        android.util.Log.d("UserSearch", "Filtering users with query: '" + query + "'");
        android.util.Log.d("UserSearch", "All users count: " + allUsers.size());

        if (query.isEmpty()) {
            filteredUsers.addAll(allUsers);
            android.util.Log.d("UserSearch", "No query - showing all users: " + filteredUsers.size());
        } else {
            String lowerQuery = query.toLowerCase();
            for (User user : allUsers) {
                String displayName = user.displayName != null ? user.displayName.toLowerCase() : "";
                String username = user.username != null ? user.username.toLowerCase() : "";
                String email = user.email != null ? user.email.toLowerCase() : "";

                if (displayName.contains(lowerQuery) || username.contains(lowerQuery) || email.contains(lowerQuery)) {
                    filteredUsers.add(user);
                    android.util.Log.d("UserSearch", "User matched: " + user.displayName);
                }
            }
            android.util.Log.d("UserSearch", "Filtered users count: " + filteredUsers.size());
        }

        updateUI();
    }

    private void updateUI() {
        String query = binding.searchInput.getText().toString().trim();

        android.util.Log.d("UserSearch", "Updating UI - filtered users: " + filteredUsers.size());

        if (filteredUsers.isEmpty()) {
            binding.usersRecyclerView.setVisibility(View.GONE);
            android.util.Log.d("UserSearch", "No users to display");

            if (query.isEmpty()) {
                android.util.Log.d("UserSearch", "Showing empty state (no search)");
                // Show empty state (no search yet)
                binding.emptyState.setVisibility(View.VISIBLE);
                binding.noResultsState.setVisibility(View.GONE);
            } else {
                // Show no results state (searched but nothing found)
                binding.emptyState.setVisibility(View.GONE);
                binding.noResultsState.setVisibility(View.VISIBLE);
            }
        } else {
            binding.emptyState.setVisibility(View.GONE);
            binding.noResultsState.setVisibility(View.GONE);
            binding.usersRecyclerView.setVisibility(View.VISIBLE);
            adapter.setUsers(filteredUsers);
        }
    }

    @Override
    public void onUserClick(User user) {
        // Create or find existing conversation
        createOrFindConversation(user);
    }

    private void createOrFindConversation(User otherUser) {
        // Check if conversation already exists
        conversationsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String existingConversationId = null;

                // Look for existing conversation
                for (DataSnapshot convSnapshot : snapshot.getChildren()) {
                    Conversation conv = convSnapshot.getValue(Conversation.class);
                    if (conv != null && conv.participantIds != null) {
                        String[] participants = conv.participantIds.split(",");
                        boolean hasCurrentUser = false;
                        boolean hasOtherUser = false;

                        for (String participantId : participants) {
                            String trimmedId = participantId.trim();
                            if (trimmedId.equals(currentUser.getUid())) {
                                hasCurrentUser = true;
                            }
                            if (trimmedId.equals(otherUser.userId)) {
                                hasOtherUser = true;
                            }
                        }

                        if (hasCurrentUser && hasOtherUser && participants.length == 2) {
                            existingConversationId = conv.conversationId;
                            break;
                        }
                    }
                }

                if (existingConversationId != null) {
                    // Open existing conversation
                    openChat(existingConversationId, otherUser);
                } else {
                    // Create new conversation
                    createNewConversation(otherUser);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(UserSearchActivity.this, "Error checking conversations", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createNewConversation(User otherUser) {
        String conversationId = conversationsRef.push().getKey();
        if (conversationId == null) return;

        Conversation conversation = new Conversation();
        conversation.conversationId = conversationId;
        conversation.conversationName = otherUser.displayName != null ? otherUser.displayName : otherUser.username;
        conversation.conversationType = "direct";
        conversation.participantIds = currentUser.getUid() + "," + otherUser.userId;
        conversation.lastMessage = "";
        conversation.lastMessageTimestamp = System.currentTimeMillis();
        conversation.createdAt = System.currentTimeMillis();
        conversation.updatedAt = System.currentTimeMillis();
        conversation.unreadCount = 0;
        conversation.isMuted = false;
        conversation.isArchived = false;

        conversationsRef.child(conversationId).setValue(conversation)
                .addOnSuccessListener(aVoid -> {
                    openChat(conversationId, otherUser);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to create conversation", Toast.LENGTH_SHORT).show();
                });
    }

    private void openChat(String conversationId, User otherUser) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("conversationId", conversationId);
        intent.putExtra("otherUserId", otherUser.userId);
        intent.putExtra("otherUserName", otherUser.displayName != null ? otherUser.displayName : otherUser.username);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        // Close keyboard before finishing
        android.view.inputmethod.InputMethodManager imm =
            (android.view.inputmethod.InputMethodManager) getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
        super.onBackPressed();
    }
}
