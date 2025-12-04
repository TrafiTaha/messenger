# 🔥 FIX: CONFIGURATION_NOT_FOUND Error

## ⚠️ CRITICAL: Download Fresh google-services.json

The error `[CONFIGURATION_NOT_FOUND]` means Firebase can't find its configuration. This happens because the `google-services.json` file is incomplete or missing data.

---

## 🎯 SOLUTION: Download Fresh Configuration File

### Step 1: Go to Firebase Console

1. Open [Firebase Console](https://console.firebase.google.com/)
2. Select your project: **simplemessenger-78f3d**

### Step 2: Download google-services.json

1. Click the **⚙️ Settings icon** (gear icon) next to "Project Overview"
2. Click **Project settings**
3. Scroll down to **Your apps** section
4. Find your Android app: `com.example.simplemessenger`
5. Click **google-services.json** button to download

**If you don't see your Android app:**
1. Click **Add app** → Android icon
2. Enter package name: `com.example.simplemessenger`
3. Enter app nickname: `SimpleMessenger`
4. Click **Register app**
5. Download `google-services.json`
6. Click **Continue** → **Continue** → **Finish**

### Step 3: Replace the File

1. **Delete** the old file: `app/google-services.json`
2. **Copy** the downloaded file to: `app/google-services.json`
3. **Verify** the file is in the correct location

### Step 4: Verify File Contents

Open `app/google-services.json` and verify it contains:

```json
{
  "project_info": {
    "project_number": "486969362244",
    "firebase_url": "https://simplemessenger-78f3d-default-rtdb.firebaseio.com",
    "project_id": "simplemessenger-78f3d",
    "storage_bucket": "simplemessenger-78f3d.firebasestorage.app"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "1:486969362244:android:...",
        "android_client_info": {
          "package_name": "com.example.simplemessenger"
        }
      },
      "oauth_client": [
        {
          "client_id": "486969362244-...apps.googleusercontent.com",
          "client_type": 3
        }
      ],
      "api_key": [
        {
          "current_key": "AIzaSy..."
        }
      ],
      "services": {
        "appinvite_service": {
          "other_platform_oauth_client": [
            {
              "client_id": "486969362244-...apps.googleusercontent.com",
              "client_type": 3
            }
          ]
        }
      }
    }
  ]
}
```

**IMPORTANT**: Make sure it has:
- ✅ `firebase_url` in `project_info`
- ✅ `oauth_client` array (not empty)
- ✅ `api_key` with valid key
- ✅ Correct `package_name`

---

## 🔧 Step 5: Enable Required Services

### Enable Realtime Database

1. In Firebase Console, click **Realtime Database**
2. If not created, click **Create Database**
3. Choose location: **United States** (or closest)
4. Start in **Test mode**
5. Click **Enable**

**Set Database Rules:**
```json
{
  "rules": {
    ".read": "auth != null",
    ".write": "auth != null"
  }
}
```

### Enable Authentication

1. Click **Authentication**
2. Click **Get started** (if not enabled)
3. Go to **Sign-in method** tab
4. Enable:
   - ✅ **Email/Password** → Toggle ON → Save
   - ✅ **Google** → Toggle ON → Save
   - ✅ **Anonymous** → Toggle ON → Save

### Enable Storage

1. Click **Storage**
2. Click **Get started**
3. Start in **Test mode**
4. Choose same location as Database
5. Click **Done**

---

## 🏗️ Step 6: Rebuild the App

```bash
# Clean previous build
./gradlew clean

# Build fresh APK
./gradlew assembleDebug

# Uninstall old version from phone
adb uninstall com.example.simplemessenger

# Install new version
./gradlew installDebug
```

---

## 🧪 Step 7: Test Again

1. **Open app** on phone
2. **Click "Sign Up"**
3. **Enter credentials**:
   - Email: `test@example.com`
   - Password: `test1234`
4. **Click "Sign Up"**
5. **Should work now!** ✅

---

## 🔍 Verify Configuration

Check logs to confirm Firebase is initialized:

```bash
adb logcat -s LoginActivity:D MessengerApplication:D
```

You should see:
```
MessengerApplication: Firebase initialized successfully
MessengerApplication: Firebase Database persistence enabled
LoginActivity: Firebase App Name: [DEFAULT]
LoginActivity: Firebase Options: 1:486969362244:android:...
LoginActivity: Attempting to create user with email: test@example.com
LoginActivity: User created successfully
```

---

## ❌ If Still Not Working

### Option 1: Create New Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click **Add project**
3. Name: `SimpleMessenger-New`
4. Enable Google Analytics (optional)
5. Click **Create project**
6. Add Android app with package: `com.example.simplemessenger`
7. Download `google-services.json`
8. Replace in `app/` folder
9. Enable Authentication, Database, Storage
10. Rebuild and test

### Option 2: Use Different Package Name

If you want to start fresh:

1. Change package name in `app/build.gradle.kts`:
   ```kotlin
   applicationId = "com.yourname.messenger"
   ```
2. Create new Firebase project
3. Add Android app with new package name
4. Download `google-services.json`
5. Rebuild

---

## ✅ Success Indicators

When configuration is correct:

1. ✅ App builds without errors
2. ✅ Logs show "Firebase initialized successfully"
3. ✅ No CONFIGURATION_NOT_FOUND error
4. ✅ Signup creates user in Firebase Console
5. ✅ User data appears in Realtime Database

---

## 📞 Quick Fix Checklist

- [ ] Downloaded fresh `google-services.json` from Firebase Console
- [ ] File placed in `app/` folder (not `app/src/`)
- [ ] File contains `firebase_url` field
- [ ] File contains `oauth_client` array
- [ ] Realtime Database created in Firebase Console
- [ ] Authentication enabled (Email/Password)
- [ ] Storage enabled
- [ ] Cleaned and rebuilt app: `./gradlew clean assembleDebug`
- [ ] Uninstalled old app from phone
- [ ] Installed fresh build: `./gradlew installDebug`
- [ ] Tested signup with valid email/password

---

## 🎯 The Real Fix

**The root cause**: The `google-services.json` file was incomplete. It was missing:
1. `firebase_url` - Required for Realtime Database
2. Proper `oauth_client` - Required for Google Sign-In
3. Complete service configuration

**The solution**: Download a fresh, complete `google-services.json` from Firebase Console.

---

**After following these steps, your app WILL work perfectly!** 🚀

