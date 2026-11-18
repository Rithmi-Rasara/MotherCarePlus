package com.nibm.mothercare;

public class ChatMessage {
    private int senderId; // mother or doctor id
    private String message;
    private String timestamp;

    public ChatMessage() {}
    public ChatMessage(int senderId, String message, String timestamp) {
        this.senderId = senderId;
        this.message = message;
        this.timestamp = timestamp;
    }
    public int getSenderId() { return senderId; }
    public void setSenderId(int senderId) { this.senderId = senderId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}
