package com.example.simplemessenger.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.simplemessenger.databinding.UserItemBinding;
import com.example.simplemessenger.data.model.User;
import com.example.simplemessenger.util.AvatarHelper;

import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
    private List<User> users = new ArrayList<>();
    private OnUserClickListener listener;

    public interface OnUserClickListener {
        void onUserClick(User user);
    }

    public UserAdapter(OnUserClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        UserItemBinding binding = UserItemBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(users.get(position));

        // Add smooth slide-in animation
        holder.itemView.setTranslationY(30f);
        holder.itemView.setAlpha(0f);
        holder.itemView.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(200)
                .setStartDelay(position * 30L) // Stagger animation
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public void setUsers(List<User> users) {
        this.users = users;
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private UserItemBinding binding;

        public ViewHolder(UserItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(User user) {
            String displayName = user.displayName != null ? user.displayName : user.username;
            binding.userName.setText(displayName);
            binding.userStatus.setText(user.status != null ? user.status : "Available");

            // Set avatar with initials and gradient
            if (user.profileImageUrl != null && !user.profileImageUrl.isEmpty()) {
                // Load profile image with Glide
                binding.profileImage.setVisibility(View.VISIBLE);
                binding.avatarBackground.setVisibility(View.GONE);
                binding.avatarInitials.setVisibility(View.GONE);

                Glide.with(binding.getRoot().getContext())
                        .load(user.profileImageUrl)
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
                        displayName
                );
            }

            // Show online indicator
            if (user.isOnline) {
                binding.onlineIndicator.setVisibility(View.VISIBLE);
            } else {
                binding.onlineIndicator.setVisibility(View.GONE);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onUserClick(user);
                }
            });
        }
    }
}

