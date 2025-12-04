# Firebase Setup Guide for SimpleMessenger

## Overview
This guide walks you through setting up Firebase for the SimpleMessenger app.

## Step 1: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Click "Add project"
3. Enter project name: "SimpleMessenger"
4. Enable Google Analytics (optional)
5. Click "Create project"

## Step 2: Add Android App to Firebase

1. In Firebase Console, click Android icon
2. Enter package name: `com.example.simplemessenger`
3. Enter app nickname: "SimpleMessenger"
4. Download `google-services.json`
5. Place in `app/` directory of your project

## Step 3: Configure Firebase Services

### 3.1 Enable Authentication

1. Go to **Authentication** in Firebase Console
2. Click "Sign-in method"
3. Enable:
   - ✅ Email/Password
   - ✅ Anonymous (optional)
   - ✅ Google (optional)

### 3.2 Set Up Realtime Database

1. Go to **Realtime Database**
2. Click "Create Database"
3. Choose region (e.g., us-central1)
4. Start in **Test mode** (for development)

**Database Rules (test mode):**
```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```

### 3.3 Configure Cloud Storage

1. Go to **Storage**
2. Click "Get started"
3. Choose same region as database
4. Use test rules

**Storage Rules:**
```json
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### 3.4 Enable Cloud Messaging

1. Go to **Cloud Messaging**
2. Note your Server API Key
3. Enable notifications in app

## Step 4: Database Structure

Create this structure in Realtime Database:

```
simplemessenger/
├── users/
│   ├── {userId}
│   │   ├── username
│   │   ├── email
│   │   ├── displayName
│   │   ├── profileImageUrl
│   │   ├── status
│   │   ├── isOnline
│   │   └── lastSeenTimestamp
│
├── messages/
│   ├── {conversationId}
│   │   ├── {messageId}
│   │   │   ├── senderId
│   │   │   ├── senderName
│   │   │   ├── messageText
│   │   │   ├── timestamp
│   │   │   ├── isRead
│   │   │   └── status
│
└── conversations/
    ├── {conversationId}
    │   ├── participantIds
    │   ├── conversationName
    │   ├── lastMessage
    │   ├── lastMessageTimestamp
    │   ├── conversationType
    │   └── createdAt
```

## Step 5: Update App Configuration

### In `app/build.gradle.kts`:
```kotlin
apply plugin: 'com.google.gms.google-services'

dependencies {
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-storage")
    implementation("com.google.firebase:firebase-messaging")
}
```

## Step 6: Add google-services.json

1. Download `google-services.json` from Firebase Console
2. Place it in `simplemessenger/app/` directory
3. Sync Gradle

## Step 7: Initialize Firebase in App

Update `MainActivity.java`:

```java
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;

public class MainActivity extends AppCompatActivity {
    
    private FirebaseAuth mAuth;
    private FirebaseDatabase mDatabase;
    private FirebaseStorage mStorage;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this);
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance();
        mStorage = FirebaseStorage.getInstance();
        
        // Rest of initialization...
    }
}
```

## Step 8: Implement Authentication

Create `AuthManager.java`:

```java
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.AuthResult;
import com.google.android.gms.tasks.Task;

public class AuthManager {
    private FirebaseAuth mAuth;
    
    public AuthManager() {
        mAuth = FirebaseAuth.getInstance();
    }
    
    // Sign up
    public Task<AuthResult> signUp(String email, String password) {
        return mAuth.createUserWithEmailAndPassword(email, password);
    }
    
    // Login
    public Task<AuthResult> login(String email, String password) {
        return mAuth.signInWithEmailAndPassword(email, password);
    }
    
    // Sign out
    public void signOut() {
        mAuth.signOut();
    }
    
    // Get current user
    public String getCurrentUserId() {
        return mAuth.getCurrentUser() != null ? 
               mAuth.getCurrentUser().getUid() : null;
    }
}
```

## Step 9: Security Rules (Production)

### Realtime Database Rules:
```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "root.child('users').child($uid).exists()",
        ".write": "$uid === auth.uid"
      }
    },
    "messages": {
      "$conversationId": {
        ".read": "root.child('conversations').child($conversationId).child('participants').child(auth.uid).exists()",
        ".write": "root.child('conversations').child($conversationId).child('participants').child(auth.uid).exists()"
      }
    },
    "conversations": {
      "$conversationId": {
        ".read": "root.child('conversations').child($conversationId).child('participants').child(auth.uid).exists()",
        ".write": "root.child('conversations').child($conversationId).child('participants').child(auth.uid).exists()"
      }
    }
  }
}
```

### Storage Rules (Production):
```json
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /users/{userId}/{allPaths=**} {
      allow read: if request.auth.uid != null;
      allow write: if request.auth.uid == userId;
    }
  }
}
```

## Step 10: Test Connection

1. Build and run the app
2. Check Firebase Console for app connecting
3. Try authentication flow
4. Monitor database in Firebase Console

## Troubleshooting

### gradle sync fails
- Ensure google-services.json is in correct location
- Run `./gradlew clean` and sync again

### Authentication not working
- Check Firebase Authentication is enabled
- Verify email/password method is enabled
- Check internet permissions in AndroidManifest.xml

### Database connection fails
- Start database in Test mode first
- Check internet permissions
- Verify database rules allow connections

### Push notifications not working
- Enable Cloud Messaging
- Implement MessagingService properly
- Add notifications permission

## Local Testing Tips

1. **Use Firebase Emulator Suite** for local testing:
```bash
firebase emulators:start
```

2. **Test in Android Emulator**:
- Easier to test without physical device
- Can simulate network issues

3. **Monitor in Firebase Console**:
- Real-time database viewer
- Analytics dashboard
- Authentication logs

## Performance Optimization

1. Enable database offline persistence
2. Use proper indexing in database
3. Implement pagination for message lists
4. Cache user data locally
5. Optimize image sizes for storage

## Next Steps

1. Implement authentication UI
2. Create message sync service
3. Add real-time listeners
4. Implement push notifications
5. Add offline support

---

For more details, visit: https://firebase.google.com/docs/android/setup
