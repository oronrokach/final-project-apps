package com.example.finalproject.data;
import com.example.finalproject.BuildConfig;
import com.google.ai.client.generativeai.Chat;
import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.type.Content;

import java.util.ArrayList;
import java.util.List;

import com.example.finalproject.models.MessageModel;

public class ChatManager {

    // Singleton: One single instance shared across the whole app
    private static ChatManager instance;

    // Gemini Chat object - it keeps the conversation history on the server side
    private Chat chatModel;

    // The list of messages that we show on the screen (RecyclerView)
    private final List<MessageModel> messageList = new ArrayList<>();

    // Private constructor to prevent creating more than one manager
    private ChatManager() {
    }

    // Static method to get the single instance of this manager
    public static synchronized ChatManager getInstance() {
        if (instance == null) {
            instance = new ChatManager();
        }
        return instance;
    }

    // --- Chat Management Methods ---

    /**
     * Starts the AI model only if it hasn't been started yet (prevents reset)
     */
    public void ensureChatInitialized() {
        // If the chat is already running, do nothing
        if (chatModel != null) {
            return;
        }

        // 1. Create the Generative Model using the Gemini API key
        GenerativeModel gm = new GenerativeModel(
                "gemini-2.5-flash",
                BuildConfig.GEMINI_API_KEY
        );

        // 2. System Instructions: Tell the AI how to behave (The Chef persona)
        Content.Builder systemInstruction = new Content.Builder();
        systemInstruction.setRole("user");
        systemInstruction.addText(
                "You are a professional Israeli chef. Answer only in English, only to questions related to food, recipes, and cooking. If the question is unrelated, answer: 'I only deal with delicious culinary delights. Ask me anything about food!'"
        );

        // Create a history list and add the "Chef" rules
        List<Content> history = new ArrayList<>();
        history.add(systemInstruction.build());

        // Add a hidden message from the model to fix the conversation flow
        Content.Builder modelAck = new Content.Builder();
        modelAck.setRole("model");
        modelAck.addText("I am ready. Chef at your service.");
        history.add(modelAck.build());

        // 3. Start the chat session with the rules we defined
        chatModel = gm.startChat(history);
    }

    // --- Getters ---

    // Returns the active AI chat model
    public Chat getChatModel() {
        return chatModel;
    }

    // Returns the list of messages for the chat screen
    public List<MessageModel> getMessageList() {
        return messageList;
    }
}