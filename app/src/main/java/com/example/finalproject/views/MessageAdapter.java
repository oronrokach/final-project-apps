package com.example.finalproject.views;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.R;

import java.util.List;

import com.example.finalproject.models.MessageModel;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    // Define constants for the two types of messages
    private static final int VIEW_TYPE_USER = 1; // Message sent by user
    private static final int VIEW_TYPE_AI = 2;   // Message sent by AI Chef

    private final List<MessageModel> messageList;

    public MessageAdapter(List<MessageModel> messageList) {
        this.messageList = messageList;
    }

    /**
     * Checks the model to decide if the message is from the user or the AI.
     * This tells the Adapter which layout (XML) to use.
     */
    @Override
    public int getItemViewType(int position) {
        if (messageList.get(position).isUser()) {
            return VIEW_TYPE_USER;
        } else {
            return VIEW_TYPE_AI;
        }
    }

    /**
     * Creates the visual "bubble" for the message based on the View Type.
     */
    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if (viewType == VIEW_TYPE_USER) {
            // Inflate user layout (usually aligned to the right)
            view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_chat_message_user, parent, false);
        } else {
            // Inflate AI layout (usually aligned to the left)
            view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_chat_message_ai, parent, false);
        }
        return new MessageViewHolder(view);
    }

    /**
     * Puts the actual text from the MessageModel into the TextView on the screen.
     */
    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        MessageModel message = messageList.get(position);
        holder.messageText.setText(message.getText());
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    /**
     * Inner class that holds the visual components for a single list item.
     */
    static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageText;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            // Link the TextView from the layout file
            messageText = itemView.findViewById(R.id.message_content);
        }
    }
}