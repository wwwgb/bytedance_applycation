package com.example.myapplication.ui;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.adapter.AnalyticsAdapter;
import com.example.myapplication.data.AnalyticsRepository;
import com.example.myapplication.model.MessageAnalytics;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {
    private AnalyticsRepository analyticsRepository;
    private TextView unreadCountTextView;
    private TextView ctrTextView;
    private TextView recallRateTextView;
    private RecyclerView analyticsRecyclerView;
    private AnalyticsAdapter analyticsAdapter;
    private List<MessageAnalytics> analyticsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        initViews();
        loadData();
    }

    private void initViews() {
        unreadCountTextView = findViewById(R.id.unreadCountTextView);
        ctrTextView = findViewById(R.id.ctrTextView);
        recallRateTextView = findViewById(R.id.recallRateTextView);
        analyticsRecyclerView = findViewById(R.id.analyticsRecyclerView);
        
        analyticsRepository = new AnalyticsRepository(this);
        
        // 设置RecyclerView
        analyticsList = new java.util.ArrayList<>();
        analyticsAdapter = new AnalyticsAdapter(analyticsList);
        analyticsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        analyticsRecyclerView.setAdapter(analyticsAdapter);
    }

    private void loadData() {
        // 获取今日日期
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());
        
        // 获取今日未读消息数
        int unreadCount = analyticsRepository.getDailyUnreadCount(today);
        unreadCountTextView.setText(getString(R.string.unread_count_label) + ": " + unreadCount);
        
        // 获取所有分析数据用于计算平均CTR
        List<MessageAnalytics> allAnalytics = analyticsRepository.getAllAnalytics();
        if (!allAnalytics.isEmpty()) {
            double totalCtr = 0;
            int validCount = 0;
            
            for (MessageAnalytics analytics : allAnalytics) {
                double ctr = analytics.getCtr();
                if (ctr >= 0) {  // 只计算有效的CTR
                    totalCtr += ctr;
                    validCount++;
                }
            }
            
            double averageCtr = validCount > 0 ? totalCtr / validCount : 0;
            ctrTextView.setText(String.format("%s: %.2f%%", getString(R.string.ctr_label), averageCtr * 100));
        } else {
            ctrTextView.setText(getString(R.string.ctr_label) + ": 0%");
        }
        
        // 获取类型1消息的召回率（示例）
        double recallRate = analyticsRepository.getMessageTypeRecallRate(1);
        recallRateTextView.setText(String.format("%s: %.2f%%", getString(R.string.recall_rate_label), recallRate * 100));
        
        // 加载详细数据
        loadDetailedData();
    }
    
    private void loadDetailedData() {
        // 获取所有分析数据
        List<MessageAnalytics> allAnalytics = analyticsRepository.getAllAnalytics();
        analyticsList.clear();
        analyticsList.addAll(allAnalytics);
        analyticsAdapter.notifyDataSetChanged();
    }
}