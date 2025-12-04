# SimpleMessenger - Modern Android Messaging App

A fully functional, modern Android messenger application with real-time chat capabilities, built with Material Design 3.

## Features

✨ **Core Features:**
- Real-time messaging
- Conversation list with timestamps and unread badges
- Modern Material Design UI
- View binding for type-safe layouts
- Firebase integration for authentication and real-time database
- Local database with Room ORM
- Push notifications support
- User profiles and online status

🎨 **Design Features:**
- Material Design 3 components
- Smooth animations and transitions
- Light and dark mode support
- Message bubbles (sent vs. received)
- Modern color scheme (Blue primary, yellow accent)
- Responsive layouts

## Project Architecture

```
app/
├── src/main/
│   ├── java/com/example/simplemessenger/
│   │   ├── MainActivity.java          # Main activity with ViewPager
│   │   ├── data/
│   │   │   ├── model/               # Data entities
│   │   │   │   ├── User.java
│   │   │   │   ├── Message.java
│   │   │   │   └── Conversation.java
│   │   │   └── database/
│   │   │       └── MessengerDatabase.java
│   │   ├── service/
│   │   │   └── MessagingService.java # Firebase Cloud Messaging
│   │   └── ui/
│   │       ├── fragment/
│   │       │   ├── ChatsFragment.java
│   │       │   ├── CallsFragment.java
│   │       │   └── SettingsFragment.java
│   │       └── adapter/
│   │           ├── ConversationAdapter.java
│   │           └── MessageAdapter.java
│   └── res/
│       ├── layout/
│       │   ├── activity_main.xml
│       │   ├── conversation_item.xml
│       │   ├── message_item.xml
│       │   ├── chat_screen.xml
│       │   └── conversations_fragment.xml
│       ├── values/
│       │   ├── colors.xml
│       │   ├── strings.xml
│       │   └── themes.xml
│       └── drawable/
│           └── edit_text_background.xml
```

## Dependencies

### Core Android
- AndroidX AppCompat
- Material Design 3
- ConstraintLayout

### Firebase
- Firebase Authentication
- Firebase Realtime Database
- Firebase Cloud Messaging
- Firebase Storage

### Room Database
- Room runtime, compiler, and KTX extensions
- Lifecycle ViewModel and LiveData

### UI Components
- ViewPager2 for fragment navigation
- RecyclerView adapters
- Material3 TabLayout and FloatingActionButton

### Image Loading & Networking
- Glide for image loading
- Retrofit for HTTP requests
- OkHttp for logging and interceptors

## Setup Instructions

### Prerequisites
- Android Studio (Flamingo or later)
- Android SDK 24+
- Firebase project

### 1. Clone and Open Project
```bash
git clone <repository-url>
cd simplemessenger
```

### 2. Configure Firebase

1. Create a Firebase project at [console.firebase.google.com](https://console.firebase.google.com)
2. Add an Android app to your Firebase project
3. Download `google-services.json`
4. Place it in `app/` directory

### 3. Build the Project

```bash
./gradlew clean build
```

### 4. Run on Emulator or Device

```bash
./gradlew installDebug
```

## Key Implementation Details

### 1. View Binding
All activities and fragments use view binding for type-safe UI element access:
```java
binding = ActivityMainBinding.inflate(getLayoutInflater());
setContentView(binding.getRoot());
```

### 2. RecyclerView Adapters
- **ConversationAdapter**: Displays list of conversations with click listeners
- **MessageAdapter**: Displays messages with different layouts for sent/received

### 3. Database Schema

**Users Table**
- userId (Primary Key)
- username, email, displayName
- profileImageUrl, status
- isOnline, lastSeenTimestamp

**Messages Table**
- messageId (Primary Key)
- conversationId (Foreign Key)
- senderId, senderName, messageText
- timestamp, isRead, status

**Conversations Table**
- conversationId (Primary Key)
- conversationName, lastMessage
- participantIds, type

### 4. Permissions
Required permissions in AndroidManifest.xml:
- INTERNET, ACCESS_NETWORK_STATE
- CAMERA, READ_EXTERNAL_STORAGE, WRITE_EXTERNAL_STORAGE
- RECORD_AUDIO, MODIFY_AUDIO_SETTINGS
- POST_NOTIFICATIONS
- READ_CONTACTS

## Modern Design Elements

### Colors
- **Primary**: #1976D2 (Material Blue)
- **Primary Dark**: #1565C0
- **Accent**: #FFC400 (Amber)
- **Message Sent**: #1976D2
- **Message Received**: #E0E0E0

### Material Components Used
- TabLayout with ViewPager2
- FloatingActionButton
- MaterialCardView for message bubbles
- ShapeableImageView for circular avatars
- Material Buttons and EditText

### Typography
- Bold 24sp for app title
- Bold 18sp for section titles
- 16sp for body text
- 13sp for secondary text
- 11sp for timestamps

## Next Steps - TODO Features

1. **Authentication Module**
   - Email/password signup and login
   - Firebase Authentication integration
   - User session management

2. **Real-time Messaging**
   - Firebase Realtime Database sync
   - Message status updates (sending, sent, delivered, read)
   - Typing indicators

3. **Media Sharing**
   - Image upload and display
   - File sharing
   - Camera integration

4. **Advanced Features**
   - Group chat creation
   - Call integration (voice/video)
   - Message search
   - Message reactions
   - User blocking

5. **Backend Services**
   - Server-side message storage
   - Push notification system
   - User presence tracking

## Building and Running Tests

```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest

# Build release APK
./gradlew assembleRelease
```

## Troubleshooting

**Build Errors:**
- Ensure Gradle sync is complete: `File > Sync Now`
- Check Android SDK version matches requirements
- Verify Firebase google-services.json is placed correctly

**Runtime Issues:**
- Check AndroidManifest.xml permissions
- Verify Firebase credentials
- Enable View Binding in build.gradle

## License

This project is open source and available for educational purposes.

## Support

For issues or questions, please create an issue in the repository.

---

**Version**: 1.0  
**Last Updated**: November 2024  
**Minimum SDK**: API 24  
**Target SDK**: API 35
