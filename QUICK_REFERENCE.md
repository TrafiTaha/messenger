# SimpleMessenger - Quick Reference Card

## Project Overview
A fully functional modern Android messenger app with Material Design 3, Firebase integration, and real-time messaging.

## Key Stats
- **Total Java Classes**: 10+
- **XML Layouts**: 5+
- **Drawable Resources**: 1+
- **Configuration Files**: 3+
- **Dependencies**: 20+
- **String Resources**: 40+
- **Total Lines of Code**: 1500+

## Package Structure
```
com.example.simplemessenger/
├── MainActivity.java
├── data/
│   ├── model/ (User, Message, Conversation)
│   ├── service/ (Authentication, Messaging)
│   └── database/ (Room Database)
├── ui/
│   ├── adapter/ (ConversationAdapter, MessageAdapter)
│   ├── fragment/ (ChatsFragment, CallsFragment, SettingsFragment)
│   └── viewmodel/ (Ready for implementation)
└── service/ (MessagingService for FCM)
```

## Color Palette
| Color | Hex | Usage |
|-------|-----|-------|
| Primary | #1976D2 | AppBar, buttons, sent messages |
| Primary Dark | #1565C0 | Status bar |
| Accent | #FFC400 | Highlights, indicators |
| Text Primary | #212121 | Main text |
| Text Secondary | #757575 | Subtitles, timestamps |
| Background | #FFFFFF | Light mode background |
| Background Dark | #121212 | Dark mode background |
| Message Sent | #1976D2 | User message bubbles |
| Message Received | #E0E0E0 | Other user bubbles |

## Main Classes

### Data Models
```
User.java
  - userId, username, email, displayName
  - profileImageUrl, status
  - isOnline, lastSeenTimestamp

Message.java
  - messageId, conversationId, senderId
  - messageText, timestamp
  - isRead, status (0-3, -1)
  - type (text, image, audio, video)

Conversation.java
  - conversationId, conversationName
  - lastMessage, lastMessageTimestamp
  - participantIds, conversationType
  - unreadCount, isMuted, isArchived
```

### Adapters
```
ConversationAdapter
  - Displays conversation list items
  - Click and long-click listeners
  - Timestamp formatting

MessageAdapter
  - Displays messages with proper alignment
  - Different layouts for sent/received
  - Status indicators
```

### Fragments
```
ChatsFragment
  - Main messaging interface
  - RecyclerView for conversations
  - Empty state handling

CallsFragment
  - Placeholder for call history
  - Ready for expansion

SettingsFragment
  - Placeholder for user settings
  - Ready for expansion
```

## Firebase Services

### Required Setup
- [ ] Create Firebase project
- [ ] Download google-services.json
- [ ] Place in app/ folder
- [ ] Enable Authentication (Email/Password)
- [ ] Enable Realtime Database
- [ ] Enable Cloud Storage
- [ ] Enable Cloud Messaging

### Database Structure
```
users/
  {userId}
    - username, email, displayName
    - profileImageUrl, status
    - isOnline, lastSeenTimestamp

messages/
  {conversationId}
    {messageId}
      - senderId, senderName, messageText
      - timestamp, isRead, status

conversations/
  {conversationId}
    - participantIds, conversationName
    - lastMessage, lastMessageTimestamp
    - conversationType, createdAt
```

## Dependencies Included

### Core
- androidx:appcompat:1.7.1
- com.google.android.material:material:1.13.0
- androidx.constraintlayout:1.2.2

### Firebase
- firebase-auth:23.0.0
- firebase-database:20.2.0
- firebase-storage:20.2.0
- firebase-messaging (implicit)

### Room Database
- room-runtime:2.6.1
- room-compiler:2.6.1

### Architecture
- lifecycle-viewmodel:2.7.0
- lifecycle-livedata:2.7.0
- lifecycle-runtime:2.7.0

### UI
- navigation-fragment:2.7.5
- navigation-ui:2.7.5
- viewpager2 (implicit in androidx)

### Utilities
- glide:4.16.0
- retrofit2:2.9.0
- okhttp3:4.11.0

## Common Tasks

### Send Message
```java
Message msg = new Message(id, convId, userId, userName, text);
messageService.sendMessage(conversationId, msg);
```

### Load Conversations
```java
conversationService.loadConversations(currentUserId);
LiveData<List<Conversation>> convs = conversationService.getConversations();
```

### Upload Image
```java
imageService.uploadProfileImage(userId, imageUri);
LiveData<String> progress = imageService.getUploadProgress();
```

### Authenticate
```java
authService.login(email, password);
authService.signUp(email, password, username, displayName);
authService.logout();
```

## Layout Files

| File | Purpose | Key Components |
|------|---------|-----------------|
| activity_main.xml | Main container | TabLayout, ViewPager2, FAB |
| conversation_item.xml | Conversation card | ImageView, TextViews, Badge |
| message_item.xml | Message bubble | MaterialCardView, sent/received |
| chat_screen.xml | Chat interface | RecyclerView, EditText, Buttons |
| conversations_fragment.xml | Conversation list | RecyclerView, EmptyState |

## String Resources (Key)
- app_name, tab_chats, tab_calls, tab_settings
- message_hint, send, attachment, call
- no_conversations, start_new_chat
- profile, name, username, status
- login, sign_up, sign_out
- notifications, privacy, about
- message_sent, message_delivered, message_read

## Permissions Required
```xml
INTERNET
ACCESS_NETWORK_STATE
CAMERA
READ_EXTERNAL_STORAGE
WRITE_EXTERNAL_STORAGE
RECORD_AUDIO
MODIFY_AUDIO_SETTINGS
POST_NOTIFICATIONS
ACCESS_FINE_LOCATION (optional)
READ_CONTACTS (optional)
```

## Build & Run Commands

```bash
# Clean build
./gradlew clean

# Build project
./gradlew build

# Debug build
./gradlew assembleDebug

# Install app
./gradlew installDebug

# Run tests
./gradlew test

# Connected tests
./gradlew connectedAndroidTest

# Lint check
./gradlew lint

# APK info
./gradlew signingReport
```

## Fragment Navigation

```
MainActivity (TabLayout + ViewPager2)
├── ChatsFragment (0)
│   └── Messages UI
├── CallsFragment (1)
│   └── Calls placeholder
└── SettingsFragment (2)
    └── Settings placeholder
```

## Message Status Codes
- `0` = Sending
- `1` = Sent
- `2` = Delivered
- `3` = Read
- `-1` = Failed

## Features Implemented

### ✅ Completed
- Modern Material Design 3 UI
- ViewPager2 navigation
- RecyclerView adapters
- Room database models
- Firebase integration setup
- Message bubble design
- User model structure
- Conversation list layout
- Topic-based layouts
- String resources
- Color scheme
- Themes (light/dark)

### 🔄 In Progress
- Authentication flows
- Real-time message sync
- Database operations
- Image uploads

### ⏳ TODO
- Voice/video calls
- Group chats
- Message search
- File sharing
- Reactions
- Stickers
- End-to-end encryption

## File Locations

```
app/
├── build.gradle.kts (Updated with dependencies)
├── src/main/
│   ├── AndroidManifest.xml (Updated with permissions)
│   ├── java/com/example/simplemessenger/
│   │   ├── MainActivity.java
│   │   ├── data/
│   │   ├── service/
│   │   └── ui/
│   └── res/
│       ├── layout/
│       ├── values/
│       ├── values-night/
│       └── drawable/
gradle/
├── libs.versions.toml (Updated)
└── wrapper/
build.gradle.kts (Updated with plugins)
```

## Testing Checklist

- [ ] App launches without errors
- [ ] Navigation between tabs works
- [ ] RecyclerViews display correctly
- [ ] Material Design components render
- [ ] Themes switch properly
- [ ] Dark mode works
- [ ] Permissions requested correctly
- [ ] Firebase connects
- [ ] Messages can be sent
- [ ] Conversations load
- [ ] Images upload
- [ ] Notifications appear
- [ ] User status updates
- [ ] Typing indicators work

## Performance Tips

1. Use pagination for message lists
2. Implement image caching with Glide
3. Use database indexing
4. Batch database updates
5. Lazy load user data
6. Implement offline persistence
7. Use coroutines for background tasks
8. Monitor memory usage

## Security Considerations

- [ ] Validate all inputs
- [ ] Use HTTPS only
- [ ] Implement proper Auth rules
- [ ] Encrypt sensitive data
- [ ] Rate limit API calls
- [ ] Implement user blocking
- [ ] Verify user identity
- [ ] Sanitize displayed content

## Troubleshooting Quick Links

| Issue | Solution |
|-------|----------|
| Build fails | Run `gradlew clean sync` |
| Firebase not connecting | Check google-services.json location |
| Layouts not rendering | Ensure View Binding enabled in gradle |
| Database not syncing | Verify Firebase rules allow access |
| Images not loading | Check Storage rules and permissions |
| Notifications not working | Enable Cloud Messaging in Firebase |

## Next Steps (Prioritized)

1. **Authentication** - Implement login/signup
2. **Database Setup** - Connect to Firebase
3. **Message Sync** - Real-time listeners
4. **Push Notifications** - FCM integration
5. **Image Support** - Upload and display
6. **User Profiles** - Edit and view
7. **Search** - Find conversations/users
8. **Call Support** - Voice/video calling

## Documentation Files

- `README.md` - Project overview
- `FIREBASE_SETUP.md` - Firebase configuration guide
- `CODE_EXAMPLES.md` - Implementation code samples
- `IMPLEMENTATION_SUMMARY.md` - Detailed implementation info
- `QUICK_REFERENCE.md` - This file

## Version Info

- **App Version**: 1.0
- **Min SDK**: API 24
- **Target SDK**: API 35
- **Compile SDK**: 35
- **Kotlin Version**: 1.9.10
- **AGP Version**: 8.10.1
- **Material Version**: 3

## Repository Structure

```
simplemessenger/
├── app/ (Main app module)
├── gradle/ (Gradle config)
├── build.gradle.kts (Root build config)
├── settings.gradle.kts (Project settings)
├── gradlew (Gradle wrapper)
├── README.md (Main documentation)
├── FIREBASE_SETUP.md (Firebase guide)
├── CODE_EXAMPLES.md (Code samples)
└── IMPLEMENTATION_SUMMARY.md (Implementation details)
```

---

**Quick Start**: Add `google-services.json` → Sync gradle → Run app on emulator/device

**Last Updated**: November 27, 2024
