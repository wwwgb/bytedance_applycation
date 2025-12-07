package com.example.myapplication.adapter;

import android.graphics.Color;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.model.Message;
import com.example.myapplication.util.TimeUtils;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {
    private List<Message> messageList;
    private OnItemClickListener listener;
    private String searchQuery = "";

    public interface OnItemClickListener {
        void onItemClick(Message message);
    }

    public MessageAdapter(List<Message> messageList, OnItemClickListener listener) {
        this.messageList = messageList;
        this.listener = listener;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery != null ? searchQuery : "";
    }
    
    public String getSearchQuery() {
        return searchQuery;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messageList.get(position);
        holder.bind(message, searchQuery);
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(message);
            }
        });
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        private ImageView avatarImageView;
        private TextView nicknameTextView;
        private TextView timeTextView;
        private TextView contentTextView;
        private View unreadIndicator;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarImageView = itemView.findViewById(R.id.avatarImageView);
            nicknameTextView = itemView.findViewById(R.id.nicknameTextView);
            timeTextView = itemView.findViewById(R.id.timeTextView);
            contentTextView = itemView.findViewById(R.id.contentTextView);
            unreadIndicator = itemView.findViewById(R.id.unreadIndicator);
        }

        public void bind(Message message, String searchQuery) {
            // 设置昵称和高亮关键词
            if (!searchQuery.isEmpty() && message.getNickname().toLowerCase().contains(searchQuery.toLowerCase())) {
                nicknameTextView.setText(highlightText(message.getNickname(), searchQuery));
            } else {
                nicknameTextView.setText(message.getNickname());
            }
            
            timeTextView.setText(TimeUtils.formatTime(message.getTime()));
            
            // 设置内容和高亮关键词
            if (!searchQuery.isEmpty() && message.getContent().toLowerCase().contains(searchQuery.toLowerCase())) {
                contentTextView.setText(highlightText(message.getContent(), searchQuery));
            } else {
                contentTextView.setText(message.getContent());
            }
            
            // 显示或隐藏未读角标
            if (message.isUnread()) {
                unreadIndicator.setVisibility(View.VISIBLE);
            } else {
                unreadIndicator.setVisibility(View.GONE);
            }
            
            // 根据消息类型设置头像
            if (message.getType() == 1) {
                // 好友消息使用默认头像
                avatarImageView.setImageResource(R.drawable.ic_launcher_foreground);
            } else {
                // 系统消息使用固定图标
                avatarImageView.setImageResource(R.drawable.ic_launcher_background);
            }
        }

        /**
         * 高亮显示搜索关键词
         * @param text 原始文本
         * @param query 搜索关键词
         * @return 带有高亮标记的文本
         */
        private CharSequence highlightText(String text, String query) {
            if (query.isEmpty()) {
                return text;
            }
            
            SpannableStringBuilder builder = new SpannableStringBuilder(text);
            String lowerText = text.toLowerCase();
            String lowerQuery = query.toLowerCase();
            
            int start = 0;
            int index;
            
            while ((index = lowerText.indexOf(lowerQuery, start)) >= 0) {
                // 设置高亮背景色
                builder.setSpan(
                    new BackgroundColorSpan(Color.YELLOW),
                    index,
                    index + query.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                );
                
                start = index + query.length();
            }
            
            return builder;
        }
    }
}