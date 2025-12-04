package com.example.simplemessenger.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.simplemessenger.databinding.ConversationItemBinding;
import com.example.simplemessenger.data.model.Conversation;
import com.example.simplemessenger.util.AvatarHelper;

import java.util.ArrayList;
import java.util.List;

public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.ViewHolder> {
    private List<Conversation> conversations = new ArrayList<>();
    private OnConversationClickListener listener;

    public interface OnConversationClickListener {
        void onConversationClick(Conversation conversation);
        void onConversationLongClick(Conversation conversation);
    }

    public ConversationAdapter(OnConversationClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ConversationItemBinding binding = ConversationItemBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(conversations.get(position));

        // Add smooth slide-in animation
        holder.itemView.setTranslationX(50f);
        holder.itemView.setAlpha(0f);
        holder.itemView.animate()
                .translationX(0f)
                .alpha(1f)
                .setDuration(250)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
    }

    @Override
    public int getItemCount() {
        return conversations.size();
    }

    public void setConversations(List<Conversation> conversations) {
        this.conversations = conversations;
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private ConversationItemBinding binding;

        public ViewHolder(ConversationItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Conversation conversation) {
            binding.conversationName.setText(conversation.conversationName);
            binding.lastMessage.setText(conversation.lastMessage != null ? conversation.lastMessage : "");

            // Set avatar with initials and gradient
            if (conversation.profileImageUrl != null && !conversation.profileImageUrl.isEmpty()) {
                // Load profile image with Glide
                binding.profileImage.setVisibility(View.VISIBLE);
                binding.avatarBackground.setVisibility(View.GONE);
                binding.avatarInitials.setVisibility(View.GONE);

                Glide.with(binding.getRoot().getContext())
                        .load(conversation.profileImageUrl)
                        .circleCrop()
                        .into(binding.profileImage);
            } else {
                // Show initials avatar
                binding.profileImage.setVisibility(View.GONE);
                binding.avatarBackground.setVisibility(View.VISIBLE);
                binding.avatarInitials.setVisibility(View.VISIBLE);

                AvatarHelper.setGradientAvatar(
                        binding.avatarBackground,
                        binding.avatarInitials,
                        conversation.conversationName
                );
            }

            // Format timestamp
            long diff = System.currentTimeMillis() - conversation.lastMessageTimestamp;
            String timeStr;
            if (diff < 60000) {
                timeStr = "now";
            } else if (diff < 3600000) {
                timeStr = (diff / 60000) + "m";
            } else if (diff < 86400000) {
                timeStr = (diff / 3600000) + "h";
            } else {
                timeStr = (diff / 86400000) + "d";
            }
            binding.timestamp.setText(timeStr);

            // Show/hide unread badge
            if (conversation.unreadCount > 0) {
                binding.unreadBadge.setVisibility(View.VISIBLE);
                binding.unreadBadge.setText(String.valueOf(Math.min(conversation.unreadCount, 99)));
            } else {
                binding.unreadBadge.setVisibility(View.GONE);
            }

            // Show online indicator if user is online
            if (conversation.isOnline) {
                binding.onlineIndicator.setVisibility(View.VISIBLE);
            } else {
                binding.onlineIndicator.setVisibility(View.GONE);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onConversationClick(conversation);
                }
            });

            binding.getRoot().setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onConversationLongClick(conversation);
                }
                return true;
            });
        }
    }
}
