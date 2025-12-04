package com.example.simplemessenger;

import android.app.Application;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.FirebaseDatabase;

public class MessengerApplication extends Application {
    
    private static final String TAG = "MessengerApplication";
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        try {
            // Initialize Firebase
            FirebaseApp.initializeApp(this);
            Log.d(TAG, "Firebase initialized successfully");
            
            // Enable offline persistence for Realtime Database
            FirebaseDatabase.getInstance().setPersistenceEnabled(true);
            Log.d(TAG, "Firebase Database persistence enabled");
            
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase", e);
        }
    }
}

