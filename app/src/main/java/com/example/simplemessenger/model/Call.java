package com.example.simplemessenger.model;

public class Call {
    private String callId;
    private String callerId;
    private String callerName;
    private String callerPhotoUrl;
    private String receiverId;
    private String receiverName;
    private String receiverPhotoUrl;
    private String callType; // "voice" or "video"
    private String callStatus; // "missed", "answered", "rejected", "cancelled"
    private long timestamp;
    private long duration; // in seconds
    private boolean isIncoming;

    public Call() {
        // Required empty constructor for Firebase
    }

    public Call(String callId, String callerId, String callerName, String callerPhotoUrl,
                String receiverId, String receiverName, String receiverPhotoUrl,
                String callType, String callStatus, long timestamp, long duration, boolean isIncoming) {
        this.callId = callId;
        this.callerId = callerId;
        this.callerName = callerName;
        this.callerPhotoUrl = callerPhotoUrl;
        this.receiverId = receiverId;
        this.receiverName = receiverName;
        this.receiverPhotoUrl = receiverPhotoUrl;
        this.callType = callType;
        this.callStatus = callStatus;
        this.timestamp = timestamp;
        this.duration = duration;
        this.isIncoming = isIncoming;
    }

    // Getters and Setters
    public String getCallId() { return callId; }
    public void setCallId(String callId) { this.callId = callId; }

    public String getCallerId() { return callerId; }
    public void setCallerId(String callerId) { this.callerId = callerId; }

    public String getCallerName() { return callerName; }
    public void setCallerName(String callerName) { this.callerName = callerName; }

    public String getCallerPhotoUrl() { return callerPhotoUrl; }
    public void setCallerPhotoUrl(String callerPhotoUrl) { this.callerPhotoUrl = callerPhotoUrl; }

    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getReceiverPhotoUrl() { return receiverPhotoUrl; }
    public void setReceiverPhotoUrl(String receiverPhotoUrl) { this.receiverPhotoUrl = receiverPhotoUrl; }

    public String getCallType() { return callType; }
    public void setCallType(String callType) { this.callType = callType; }

    public String getCallStatus() { return callStatus; }
    public void setCallStatus(String callStatus) { this.callStatus = callStatus; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public long getDuration() { return duration; }
    public void setDuration(long duration) { this.duration = duration; }

    public boolean isIncoming() { return isIncoming; }
    public void setIncoming(boolean incoming) { isIncoming = incoming; }

    // Helper method to get display name (caller or receiver based on perspective)
    public String getDisplayName(String currentUserId) {
        if (currentUserId.equals(callerId)) {
            return receiverName;
        } else {
            return callerName;
        }
    }

    // Helper method to get photo URL
    public String getDisplayPhotoUrl(String currentUserId) {
        if (currentUserId.equals(callerId)) {
            return receiverPhotoUrl;
        } else {
            return callerPhotoUrl;
        }
    }

    // Helper method to format duration
    public String getFormattedDuration() {
        if (duration == 0) {
            return "Not connected";
        }
        long minutes = duration / 60;
        long seconds = duration % 60;
        if (minutes > 0) {
            return String.format("%d:%02d", minutes, seconds);
        } else {
            return String.format("%d sec", seconds);
        }
    }
}

