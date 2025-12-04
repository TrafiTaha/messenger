package com.example.simplemessenger.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "messages",
        foreignKeys = {
                @ForeignKey(entity = Conversation.class,
                        parentColumns = "conversationId",
                        childColumns = "conversationId",
                        onDelete = ForeignKey.CASCADE)
        },
        indices = {
                @Index("conversationId")
        })
public class Message {
    @PrimaryKey
    @NonNull
    public String messageId;
    public String conversationId;
    public String senderId;
    public String senderName;
    public String senderImageUrl;
    public String messageText;
    public String imageUrl;
    public long timestamp;
    public boolean isRead;
    public int status; // 0: sending, 1: sent, 2: delivered, 3: read, -1: failed
    public String replyToMessageId;
    public String type; // "text", "image", "audio", "video"

    public Message() {
    }

    @Ignore
    public Message(String messageId, String conversationId, String senderId,
                   String senderName, String messageText) {
        this.messageId = messageId;
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.messageText = messageText;
        this.timestamp = System.currentTimeMillis();
        this.isRead = false;
        this.status = 0;
        this.type = "text";
    }
}
