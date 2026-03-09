package com.example.finalproject.models;

public class MessageModel {
    private String text;
    private boolean isUser; // TRUE: Message from the user | FALSE: Message from the AI Chef

    // Constructor: Creates a new message object
    public MessageModel(String text, boolean isUser) {
        this.text = text;
        this.isUser = isUser;
    }

    // --- Getters ---

    // Returns the content of the message
    public String getText() {
        return text;
    }

    // Returns true if the user sent this, false if the AI sent it
    public boolean isUser() {
        return isUser;
    }

    // --- Setters ---

    // Updates the message text (useful for streaming AI responses)
    public void setText(String text) {
        this.text = text;
    }
}
