package com.example.simplemessenger.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.simplemessenger.R;
import java.util.ArrayList;
import java.util.List;

public class EmojiAdapter extends RecyclerView.Adapter<EmojiAdapter.ViewHolder> {
    private List<String> emojis = new ArrayList<>();
    private OnEmojiClickListener listener;

    public interface OnEmojiClickListener {
        void onEmojiClick(String emoji);
    }

    public EmojiAdapter(OnEmojiClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.emoji_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(emojis.get(position));
    }

    @Override
    public int getItemCount() {
        return emojis.size();
    }

    public void setEmojis(List<String> emojis) {
        this.emojis = emojis;
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView emojiText;

        public ViewHolder(View itemView) {
            super(itemView);
            emojiText = itemView.findViewById(R.id.emojiText);
        }

        public void bind(String emoji) {
            emojiText.setText(emoji);
            emojiText.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEmojiClick(emoji);
                }
            });
        }
    }
}

