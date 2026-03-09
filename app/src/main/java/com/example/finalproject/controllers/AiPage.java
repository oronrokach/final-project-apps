package com.example.finalproject.controllers;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.data.ChatManager;
import com.example.finalproject.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

// ייבוא מחלקות Gemini
import com.google.ai.client.generativeai.java.ChatFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.List;

import com.example.finalproject.models.MessageModel;
import com.example.finalproject.views.MessageAdapter;

public class AiPage extends AppCompatActivity {

    // Visual parts of the screen
    private EditText inputEditText;
    private RecyclerView chatRecyclerView;
    private MessageAdapter adapter;
    // The text the user sees when the AI is "thinking"
    private static final String TYPING_INDICATOR_TEXT = "The Chef is typing...";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Make the app show behind the status bar
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ai_page);

        // Fix padding so the phone's top/bottom bars don't cover the app
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        // Start the ChatManager to handle messages
        ChatManager.getInstance().ensureChatInitialized();

        // Connect the Java variables to the XML buttons and fields
        inputEditText = findViewById(R.id.input_message_edit_text);
        Button sendButton = findViewById(R.id.send_button);
        chatRecyclerView = findViewById(R.id.chat_recycler_view);

        // Get the list of messages from the Manager
        List<MessageModel> messageList = ChatManager.getInstance().getMessageList();
        // Create the adapter to show messages on screen
        adapter = new MessageAdapter(messageList);

        // Tell the RecyclerView how to show the list (vertically)
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(adapter);

        // If there are messages, scroll to the bottom automatically
        if (!messageList.isEmpty()) {
            chatRecyclerView.scrollToPosition(messageList.size() - 1);
        }

        // What happens when you click the "Send" button
        sendButton.setOnClickListener(v -> {
            String message = inputEditText.getText().toString().trim();
            if (!message.isEmpty()) {
                sendMessage(message); // Send text to AI
                inputEditText.setText(""); // Make the input box empty
            }
        });

        setupBottomNavigation();
    }

    // This part sends the user's text to the AI
    private void sendMessage(String userMessageText) {
        List<MessageModel> messageList = ChatManager.getInstance().getMessageList();
        ChatFutures chatModel = ChatFutures.from(ChatManager.getInstance().getChatModel());

        // Show the user's message on the screen
        updateChatView(new MessageModel(userMessageText, true));

        // Prepare the text format for the Gemini AI
        Content.Builder userContentBuilder = new Content.Builder();
        userContentBuilder.setRole("user");
        userContentBuilder.addText(userMessageText);
        Content content = userContentBuilder.build();

        // Create a "typing..." message to show the AI is working
        MessageModel typingMessage = new MessageModel(TYPING_INDICATOR_TEXT, false);
        final int typingMessageIndex = messageList.size();

        // Add the "typing" message to the list
        messageList.add(typingMessage);
        adapter.notifyItemInserted(typingMessageIndex);
        chatRecyclerView.scrollToPosition(typingMessageIndex);

        // Ask the AI for an answer (this runs in the background)
        ListenableFuture<GenerateContentResponse> response = chatModel.sendMessage(content);

        // Wait for the AI to finish and get the result
        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                final String aiResponse = result.getText();

                // Go back to the main UI thread to update the screen
                runOnUiThread(() -> {
                    // If AI has no answer, show a safety message
                    String finalResponse = (aiResponse != null) ? aiResponse : "The Chef cannot answer.";

                    // Replace the "typing..." text with the real answer
                    messageList.get(typingMessageIndex).setText(finalResponse);

                    // Refresh the list and scroll down
                    adapter.notifyItemChanged(typingMessageIndex);
                    chatRecyclerView.scrollToPosition(messageList.size() - 1);
                });
            }

            @Override
            public void onFailure(@NonNull Throwable t) {
                // If there is a connection problem
                runOnUiThread(() -> {
                    t.printStackTrace();
                    String errorMessage = "Error: No connection.";

                    // Show the error message instead of the answer
                    messageList.get(typingMessageIndex).setText(errorMessage);
                    adapter.notifyItemChanged(typingMessageIndex);
                });
            }
        }, ContextCompat.getMainExecutor(this)); // Do the work on the main thread
    }

    // Add a new message to the list and refresh the screen
    private void updateChatView(MessageModel message) {
        List<MessageModel> messageList = ChatManager.getInstance().getMessageList();
        messageList.add(message);
        adapter.notifyItemInserted(messageList.size() - 1);
        chatRecyclerView.scrollToPosition(messageList.size() - 1);
    }

    // Setup the menu buttons at the bottom of the screen
    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_aichef); // Mark the current page

        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            // Check which button was clicked
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), HomePage.class));
                finish(); // Close this page
                overridePendingTransition(0, 0); // Open next page immediately
                return true;
            } else if (itemId == R.id.nav_settings) {
                startActivity(new Intent(getApplicationContext(), Settings.class));
                finish();
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(getApplicationContext(), Profile.class));
                finish();
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_aichef) {
                return true; // Already here
            }
            return false;
        });
    }
}