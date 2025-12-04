package com.example.simplemessenger.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.simplemessenger.R;
import com.example.simplemessenger.databinding.CallItemBinding;
import com.example.simplemessenger.model.Call;
import com.example.simplemessenger.util.AvatarHelper;
import com.google.firebase.auth.FirebaseAuth;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CallAdapter extends RecyclerView.Adapter<CallAdapter.ViewHolder> {
    private List<Call> calls = new ArrayList<>();
    private OnCallClickListener listener;
    private String currentUserId;

    public interface OnCallClickListener {
        void onCallClick(Call call);
        void onCallButtonClick(Call call);
    }

    public CallAdapter(OnCallClickListener listener) {
        this.listener = listener;
        this.currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        CallItemBinding binding = CallItemBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(calls.get(position));
        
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
        return calls.size();
    }

    public void setCalls(List<Call> calls) {
        this.calls = calls;
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private CallItemBinding binding;

        public ViewHolder(CallItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Call call) {
            String displayName = call.getDisplayName(currentUserId);
            String displayPhotoUrl = call.getDisplayPhotoUrl(currentUserId);

            // Set avatar
            AvatarHelper.setGradientAvatar(
                    binding.avatarBackground,
                    binding.avatarInitials,
                    displayName
            );

            // Set caller name
            binding.callerName.setText(displayName);

            // Set call type icon
            if ("video".equals(call.getCallType())) {
                binding.callTypeIcon.setImageResource(android.R.drawable.ic_menu_gallery);
            } else {
                binding.callTypeIcon.setImageResource(android.R.drawable.ic_menu_call);
            }

            // Set call info (status + time)
            String callInfo = getCallInfoText(call);
            binding.callInfo.setText(callInfo);

            // Set call info color based on status
            if ("missed".equals(call.getCallStatus()) && call.isIncoming()) {
                binding.callInfo.setTextColor(binding.getRoot().getContext().getColor(R.color.error));
            } else {
                binding.callInfo.setTextColor(binding.getRoot().getContext().getColor(R.color.text_secondary));
            }

            // Click listeners
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCallClick(call);
                }
            });

            binding.callButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCallButtonClick(call);
                }
            });
        }

        private String getCallInfoText(Call call) {
            StringBuilder info = new StringBuilder();

            // Add call direction and status
            if (call.isIncoming()) {
                info.append("Incoming");
            } else {
                info.append("Outgoing");
            }

            // Add status
            if ("missed".equals(call.getCallStatus())) {
                info.append(" • Missed");
            } else if ("rejected".equals(call.getCallStatus())) {
                info.append(" • Declined");
            } else if ("answered".equals(call.getCallStatus())) {
                info.append(" • ").append(call.getFormattedDuration());
            }

            // Add timestamp
            info.append(" • ").append(getTimeAgo(call.getTimestamp()));

            return info.toString();
        }

        private String getTimeAgo(long timestamp) {
            long now = System.currentTimeMillis();
            long diff = now - timestamp;

            if (diff < 60000) { // Less than 1 minute
                return "Just now";
            } else if (diff < 3600000) { // Less than 1 hour
                return (diff / 60000) + "m ago";
            } else if (diff < 86400000) { // Less than 24 hours
                return (diff / 3600000) + "h ago";
            } else {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd", Locale.getDefault());
                return sdf.format(new Date(timestamp));
            }
        }
    }
}

