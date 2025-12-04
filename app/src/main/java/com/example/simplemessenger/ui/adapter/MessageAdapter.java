package com.example.simplemessenger.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.simplemessenger.databinding.MessageItemBinding;
import com.example.simplemessenger.data.model.Message;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.ViewHolder> {
    private static final int VIEW_TYPE_SENT = 1;
    private static final int VIEW_TYPE_RECEIVED = 2;

    private List<Message> messages = new ArrayList<>();
    private String currentUserId;
    private OnMessageClickListener listener;

    public interface OnMessageClickListener {
        void onMessageClick(Message message);
        void onMessageLongClick(Message message);
    }

    public MessageAdapter(String currentUserId, OnMessageClickListener listener) {
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        Message message = messages.get(position);
        return message.senderId.equals(currentUserId) ? VIEW_TYPE_SENT : VIEW_TYPE_RECEIVED;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        MessageItemBinding binding = MessageItemBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(messages.get(position), getItemViewType(position));

        // Add smooth fade-in animation for new messages
        holder.itemView.setAlpha(0f);
        holder.itemView.animate()
                .alpha(1f)
                .setDuration(200)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
        notifyDataSetChanged();
    }

    public void addMessage(Message message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    public void updateMessage(Message message, int position) {
        messages.set(position, message);
        notifyItemChanged(position);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private MessageItemBinding binding;

        public ViewHolder(MessageItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Message message, int viewType) {
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            String timeStr = timeFormat.format(new Date(message.timestamp));

            if (viewType == VIEW_TYPE_SENT) {
                binding.sentMessageContainer.setVisibility(View.VISIBLE);
                binding.receivedMessageContainer.setVisibility(View.GONE);

                // Handle image messages
                if (message.imageUrl != null && !message.imageUrl.isEmpty()) {
                    binding.sentMessageImage.setVisibility(View.VISIBLE);
                    Glide.with(binding.getRoot().getContext())
                            .load(message.imageUrl)
                            .into(binding.sentMessageImage);
                } else {
                    binding.sentMessageImage.setVisibility(View.GONE);
                }

                binding.sentMessageText.setText(message.messageText);
                binding.sentMessageTime.setText(timeStr);

                // Message status
                String statusStr = "";
                switch (message.status) {
                    case 0:
                        statusStr = "...";
                        break;
                    case 1:
                        statusStr = "✓";
                        break;
                    case 2:
                        statusStr = "✓✓";
                        break;
                    case 3:
                        statusStr = "✓✓";
                        break;
                    default:
                        statusStr = "!";
                }
                binding.messageStatus.setText(statusStr);
            } else {
                binding.receivedMessageContainer.setVisibility(View.VISIBLE);
                binding.sentMessageContainer.setVisibility(View.GONE);

                // Handle image messages
                if (message.imageUrl != null && !message.imageUrl.isEmpty()) {
                    binding.receivedMessageImage.setVisibility(View.VISIBLE);
                    Glide.with(binding.getRoot().getContext())
                            .load(message.imageUrl)
                            .into(binding.receivedMessageImage);
                } else {
                    binding.receivedMessageImage.setVisibility(View.GONE);
                }

                binding.receivedMessageText.setText(message.messageText);
                binding.receivedMessageTime.setText(timeStr);
                binding.senderName.setText(message.senderName);
                binding.senderName.setVisibility(View.VISIBLE);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMessageClick(message);
                }
            });

            binding.getRoot().setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onMessageLongClick(message);
                }
                return true;
            });
        }
    }
}
