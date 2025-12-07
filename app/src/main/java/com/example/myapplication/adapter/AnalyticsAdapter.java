package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.model.MessageAnalytics;
import java.util.List;

public class AnalyticsAdapter extends RecyclerView.Adapter<AnalyticsAdapter.ViewHolder> {
    private List<MessageAnalytics> analyticsList;

    public AnalyticsAdapter(List<MessageAnalytics> analyticsList) {
        this.analyticsList = analyticsList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_analytics, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MessageAnalytics analytics = analyticsList.get(position);
        holder.bind(analytics);
    }

    @Override
    public int getItemCount() {
        return analyticsList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView messageIdTextView;
        private TextView impressionsTextView;
        private TextView clicksTextView;
        private TextView ctrTextView;
        private TextView dateTextView;
        private TextView typeTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            messageIdTextView = itemView.findViewById(R.id.messageIdTextView);
            impressionsTextView = itemView.findViewById(R.id.impressionsTextView);
            clicksTextView = itemView.findViewById(R.id.clicksTextView);
            ctrTextView = itemView.findViewById(R.id.ctrTextView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
            typeTextView = itemView.findViewById(R.id.typeTextView);
        }

        public void bind(MessageAnalytics analytics) {
            messageIdTextView.setText("消息ID: " + analytics.getMessageId());
            impressionsTextView.setText("展示次数: " + analytics.getImpressionCount());
            clicksTextView.setText("点击次数: " + analytics.getClickCount());
            ctrTextView.setText(String.format("点击率: %.2f%%", analytics.getCtr() * 100));
            dateTextView.setText("日期: " + analytics.getMessageDate());
            typeTextView.setText("类型: " + analytics.getMessageType());
        }
    }
}