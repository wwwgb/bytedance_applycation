package com.example.myapplication.data;

import android.content.Context;
import com.example.myapplication.db.AnalyticsDao;
import com.example.myapplication.db.AppDatabase;
import com.example.myapplication.db.MessageDao;
import com.example.myapplication.model.Message;
import com.example.myapplication.model.MessageAnalytics;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AnalyticsRepository {
    private AnalyticsDao analyticsDao;
    private MessageDao messageDao;
    
    public AnalyticsRepository(Context context) {
        AppDatabase database = AppDatabase.getDatabase(context);
        analyticsDao = database.analyticsDao();
        messageDao = database.messageDao();
    }
    
    /**
     * 初始化消息分析数据
     * 当消息首次加载时调用此方法
     */
    public void initializeMessageAnalytics(List<Message> messages) {
        for (Message message : messages) {
            // 检查是否已存在分析数据
            MessageAnalytics existing = analyticsDao.getAnalyticsByMessageId(message.getId());
            if (existing == null) {
                // 提取日期部分（假设时间格式为 "yyyy-MM-dd HH:mm:ss"）
                String date = extractDateFromTime(message.getTime());
                MessageAnalytics analytics = new MessageAnalytics(
                    message.getId(), 
                    message.getType(), 
                    date
                );
                analyticsDao.insert(analytics);
            }
        }
    }
    
    /**
     * 记录消息展示
     */
    public void recordImpression(int messageId) {
        MessageAnalytics analytics = analyticsDao.getAnalyticsByMessageId(messageId);
        if (analytics != null) {
            analytics.incrementImpression();
            analyticsDao.update(analytics);
        }
    }
    
    /**
     * 记录消息点击
     */
    public void recordClick(int messageId) {
        MessageAnalytics analytics = analyticsDao.getAnalyticsByMessageId(messageId);
        if (analytics != null) {
            analytics.incrementClick();
            analyticsDao.update(analytics);
        }
    }
    
    /**
     * 获取每日未读消息数
     */
    public int getDailyUnreadCount(String date) {
        return analyticsDao.getDailyUnreadCount(date);
    }
    
    /**
     * 获取指定类型消息的召回率
     * 召回率 = 点击该类型消息的用户数 / 接收到该类型消息的总用户数
     */
    public double getMessageTypeRecallRate(int messageType) {
        int totalCount = analyticsDao.getTotalCountByType(messageType);
        int clickedCount = analyticsDao.getClickedCountByType(messageType);
        
        if (totalCount == 0) {
            return 0.0;
        }
        
        return (double) clickedCount / totalCount;
    }
    
    /**
     * 获取消息CTR（点击率）
     */
    public double getMessageCTR(int messageId) {
        MessageAnalytics analytics = analyticsDao.getAnalyticsByMessageId(messageId);
        if (analytics != null) {
            return analytics.getCtr();
        }
        return 0.0;
    }
    
    /**
     * 获取所有分析数据
     */
    public List<MessageAnalytics> getAllAnalytics() {
        return analyticsDao.getAllAnalytics();
    }
    
    /**
     * 获取指定日期的分析数据
     */
    public List<MessageAnalytics> getAnalyticsByDate(String date) {
        return analyticsDao.getAnalyticsByDate(date);
    }
    
    /**
     * 获取指定类型的分析数据
     */
    public List<MessageAnalytics> getAnalyticsByType(int type) {
        return analyticsDao.getAnalyticsByType(type);
    }
    
    /**
     * 获取点击率最高的消息
     */
    public List<MessageAnalytics> getTopCTRMessages(int limit) {
        return analyticsDao.getTopCTRMessages(limit);
    }
    
    /**
     * 获取展示次数最多的消息
     */
    public List<MessageAnalytics> getMostImpressionsMessages(int limit) {
        return analyticsDao.getMostImpressionsMessages(limit);
    }
    
    /**
     * 获取点击次数最多的消息
     */
    public List<MessageAnalytics> getMostClickedMessages(int limit) {
        return analyticsDao.getMostClickedMessages(limit);
    }
    
    /**
     * 从完整时间字符串中提取日期部分
     */
    private String extractDateFromTime(String time) {
        if (time == null || time.isEmpty()) {
            // 返回今天的日期
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            return sdf.format(new Date());
        }
        
        // 假设时间格式为 "yyyy-MM-dd HH:mm:ss"
        if (time.contains(" ")) {
            return time.substring(0, time.indexOf(" "));
        }
        
        // 如果没有空格，可能是日期格式
        if (time.length() >= 10) {
            return time.substring(0, 10);
        }
        
        // 默认返回原字符串
        return time;
    }
}