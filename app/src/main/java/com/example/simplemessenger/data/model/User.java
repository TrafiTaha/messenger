package com.example.simplemessenger.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "users")
public class User {
    @PrimaryKey
    @NonNull
    public String userId;
    public String username;
    public String email;
    public String displayName;
    public String profileImageUrl;
    public String status;
    public boolean isOnline;
    public long lastSeenTimestamp;
    public long createdAt;

    public User() {
    }

    @Ignore
    public User(String userId, String username, String email, String displayName) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.displayName = displayName;
        this.isOnline = true;
        this.lastSeenTimestamp = System.currentTimeMillis();
    }

    @Ignore
    public User(String userId, String username, String email, String displayName,
                String profileImageUrl, String status) {
        this(userId, username, email, displayName);
        this.profileImageUrl = profileImageUrl;
        this.status = status;
    }
}
