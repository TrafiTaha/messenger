# 🔧 Troubleshooting Guide - SimpleMessenger

## ⚠️ Signup Failed Issue

If signup is failing, follow these steps to diagnose and fix:

---

## 1. Check Firebase Console Configuration

### ✅ Authentication Enabled
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select project: **simplemessenger-78f3d**
3. Click **Authentication** → **Sign-in method**
4. Verify these are **ENABLED**:
   - Email/Password ✅
   - Google ✅  
   - Anonymous ✅

### ✅ Realtime Database Created
1. Click **Realtime Database**
2. Should show database URL: `https://simplemessenger-78f3d-default-rtdb.firebaseio.com/`
3. Click **Rules** tab
4. Use these rules for testing:

```json
{
  "rules": {
    ".read": "auth != null",
    ".write": "auth != null"
  }
}
```

### ✅ Storage Configured
1. Click **Storage**
2. Should show bucket: `simplemessenger-78f3d.firebasestorage.app`
3. Click **Rules** tab
4. Use these rules:

```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

---

## 2. Check App Logs

### View Real-Time Logs
```bash
# Connect phone via USB
adb logcat -s LoginActivity:D FirebaseAuth:D
```

### Look for these messages:
- ✅ `Attempting to create user with email: [email]`
- ✅ `User created successfully`
- ✅ `Creating user in database: [uid]`
- ✅ `User data saved successfully`

### Common Error Messages:

**"CONFIGURATION_NOT_FOUND"**
- Fix: Rebuild app with `./gradlew clean assembleDebug`

**"NETWORK_ERROR"**
- Fix: Check phone internet connection
- Fix: Disable VPN if active

**"EMAIL_ALREADY_IN_USE"**
- Fix: Use different email or delete user from Firebase Console

**"WEAK_PASSWORD"**
- Fix: Use password with at least 6 characters

**"INVALID_EMAIL"**
- Fix: Use valid email format (e.g., test@example.com)

---

## 3. Verify google-services.json

Check file at `app/google-services.json`:

```bash
# View the file
cat app/google-services.json
```

Should contain:
- `"project_id": "simplemessenger-78f3d"`
- `"package_name": "com.example.simplemessenger"`
- `"current_key": "AIzaSyAc5OnTZNPNUDSNMDhLDhwugPAGEF28XPY"`

---

## 4. Clean Build & Reinstall

```bash
# Clean previous builds
./gradlew clean

# Build fresh APK
./gradlew assembleDebug

# Uninstall old version from phone
adb uninstall com.example.simplemessenger

# Install new version
./gradlew installDebug
```

---

## 5. Test Signup Step-by-Step

1. **Open app** on phone
2. **Click "Sign Up"** button (text changes to "Already have an account? Login")
3. **Enter email**: `test123@example.com`
4. **Enter password**: `password123`
5. **Click "Sign Up"** button (the main blue button)
6. **Watch for**:
   - Progress bar appears
   - Either navigates to main screen (success)
   - Or shows error toast (failure)

---

## 6. Verify in Firebase Console

After successful signup:

1. Go to **Authentication** → **Users**
2. Should see new user with email
3. Go to **Realtime Database** → **Data**
4. Should see: `users` → `[user-id]` → user data

---

## 7. Test Internet Connection

```bash
# Check if phone can reach Firebase
adb shell ping -c 3 firebase.google.com
```

---

## 8. Enable Debug Mode

The app now has enhanced logging. Check logs for detailed error messages:

```bash
# Full debug output
adb logcat | grep -E "LoginActivity|FirebaseAuth|FirebaseDatabase"
```

---

## 9. Common Solutions

### Solution 1: Reset Firebase Auth
1. Firebase Console → Authentication → Users
2. Delete test users
3. Try signup again

### Solution 2: Check Phone Date/Time
1. Settings → Date & Time
2. Enable "Automatic date & time"
3. Enable "Automatic time zone"

### Solution 3: Clear App Data
1. Settings → Apps → SimpleMessenger
2. Storage → Clear Data
3. Try signup again

### Solution 4: Check Firewall/Antivirus
- Disable firewall temporarily
- Disable antivirus temporarily
- Try signup again

---

## 10. Still Not Working?

### Collect Debug Info:

```bash
# Save logs to file
adb logcat -d > app_logs.txt

# Check Firebase connection
adb shell dumpsys package com.example.simplemessenger
```

### Share these details:
1. Error message from toast
2. Logs from `adb logcat`
3. Screenshot of Firebase Console (Authentication, Database, Storage)
4. Android version
5. Phone model

---

## ✅ Success Indicators

When everything works correctly:

1. ✅ Click "Sign Up" → mode toggles
2. ✅ Enter credentials → no validation errors
3. ✅ Click "Sign Up" → progress bar shows
4. ✅ Progress bar disappears → navigates to main screen
5. ✅ User appears in Firebase Console
6. ✅ User data in Realtime Database
7. ✅ Can logout and login again

---

## 🎯 Quick Test

Try this minimal test:

1. **Uninstall app** from phone
2. **Rebuild**: `./gradlew clean assembleDebug`
3. **Install**: `./gradlew installDebug`
4. **Open app**
5. **Click "Sign Up"**
6. **Email**: `quicktest@test.com`
7. **Password**: `test1234`
8. **Click "Sign Up"**
9. **Watch logs**: `adb logcat -s LoginActivity:D`

If this works, the app is configured correctly!

