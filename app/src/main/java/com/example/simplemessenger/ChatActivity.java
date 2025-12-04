package com.example.simplemessenger;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.simplemessenger.databinding.ChatScreenBinding;
import com.example.simplemessenger.data.model.Message;
import com.example.simplemessenger.data.model.User;
import com.example.simplemessenger.ui.adapter.MessageAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class ChatActivity extends AppCompatActivity implements MessageAdapter.OnMessageClickListener {

    private ChatScreenBinding binding;
    private MessageAdapter adapter;
    private List<Message> messages = new ArrayList<>();
    
    private DatabaseReference messagesRef;
    private DatabaseReference conversationsRef;
    private DatabaseReference typingRef;
    private DatabaseReference usersRef;
    
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    
    private String conversationId;
    private String otherUserId;
    private String otherUserName;
    private boolean isTyping = false;
    
    private ChildEventListener messageListener;
    private ValueEventListener typingListener;
    private ValueEventListener onlineStatusListener;

    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ChatScreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize image picker
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            uploadImage(imageUri);
                        }
                    }
                });

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Get conversation details from intent
        conversationId = getIntent().getStringExtra("conversationId");
        otherUserId = getIntent().getStringExtra("otherUserId");
        otherUserName = getIntent().getStringExtra("otherUserName");

        if (conversationId == null || otherUserId == null) {
            Toast.makeText(this, "Invalid conversation", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Setup toolbar
        binding.toolbar.setTitle(otherUserName != null ? otherUserName : "Chat");
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        // Setup call buttons
        binding.voiceCallButton.setOnClickListener(v -> initiateCall("voice"));
        binding.videoCallButton.setOnClickListener(v -> initiateCall("video"));

        // Initialize Firebase references
        messagesRef = FirebaseDatabase.getInstance().getReference("messages").child(conversationId);
        conversationsRef = FirebaseDatabase.getInstance().getReference("conversations").child(conversationId);
        typingRef = FirebaseDatabase.getInstance().getReference("typing").child(conversationId);
        usersRef = FirebaseDatabase.getInstance().getReference("users");

        setupRecyclerView();
        setupInputListeners();
        loadMessages();
        listenToTyping();
        listenToOnlineStatus();
    }

    private void setupRecyclerView() {
        adapter = new MessageAdapter(currentUser.getUid(), this);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        binding.messagesRecyclerView.setLayoutManager(layoutManager);
        binding.messagesRecyclerView.setAdapter(adapter);

        // Scroll to bottom when keyboard appears and hide emoji picker
        binding.messagesRecyclerView.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (bottom < oldBottom) {
                // Keyboard appeared - hide emoji picker
                hideEmojiPicker();
                binding.messagesRecyclerView.postDelayed(() -> {
                    if (messages.size() > 0) {
                        binding.messagesRecyclerView.smoothScrollToPosition(messages.size() - 1);
                    }
                }, 100);
            }
        });

        // Show/hide scroll to bottom FAB based on scroll position
        binding.messagesRecyclerView.addOnScrollListener(new androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull androidx.recyclerview.widget.RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager lm = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (lm != null) {
                    int lastVisiblePosition = lm.findLastCompletelyVisibleItemPosition();
                    int totalItems = lm.getItemCount();

                    // Show FAB if not at bottom
                    if (totalItems > 0 && lastVisiblePosition < totalItems - 3) {
                        binding.scrollToBottomFab.show();
                    } else {
                        binding.scrollToBottomFab.hide();
                    }
                }
            }
        });

        // Scroll to bottom FAB click
        binding.scrollToBottomFab.setOnClickListener(v -> {
            if (messages.size() > 0) {
                binding.messagesRecyclerView.smoothScrollToPosition(messages.size() - 1);
            }
        });
    }

    private void setupInputListeners() {
        // Send button click
        binding.sendBtn.setOnClickListener(v -> sendMessage());

        // Hide emoji picker when message input is focused
        binding.messageInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                hideEmojiPicker();
            }
        });

        // Typing indicator
        binding.messageInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Update send button state
                binding.sendBtn.setEnabled(s.length() > 0);
                binding.sendBtn.setAlpha(s.length() > 0 ? 1.0f : 0.5f);

                if (s.length() > 0 && !isTyping) {
                    setTypingStatus(true);
                } else if (s.length() == 0 && isTyping) {
                    setTypingStatus(false);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Handle enter key to send
        binding.messageInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

        // Attachment button
        binding.attachBtn.setOnClickListener(v -> showAttachmentOptions());

        // Emoji button
        binding.emojiBtn.setOnClickListener(v -> toggleEmojiPicker());

        // Initialize send button state
        binding.sendBtn.setEnabled(false);
        binding.sendBtn.setAlpha(0.5f);
    }

    private void sendMessage() {
        String messageText = binding.messageInput.getText().toString().trim();

        if (messageText.isEmpty()) {
            return;
        }

        // Create message
        String messageId = messagesRef.push().getKey();
        if (messageId == null) return;

        Message message = new Message(
                messageId,
                conversationId,
                currentUser.getUid(),
                currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "User",
                messageText
        );
        message.timestamp = System.currentTimeMillis();
        message.status = 0; // sending

        // Clear input first for better UX
        binding.messageInput.setText("");

        // Add to local list immediately
        messages.add(message);
        adapter.setMessages(messages);

        // Smooth scroll to bottom
        binding.messagesRecyclerView.postDelayed(() -> {
            binding.messagesRecyclerView.smoothScrollToPosition(messages.size() - 1);
        }, 100);

        // Send to Firebase
        messagesRef.child(messageId).setValue(message)
                .addOnSuccessListener(aVoid -> {
                    // Update message status
                    messagesRef.child(messageId).child("status").setValue(1); // sent

                    // Update conversation
                    updateConversation(messageText);
                })
                .addOnFailureListener(e -> {
                    messagesRef.child(messageId).child("status").setValue(-1); // failed
                    Toast.makeText(this, "Failed to send message", Toast.LENGTH_SHORT).show();
                });

        // Stop typing indicator
        setTypingStatus(false);
    }

    private void updateConversation(String lastMessage) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("lastMessage", lastMessage);
        updates.put("lastMessageTimestamp", System.currentTimeMillis());
        updates.put("lastMessageSenderId", currentUser.getUid());
        updates.put("updatedAt", System.currentTimeMillis());

        conversationsRef.updateChildren(updates);
    }

    private void loadMessages() {
        messageListener = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, String previousChildName) {
                Message message = snapshot.getValue(Message.class);
                if (message != null) {
                    // Check if message already exists (to avoid duplicates from sendMessage)
                    boolean exists = false;
                    for (Message m : messages) {
                        if (m.messageId.equals(message.messageId)) {
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        messages.add(message);
                        adapter.setMessages(messages);
                        binding.messagesRecyclerView.scrollToPosition(messages.size() - 1);
                    }

                    // Mark as read if not sent by current user
                    if (!message.senderId.equals(currentUser.getUid()) && !message.isRead) {
                        markMessageAsRead(message.messageId);
                    }
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, String previousChildName) {
                Message message = snapshot.getValue(Message.class);
                if (message != null) {
                    // Update message in list
                    for (int i = 0; i < messages.size(); i++) {
                        if (messages.get(i).messageId.equals(message.messageId)) {
                            messages.set(i, message);
                            adapter.notifyItemChanged(i);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
                Message message = snapshot.getValue(Message.class);
                if (message != null) {
                    messages.removeIf(m -> m.messageId.equals(message.messageId));
                    adapter.setMessages(messages);
                }
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, String previousChildName) {}

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ChatActivity.this, "Failed to load messages", Toast.LENGTH_SHORT).show();
            }
        };

        messagesRef.orderByChild("timestamp").addChildEventListener(messageListener);
    }

    private void markMessageAsRead(String messageId) {
        messagesRef.child(messageId).child("isRead").setValue(true);
        messagesRef.child(messageId).child("status").setValue(3); // read
    }

    private void setTypingStatus(boolean typing) {
        isTyping = typing;
        if (typing) {
            Map<String, Object> typingData = new HashMap<>();
            typingData.put("userId", currentUser.getUid());
            typingData.put("timestamp", System.currentTimeMillis());
            typingRef.child(currentUser.getUid()).setValue(typingData);
        } else {
            typingRef.child(currentUser.getUid()).removeValue();
        }
    }

    private void listenToTyping() {
        typingListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean someoneTyping = false;

                for (DataSnapshot child : snapshot.getChildren()) {
                    String userId = child.getKey();
                    if (userId != null && !userId.equals(currentUser.getUid())) {
                        Long timestamp = child.child("timestamp").getValue(Long.class);
                        if (timestamp != null && System.currentTimeMillis() - timestamp < 3000) {
                            someoneTyping = true;
                            break;
                        }
                    }
                }

                if (someoneTyping) {
                    binding.typingIndicator.setText(otherUserName + " is typing...");
                    binding.typingIndicator.setVisibility(View.VISIBLE);
                } else {
                    binding.typingIndicator.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        typingRef.addValueEventListener(typingListener);
    }

    private void listenToOnlineStatus() {
        if (otherUserId == null) return;

        onlineStatusListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null && getSupportActionBar() != null) {
                    if (user.isOnline) {
                        getSupportActionBar().setSubtitle("Online");
                    } else if (user.lastSeenTimestamp > 0) {
                        long diff = System.currentTimeMillis() - user.lastSeenTimestamp;
                        String lastSeen;
                        if (diff < 60000) {
                            lastSeen = "Active just now";
                        } else if (diff < 3600000) {
                            lastSeen = "Active " + (diff / 60000) + "m ago";
                        } else if (diff < 86400000) {
                            lastSeen = "Active " + (diff / 3600000) + "h ago";
                        } else {
                            lastSeen = "Active " + (diff / 86400000) + "d ago";
                        }
                        getSupportActionBar().setSubtitle(lastSeen);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        usersRef.child(otherUserId).addValueEventListener(onlineStatusListener);
    }

    @Override
    public void onMessageClick(Message message) {
        // Handle message click (e.g., show options)
    }

    @Override
    public void onMessageLongClick(Message message) {
        showMessageOptions(message);
    }

    private void showMessageOptions(Message message) {
        String[] options;
        boolean isOwnMessage = message.senderId.equals(currentUser.getUid());

        if (isOwnMessage) {
            options = new String[]{"Copy", "Delete", "Forward", "Info"};
        } else {
            options = new String[]{"Copy", "Reply", "Forward", "Info"};
        }

        new AlertDialog.Builder(this)
                .setTitle("Message Options")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // Copy
                            copyMessage(message);
                            break;
                        case 1: // Delete or Reply
                            if (isOwnMessage) {
                                deleteMessage(message);
                            } else {
                                replyToMessage(message);
                            }
                            break;
                        case 2: // Forward
                            forwardMessage(message);
                            break;
                        case 3: // Info
                            showMessageInfo(message);
                            break;
                    }
                })
                .show();
    }

    private void copyMessage(Message message) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("message", message.messageText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Message copied", Toast.LENGTH_SHORT).show();
    }

    private void deleteMessage(Message message) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Message")
                .setMessage("Are you sure you want to delete this message?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    messagesRef.child(message.messageId).removeValue()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Message deleted", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed to delete message", Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void replyToMessage(Message message) {
        // TODO: Implement reply functionality
        Toast.makeText(this, "Reply to: " + message.messageText, Toast.LENGTH_SHORT).show();
    }

    private void forwardMessage(Message message) {
        // TODO: Implement forward functionality
        Toast.makeText(this, "Forward: " + message.messageText, Toast.LENGTH_SHORT).show();
    }

    private void showMessageInfo(Message message) {
        String info = "Sent: " + new java.text.SimpleDateFormat("MMM dd, yyyy HH:mm",
                java.util.Locale.getDefault()).format(new java.util.Date(message.timestamp));

        if (message.senderId.equals(currentUser.getUid())) {
            String status = "";
            switch (message.status) {
                case 0: status = "Sending..."; break;
                case 1: status = "Sent"; break;
                case 2: status = "Delivered"; break;
                case 3: status = "Read"; break;
                default: status = "Failed";
            }
            info += "\nStatus: " + status;
        }

        new AlertDialog.Builder(this)
                .setTitle("Message Info")
                .setMessage(info)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        setTypingStatus(false);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Remove listeners
        if (messageListener != null && messagesRef != null) {
            messagesRef.removeEventListener(messageListener);
        }
        if (typingListener != null && typingRef != null) {
            typingRef.removeEventListener(typingListener);
        }
        if (onlineStatusListener != null && usersRef != null && otherUserId != null) {
            usersRef.child(otherUserId).removeEventListener(onlineStatusListener);
        }

        setTypingStatus(false);
    }

    private void showAttachmentOptions() {
        String[] options = {"Image", "Camera", "Document"};
        new AlertDialog.Builder(this)
                .setTitle("Send Attachment")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // Image
                            openImagePicker();
                            break;
                        case 1: // Camera
                            Toast.makeText(this, "Camera feature coming soon", Toast.LENGTH_SHORT).show();
                            break;
                        case 2: // Document
                            Toast.makeText(this, "Document feature coming soon", Toast.LENGTH_SHORT).show();
                            break;
                    }
                })
                .show();
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void uploadImage(Uri imageUri) {
        // Show progress
        Toast.makeText(this, "Processing image...", Toast.LENGTH_SHORT).show();

        // Convert image to Base64 and send
        new Thread(() -> {
            try {
                // Compress and convert image to Base64
                android.graphics.Bitmap bitmap = android.provider.MediaStore.Images.Media.getBitmap(
                        getContentResolver(), imageUri);

                // Resize image to max 800x800 for chat images
                int maxSize = 800;
                int width = bitmap.getWidth();
                int height = bitmap.getHeight();
                float ratio = Math.min((float) maxSize / width, (float) maxSize / height);
                int newWidth = Math.round(width * ratio);
                int newHeight = Math.round(height * ratio);

                android.graphics.Bitmap resized = android.graphics.Bitmap.createScaledBitmap(
                        bitmap, newWidth, newHeight, true);

                // Convert to Base64
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                resized.compress(android.graphics.Bitmap.CompressFormat.JPEG, 75, baos);
                byte[] imageBytes = baos.toByteArray();
                String base64Image = "data:image/jpeg;base64," +
                        android.util.Base64.encodeToString(imageBytes, android.util.Base64.DEFAULT);

                // Send message on main thread
                runOnUiThread(() -> {
                    sendImageMessage(base64Image);
                    Toast.makeText(this, "Image sent", Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Failed to process image", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void sendImageMessage(String imageUrl) {
        String messageId = messagesRef.push().getKey();
        if (messageId == null) return;

        Message message = new Message();
        message.messageId = messageId;
        message.conversationId = conversationId;
        message.senderId = currentUser.getUid();
        message.senderName = currentUser.getDisplayName();
        message.messageText = "[Image]";
        message.imageUrl = imageUrl;
        message.timestamp = System.currentTimeMillis();
        message.status = 0;

        messagesRef.child(messageId).setValue(message)
                .addOnSuccessListener(aVoid -> {
                    updateConversation("[Image]");
                    messagesRef.child(messageId).child("status").setValue(1);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to send image", Toast.LENGTH_SHORT).show();
                });
    }

    private void toggleEmojiPicker() {
        if (binding.emojiPickerContainer.getVisibility() == View.VISIBLE) {
            hideEmojiPicker();
        } else {
            // Hide keyboard before showing emoji picker
            android.view.inputmethod.InputMethodManager imm =
                    (android.view.inputmethod.InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(binding.messageInput.getWindowToken(), 0);
            }
            // Small delay to let keyboard hide first
            binding.messageInput.postDelayed(this::showEmojiPicker, 100);
        }
    }

    private void showEmojiPicker() {
        // Inflate emoji picker layout
        View emojiPickerView = getLayoutInflater().inflate(R.layout.emoji_picker_layout, binding.emojiPickerContainer, false);
        binding.emojiPickerContainer.removeAllViews();
        binding.emojiPickerContainer.addView(emojiPickerView);
        binding.emojiPickerContainer.setVisibility(View.VISIBLE);

        // Setup close button
        android.widget.ImageButton closeButton = emojiPickerView.findViewById(R.id.closeEmojiPicker);
        closeButton.setOnClickListener(v -> hideEmojiPicker());

        // Setup tabs and RecyclerView
        com.google.android.material.tabs.TabLayout tabLayout = emojiPickerView.findViewById(R.id.emojiCategoryTabs);
        androidx.recyclerview.widget.RecyclerView emojiRecyclerView = emojiPickerView.findViewById(R.id.emojiRecyclerView);

        // Setup RecyclerView with GridLayoutManager
        androidx.recyclerview.widget.GridLayoutManager gridLayoutManager =
                new androidx.recyclerview.widget.GridLayoutManager(this, 8);
        emojiRecyclerView.setLayoutManager(gridLayoutManager);

        // Setup adapter
        com.example.simplemessenger.ui.adapter.EmojiAdapter emojiAdapter =
                new com.example.simplemessenger.ui.adapter.EmojiAdapter(emoji -> {
                    // Insert emoji at cursor position
                    int cursorPosition = binding.messageInput.getSelectionStart();
                    String currentText = binding.messageInput.getText().toString();
                    String newText = currentText.substring(0, cursorPosition) + emoji +
                                   currentText.substring(cursorPosition);
                    binding.messageInput.setText(newText);
                    binding.messageInput.setSelection(cursorPosition + emoji.length());
                });
        emojiRecyclerView.setAdapter(emojiAdapter);

        // Get emoji categories
        Map<String, List<String>> categories = com.example.simplemessenger.util.EmojiPickerHelper.getEmojiCategories();
        List<String> categoryNames = new ArrayList<>(categories.keySet());

        // Add "Recent" tab first
        tabLayout.addTab(tabLayout.newTab().setText("🕒 Recent"));
        for (String categoryName : categoryNames) {
            tabLayout.addTab(tabLayout.newTab().setText(categoryName));
        }

        // Set initial emojis (Recent)
        emojiAdapter.setEmojis(com.example.simplemessenger.util.EmojiPickerHelper.getRecentEmojis());

        // Handle tab selection
        tabLayout.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                int position = tab.getPosition();
                if (position == 0) {
                    // Recent emojis
                    emojiAdapter.setEmojis(com.example.simplemessenger.util.EmojiPickerHelper.getRecentEmojis());
                } else {
                    // Category emojis
                    String categoryName = categoryNames.get(position - 1);
                    emojiAdapter.setEmojis(categories.get(categoryName));
                }
                emojiRecyclerView.scrollToPosition(0);
            }

            @Override
            public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
        });
    }

    private void hideEmojiPicker() {
        binding.emojiPickerContainer.setVisibility(View.GONE);
        binding.emojiPickerContainer.removeAllViews();
    }

    private void initiateCall(String callType) {
        // Create a call record in Firebase
        DatabaseReference callsRef = FirebaseDatabase.getInstance().getReference("calls");
        String callId = callsRef.push().getKey();
        if (callId == null) {
            Toast.makeText(this, "Failed to create call ID", Toast.LENGTH_SHORT).show();
            return;
        }

        com.example.simplemessenger.model.Call call = new com.example.simplemessenger.model.Call();
        call.setCallId(callId);
        call.setCallerId(currentUser.getUid());
        call.setCallerName(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "Unknown");
        call.setReceiverId(otherUserId);
        call.setReceiverName(otherUserName != null ? otherUserName : "Unknown");
        call.setCallType(callType);
        call.setCallStatus("missed"); // Set as missed for demo
        call.setTimestamp(System.currentTimeMillis());
        call.setDuration(0);
        call.setIncoming(false);

        android.util.Log.d("ChatActivity", "Initiating " + callType + " call to " + otherUserName);

        callsRef.child(callId).setValue(call)
                .addOnSuccessListener(aVoid -> {
                    android.util.Log.d("ChatActivity", "Call saved successfully: " + callId);
                    String callTypeText = "video".equals(callType) ? "Video" : "Voice";
                    Toast.makeText(this, callTypeText + " call saved! Check Calls tab.",
                            Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    android.util.Log.e("ChatActivity", "Failed to save call", e);
                    Toast.makeText(this, "Failed to initiate call: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }
}
