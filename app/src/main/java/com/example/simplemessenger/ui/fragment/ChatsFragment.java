package com.example.simplemessenger.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.simplemessenger.ChatActivity;
import com.example.simplemessenger.UserSearchActivity;
import com.example.simplemessenger.databinding.ConversationsFragmentBinding;
import com.example.simplemessenger.data.model.Conversation;
import com.example.simplemessenger.ui.adapter.ConversationAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class ChatsFragment extends Fragment implements ConversationAdapter.OnConversationClickListener {

    private ConversationsFragmentBinding binding;
    private ConversationAdapter adapter;
    private List<Conversation> conversations = new ArrayList<>();

    private DatabaseReference conversationsRef;
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private ChildEventListener conversationListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = ConversationsFragmentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            conversationsRef = FirebaseDatabase.getInstance().getReference("conversations");
        }

        setupRecyclerView();
        setupSwipeRefresh();
        setupEmptyState();
        loadConversations();
    }

    private void setupRecyclerView() {
        adapter = new ConversationAdapter(this);
        binding.conversationsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.conversationsRecyclerView.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(
            android.R.color.holo_blue_bright,
            android.R.color.holo_green_light,
            android.R.color.holo_orange_light,
            android.R.color.holo_red_light
        );

        binding.swipeRefresh.setOnRefreshListener(() -> {
            // Reload conversations
            conversations.clear();
            loadConversations();

            // Stop refreshing after 1 second
            binding.swipeRefresh.postDelayed(() -> {
                binding.swipeRefresh.setRefreshing(false);
            }, 1000);
        });
    }

    private void setupEmptyState() {
        binding.startChatBtn.setOnClickListener(v -> {
            // Open user search
            Intent intent = new Intent(getActivity(), UserSearchActivity.class);
            startActivity(intent);
        });
    }

    private void loadConversations() {
        if (currentUser == null || conversationsRef == null) {
            // Show sample data if not logged in
            loadSampleData();
            return;
        }

        // Load real-time conversations from Firebase
        conversationListener = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, String previousChildName) {
                Conversation conversation = snapshot.getValue(Conversation.class);
                if (conversation != null && conversation.participantIds != null &&
                    conversation.participantIds.contains(currentUser.getUid())) {

                    // Check if already exists
                    boolean exists = false;
                    for (Conversation c : conversations) {
                        if (c.conversationId.equals(conversation.conversationId)) {
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        conversations.add(conversation);
                        sortAndUpdateConversations();
                    }
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, String previousChildName) {
                Conversation conversation = snapshot.getValue(Conversation.class);
                if (conversation != null) {
                    for (int i = 0; i < conversations.size(); i++) {
                        if (conversations.get(i).conversationId.equals(conversation.conversationId)) {
                            conversations.set(i, conversation);
                            sortAndUpdateConversations();
                            break;
                        }
                    }
                }
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
                Conversation conversation = snapshot.getValue(Conversation.class);
                if (conversation != null) {
                    conversations.removeIf(c -> c.conversationId.equals(conversation.conversationId));
                    updateUI();
                }
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, String previousChildName) {}

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load conversations", Toast.LENGTH_SHORT).show();
            }
        };

        conversationsRef.addChildEventListener(conversationListener);
    }

    private void loadSampleData() {
        conversations.clear();
        conversations.add(new Conversation("1", "John Doe", "Hey! How are you?"));
        conversations.add(new Conversation("2", "Jane Smith", "See you tomorrow"));
        conversations.add(new Conversation("3", "Team Group", "Great work on the project!"));
        conversations.add(new Conversation("4", "Mom", "Don't forget to call"));
        conversations.add(new Conversation("5", "Project Team", "Meeting at 3 PM"));
        updateUI();
    }

    private void sortAndUpdateConversations() {
        conversations.sort((a, b) -> Long.compare(b.lastMessageTimestamp, a.lastMessageTimestamp));
        updateUI();
    }

    private void updateUI() {
        if (conversations.isEmpty()) {
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.conversationsRecyclerView.setVisibility(View.GONE);
        } else {
            binding.emptyState.setVisibility(View.GONE);
            binding.conversationsRecyclerView.setVisibility(View.VISIBLE);
            adapter.setConversations(conversations);
        }
    }

    @Override
    public void onConversationClick(Conversation conversation) {
        // Navigate to chat screen
        Intent intent = new Intent(getActivity(), ChatActivity.class);
        intent.putExtra("conversationId", conversation.conversationId);
        intent.putExtra("otherUserName", conversation.conversationName);

        // Extract other user ID from participantIds (simplified - assumes 2 participants)
        if (conversation.participantIds != null && currentUser != null) {
            String[] participants = conversation.participantIds.split(",");
            for (String participantId : participants) {
                if (!participantId.trim().equals(currentUser.getUid())) {
                    intent.putExtra("otherUserId", participantId.trim());
                    break;
                }
            }
        }

        startActivity(intent);
    }

    @Override
    public void onConversationLongClick(Conversation conversation) {
        // TODO: Show context menu (delete, mute, archive, etc.)
        Toast.makeText(getContext(), "Long press: " + conversation.conversationName, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        // Remove listener
        if (conversationListener != null && conversationsRef != null) {
            conversationsRef.removeEventListener(conversationListener);
        }
    }
}
