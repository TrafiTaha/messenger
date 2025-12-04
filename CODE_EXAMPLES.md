# SimpleMessenger - Code Examples & Implementation Guide

This document provides code examples for implementing common messenger app features.

## Table of Contents
1. [Sending Messages](#sending-messages)
2. [Receiving Messages](#receiving-messages)
3. [User Authentication](#user-authentication)
4. [Loading Conversations](#loading-conversations)
5. [Real-time Listeners](#real-time-listeners)
6. [Image Uploads](#image-uploads)
7. [Push Notifications](#push-notifications)

---

## Sending Messages

### Step 1: Create Message Service

```java
// MessageService.java
package com.example.simplemessenger.data.service;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.simplemessenger.data.model.Message;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MessageService {
    
    private DatabaseReference messagesRef;
    private MutableLiveData<String> sendStatus = new MutableLiveData<>();
    
    public MessageService() {
        messagesRef = FirebaseDatabase.getInstance().getReference("messages");
    }
    
    // Send message
    public void sendMessage(String conversationId, Message message) {
        String messageId = messagesRef.child(conversationId).push().getKey();
        
        if (messageId != null) {
            message.messageId = messageId;
            message.status = 0; // sending
            
            messagesRef.child(conversationId).child(messageId).setValue(message)
                .addOnSuccessListener(aVoid -> {
                    message.status = 1; // sent
                    sendStatus.setValue("Message sent successfully");
                })
                .addOnFailureListener(e -> {
                    message.status = -1; // failed
                    sendStatus.setValue("Failed to send message: " + e.getMessage());
                });
        }
    }
    
    public LiveData<String> getSendStatus() {
        return sendStatus;
    }
}
```

### Step 2: Use in Fragment

```java
// ChatFragment.java
public class ChatFragment extends Fragment {
    
    private MessageService messageService;
    private MessageAdapter adapter;
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        messageService = new MessageService();
        setupSendButton();
    }
    
    private void setupSendButton() {
        binding.sendBtn.setOnClickListener(v -> {
            String messageText = binding.messageInput.getText().toString().trim();
            
            if (!messageText.isEmpty()) {
                Message message = new Message(
                    UUID.randomUUID().toString(),
                    conversationId,
                    currentUserId,
                    currentUserName,
                    messageText
                );
                
                messageService.sendMessage(conversationId, message);
                binding.messageInput.setText("");
                adapter.addMessage(message);
            }
        });
    }
}
```

---

## Receiving Messages

### Real-time Message Listener

```java
// ChatViewModel.java
public class ChatViewModel extends ViewModel {
    
    private LiveData<List<Message>> messages;
    private DatabaseReference messagesRef;
    
    public ChatViewModel(String conversationId) {
        messagesRef = FirebaseDatabase.getInstance()
            .getReference("messages").child(conversationId);
        
        messages = new LiveData<List<Message>>() {
            @Override
            protected void onActive() {
                messagesRef.orderByChild("timestamp")
                    .addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            List<Message> messageList = new ArrayList<>();
                            for (DataSnapshot ds : snapshot.getChildren()) {
                                Message msg = ds.getValue(Message.class);
                                if (msg != null) messageList.add(msg);
                            }
                            setValue(messageList);
                        }
                        
                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            // Handle error
                        }
                    });
            }
        };
    }
    
    public LiveData<List<Message>> getMessages() {
        return messages;
    }
}
```

---

## User Authentication

### Sign Up

```java
// AuthService.java
public class AuthService {
    
    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;
    private MutableLiveData<AuthResult> authResult = new MutableLiveData<>();
    
    public AuthService() {
        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("users");
    }
    
    public void signUp(String email, String password, String username, String displayName) {
        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    String userId = task.getResult().getUser().getUid();
                    
                    // Create user profile
                    User user = new User(userId, username, email, displayName);
                    user.isOnline = true;
                    user.lastSeenTimestamp = System.currentTimeMillis();
                    
                    usersRef.child(userId).setValue(user)
                        .addOnSuccessListener(aVoid -> 
                            authResult.setValue(new AuthResult(true, "Signup successful"))
                        )
                        .addOnFailureListener(e -> 
                            authResult.setValue(new AuthResult(false, e.getMessage()))
                        );
                } else {
                    authResult.setValue(new AuthResult(false, 
                        task.getException().getMessage()));
                }
            });
    }
}
```

### Login

```java
public void login(String email, String password) {
    mAuth.signInWithEmailAndPassword(email, password)
        .addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String userId = task.getResult().getUser().getUid();
                
                // Update user online status
                usersRef.child(userId).child("isOnline").setValue(true);
                usersRef.child(userId).child("lastSeenTimestamp")
                    .setValue(System.currentTimeMillis());
                
                authResult.setValue(new AuthResult(true, "Login successful"));
            } else {
                authResult.setValue(new AuthResult(false, 
                    task.getException().getMessage()));
            }
        });
}

public void logout() {
    String userId = mAuth.getCurrentUser().getUid();
    usersRef.child(userId).child("isOnline").setValue(false);
    usersRef.child(userId).child("lastSeenTimestamp")
        .setValue(System.currentTimeMillis());
    
    mAuth.signOut();
}
```

---

## Loading Conversations

### Fetch Conversations

```java
// ConversationService.java
public class ConversationService {
    
    private DatabaseReference conversationsRef;
    private MutableLiveData<List<Conversation>> conversations = new MutableLiveData<>();
    
    public ConversationService() {
        conversationsRef = FirebaseDatabase.getInstance()
            .getReference("conversations");
    }
    
    public void loadConversations(String userId) {
        conversationsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Conversation> convList = new ArrayList<>();
                
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Conversation conv = ds.getValue(Conversation.class);
                    
                    // Filter conversations where user is participant
                    if (conv != null && conv.participantIds != null && 
                        conv.participantIds.contains(userId)) {
                        convList.add(conv);
                    }
                }
                
                // Sort by timestamp descending
                convList.sort((a, b) -> 
                    Long.compare(b.lastMessageTimestamp, a.lastMessageTimestamp)
                );
                
                conversations.setValue(convList);
            }
            
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("ConversationService", "Error loading: " + error.getMessage());
            }
        });
    }
    
    public LiveData<List<Conversation>> getConversations() {
        return conversations;
    }
}
```

---

## Real-time Listeners

### Typing Indicator

```java
// TypingService.java
public class TypingService {
    
    private DatabaseReference typingRef;
    
    public TypingService(String conversationId) {
        typingRef = FirebaseDatabase.getInstance()
            .getReference("typing").child(conversationId);
    }
    
    public void setTyping(String userId, boolean isTyping) {
        if (isTyping) {
            typingRef.child(userId).setValue(System.currentTimeMillis());
        } else {
            typingRef.child(userId).removeValue();
        }
    }
    
    public void listenToTyping(Consumer<String> onTyping) {
        typingRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                StringBuilder typingUsers = new StringBuilder();
                
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Long timestamp = ds.getValue(Long.class);
                    if (timestamp != null) {
                        // Check if recent (within 3 seconds)
                        if (System.currentTimeMillis() - timestamp < 3000) {
                            if (typingUsers.length() > 0) {
                                typingUsers.append(", ");
                            }
                            typingUsers.append(ds.getKey());
                        }
                    }
                }
                
                if (typingUsers.length() > 0) {
                    onTyping.accept(typingUsers.toString() + " is typing...");
                }
            }
            
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
```

### Online Status

```java
// UserPresenceService.java
public class UserPresenceService {
    
    private DatabaseReference usersRef;
    private MutableLiveData<Boolean> userStatus = new MutableLiveData<>();
    
    public UserPresenceService(String userId) {
        usersRef = FirebaseDatabase.getInstance()
            .getReference("users").child(userId);
    }
    
    public void monitorUserStatus() {
        usersRef.child("isOnline").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Boolean isOnline = snapshot.getValue(Boolean.class);
                userStatus.setValue(isOnline != null && isOnline);
            }
            
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
    
    public LiveData<Boolean> getUserStatus() {
        return userStatus;
    }
}
```

---

## Image Uploads

### Upload Profile Picture

```java
// ImageUploadService.java
public class ImageUploadService {
    
    private StorageReference storageRef;
    private MutableLiveData<String> uploadProgress = new MutableLiveData<>();
    
    public ImageUploadService() {
        storageRef = FirebaseStorage.getInstance().getReference();
    }
    
    public void uploadProfileImage(String userId, Uri imageUri) {
        StorageReference profileRef = storageRef
            .child("users/" + userId + "/profile.jpg");
        
        profileRef.putFile(imageUri)
            .addOnProgressListener(snapshot -> {
                double progress = (100.0 * snapshot.getBytesTransferred()) / snapshot.getTotalByteCount();
                uploadProgress.setValue("Uploading: " + (int) progress + "%");
            })
            .addOnSuccessListener(taskSnapshot -> 
                profileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    // Update user profile with image URL
                    DatabaseReference userRef = FirebaseDatabase.getInstance()
                        .getReference("users").child(userId);
                    userRef.child("profileImageUrl").setValue(uri.toString());
                    uploadProgress.setValue("Upload complete");
                })
            )
            .addOnFailureListener(e -> 
                uploadProgress.setValue("Upload failed: " + e.getMessage())
            );
    }
    
    public LiveData<String> getUploadProgress() {
        return uploadProgress;
    }
}
```

### Share Image in Chat

```java
public void shareImageInChat(String conversationId, Uri imageUri) {
    String messageId = UUID.randomUUID().toString();
    StorageReference imageRef = FirebaseStorage.getInstance().getReference()
        .child("messages/" + conversationId + "/" + messageId + ".jpg");
    
    imageRef.putFile(imageUri)
        .addOnSuccessListener(taskSnapshot ->
            imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                Message imageMessage = new Message(
                    messageId, conversationId, currentUserId, currentUserName, ""
                );
                imageMessage.type = "image";
                imageMessage.imageUrl = uri.toString();
                
                // Save to database
                FirebaseDatabase.getInstance()
                    .getReference("messages")
                    .child(conversationId)
                    .child(messageId)
                    .setValue(imageMessage);
            })
        );
}
```

---

## Push Notifications

### Handle Incoming Notifications

```java
// MessagingService.java (Already in project)
@Override
public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
    // Extract notification data
    String title = remoteMessage.getNotification().getTitle();
    String body = remoteMessage.getNotification().getBody();
    String conversationId = remoteMessage.getData().get("conversationId");
    
    // Create notification
    createNotification(title, body, conversationId);
}

private void createNotification(String title, String body, String conversationId) {
    NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "messages")
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(body)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT);
    
    Intent intent = new Intent(this, MainActivity.class);
    intent.putExtra("conversationId", conversationId);
    
    PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    
    builder.setContentIntent(pendingIntent);
    
    NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
    notificationManager.notify(conversationId.hashCode(), builder.build());
}
```

### Send Notification from Server

```javascript
// Example Firebase Cloud Functions (Node.js)
const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

exports.sendMessageNotification = functions.database
    .ref("/messages/{conversationId}/{messageId}")
    .onCreate((snapshot, context) => {
        const message = snapshot.val();
        const conversationId = context.params.conversationId;
        
        // Get conversation participants
        return admin.database()
            .ref(`conversations/${conversationId}`)
            .once("value")
            .then((snap) => {
                const conv = snap.val();
                const participants = conv.participantIds;
                
                // Get device tokens for participants (except sender)
                const promises = participants
                    .filter(uid => uid !== message.senderId)
                    .map(uid =>
                        admin.database()
                            .ref(`users/${uid}/deviceTokens`)
                            .once("value")
                    );
                
                return Promise.all(promises);
            })
            .then((snapshots) => {
                const tokens = [];
                snapshots.forEach(snap => {
                    if (snap.val()) {
                        Object.values(snap.val()).forEach(token => tokens.push(token));
                    }
                });
                
                if (tokens.length === 0) return;
                
                // Send notification
                return admin.messaging().sendMulticast({
                    tokens: tokens,
                    notification: {
                        title: message.senderName,
                        body: message.messageText,
                    },
                    data: {
                        conversationId: conversationId,
                    },
                });
            });
    });
```

---

## Common Patterns

### ViewModel with Repository

```java
// ConversationViewModel.java
public class ConversationViewModel extends ViewModel {
    
    private ConversationRepository repository;
    private LiveData<List<Conversation>> conversations;
    
    public ConversationViewModel(ConversationRepository repository) {
        this.repository = repository;
        this.conversations = repository.getConversations();
    }
    
    public void loadConversations(String userId) {
        repository.loadConversations(userId);
    }
    
    public LiveData<List<Conversation>> getConversations() {
        return conversations;
    }
}
```

### Error Handling

```java
// Safe API calls
try {
    messageService.sendMessage(conversationId, message);
} catch (Exception e) {
    Log.e("SendMessage", "Error: ", e);
    Toast.makeText(context, "Failed to send message", Toast.LENGTH_SHORT).show();
}
```

---

## Testing

```java
// MessageServiceTest.java
@RunWith(AndroidJUnit4.class)
public class MessageServiceTest {
    
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();
    
    private MessageService messageService;
    
    @Before
    public void setUp() {
        messageService = new MessageService();
    }
    
    @Test
    public void testSendMessage() {
        Message message = new Message("1", "conv1", "user1", "User One", "Hello");
        messageService.sendMessage("conv1", message);
        
        assertNotNull(message.messageId);
        assertEquals(1, message.status); // sent
    }
}
```

---

## Performance Tips

1. **Use pagination** for message lists
2. **Lazy load** user profiles
3. **Cache** images with Glide
4. **Batch** database updates
5. **Use indexes** in Firebase

---

For more examples, check the official Firebase documentation:
https://firebase.google.com/docs/database/android/start
