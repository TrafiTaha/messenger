# Create Sample Users for Testing

Since you're the only user in the app, you need other users to chat with. Here are **two ways** to add sample users:

---

## Option 1: Manual Creation (Recommended for Real Testing)

### Step 1: Create Users via Firebase Console

1. **Go to Firebase Authentication**:
   - https://console.firebase.google.com/project/simplemessenger-78f3d/authentication/users

2. **Click "Add user"** and create these test accounts:

   **User 1: Alice Johnson**
   - Email: `alice@test.com`
   - Password: `test1234`
   
   **User 2: Bob Smith**
   - Email: `bob@test.com`
   - Password: `test1234`
   
   **User 3: Charlie Brown**
   - Email: `charlie@test.com`
   - Password: `test1234`
   
   **User 4: Diana Prince**
   - Email: `diana@test.com`
   - Password: `test1234`

3. **Copy each user's UID** after creation (you'll need it for Step 2)

### Step 2: Add User Data to Realtime Database

1. **Go to Firebase Realtime Database**:
   - https://console.firebase.google.com/project/simplemessenger-78f3d/database/simplemessenger-78f3d-default-rtdb/data

2. **Click on "users" node** (or create it if it doesn't exist)

3. **For each user, add a child node** with their UID and this data:

   **For Alice (replace `ALICE_UID` with actual UID):**
   ```json
   {
     "userId": "ALICE_UID",
     "displayName": "Alice Johnson",
     "email": "alice@test.com",
     "username": "alice",
     "profileImageUrl": "",
     "bio": "Love coding and coffee ☕",
     "isOnline": true,
     "lastSeen": 1733155200000,
     "createdAt": 1733155200000
   }
   ```

   **For Bob:**
   ```json
   {
     "userId": "BOB_UID",
     "displayName": "Bob Smith",
     "email": "bob@test.com",
     "username": "bob",
     "profileImageUrl": "",
     "bio": "Tech enthusiast 🚀",
     "isOnline": false,
     "lastSeen": 1733141600000,
     "createdAt": 1733141600000
   }
   ```

   **For Charlie:**
   ```json
   {
     "userId": "CHARLIE_UID",
     "displayName": "Charlie Brown",
     "email": "charlie@test.com",
     "username": "charlie",
     "profileImageUrl": "",
     "bio": "Always learning 📚",
     "isOnline": true,
     "lastSeen": 1733155200000,
     "createdAt": 1733155200000
   }
   ```

   **For Diana:**
   ```json
   {
     "userId": "DIANA_UID",
     "displayName": "Diana Prince",
     "email": "diana@test.com",
     "username": "diana",
     "profileImageUrl": "",
     "bio": "Designer & dreamer ✨",
     "isOnline": false,
     "lastSeen": 1733128000000,
     "createdAt": 1733128000000
   }
   ```

### Step 3: Test in Your App

1. **Open SimpleMessenger** on your phone
2. **Tap the search icon** (🔍)
3. **You should see all 4 users!**
4. **Click on any user** to start a chat
5. **Send a message** to test

---

## Option 2: Quick Test (Login as Different Users)

If you want to test real conversations:

1. **Sign out** from your current account
2. **Sign up/Login** as `alice@test.com` (password: `test1234`)
3. **Search for your main account** and send a message
4. **Sign out** and **login back** to your main account
5. **You'll see the conversation** from Alice!

Repeat with other test accounts to create multiple conversations.

---

## Option 3: Automated Script (Advanced)

I can create a Node.js script that automatically creates these users in Firebase, but you'll need:
- Node.js installed
- Firebase Admin SDK setup
- Service account key from Firebase

**Let me know if you want this option!**

---

## What You'll Get

After adding these users, you'll be able to:
- ✅ Search and find other users
- ✅ Start conversations with them
- ✅ See them in your user search
- ✅ Test the chat functionality
- ✅ See online/offline status (Alice & Charlie online, Bob & Diana offline)

---

## Quick Start (Easiest Way)

**Just do Option 2:**
1. Sign out from your app
2. Click "Sign Up"
3. Create account: `alice@test.com` / `test1234`
4. Search for your main account
5. Send a message: "Hi! This is Alice"
6. Sign out
7. Login back to your main account
8. **You'll see Alice's message!**

Repeat 2-3 times with different emails to have multiple chat partners.

---

**Which option do you prefer? I recommend Option 2 for the quickest test!**

