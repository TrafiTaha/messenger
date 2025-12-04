package com.example.simplemessenger.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.Date;
import java.util.List;

@Entity(tableName = "conversations")
public class Conversation {
    @PrimaryKey
    @NonNull
    public String conversationId;
    public String conversationName;
    public String lastMessage;
    public long lastMessageTimestamp;
    public String lastMessageSenderId;
    public String profileImageUrl;
    public int unreadCount;
    public boolean isMuted;
    public boolean isArchived;
    public String conversationType; // "direct" or "group"
    public String participantIds; // JSON string of participant IDs
    public long createdAt;
    public long updatedAt;
    public boolean isOnline; // Online status of the other user (for direct chats)

    public Conversation() {
    }

    @Ignore
    public Conversation(String conversationId, String conversationName) {
        this.conversationId = conversationId;
        this.conversationName = conversationName;
        this.unreadCount = 0;
        this.isMuted = false;
        this.isArchived = false;
        this.lastMessageTimestamp = System.currentTimeMillis();
        this.conversationType = "direct";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    @Ignore
    public Conversation(String conversationId, String conversationName, String lastMessage) {
        this(conversationId, conversationName);
        this.lastMessage = lastMessage;
    }
}
