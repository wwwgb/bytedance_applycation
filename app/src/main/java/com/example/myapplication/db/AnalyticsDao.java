package com.example.myapplication.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.myapplication.model.MessageAnalytics;
import java.util.List;

@Dao
public interface AnalyticsDao {
    @Query("SELECT * FROM message_analytics")
    List<MessageAnalytics> getAllAnalytics();
    
    @Query("SELECT * FROM message_analytics WHERE messageId = :messageId LIMIT 1")
    MessageAnalytics getAnalyticsByMessageId(int messageId);
    
    @Insert
    void insert(MessageAnalytics analytics);
    
    @Update
    void update(MessageAnalytics analytics);
    
    @Query("DELETE FROM message_analytics WHERE messageId = :messageId")
    void deleteByMessageId(int messageId);
    
    @Insert
    void insertAll(List<MessageAnalytics> analyticsList);
    
    // 获取指定日期的未读消息数量
    @Query("SELECT COUNT(*) FROM message_analytics ma JOIN messages m ON ma.messageId = m.id WHERE m.unread = 1 AND m.time LIKE :date || '%'")
    int getUnreadCountByDate(String date);
    
    // 获取指定日期的所有消息分析数据
    @Query("SELECT * FROM message_analytics WHERE messageDate = :date")
    List<MessageAnalytics> getAnalyticsByDate(String date);
    
    // 获取指定类型的消息分析数据
    @Query("SELECT * FROM message_analytics WHERE messageType = :type")
    List<MessageAnalytics> getAnalyticsByType(int type);
    
    // 获取点击率最高的消息
    @Query("SELECT * FROM message_analytics WHERE impressionCount > 0 ORDER BY (clickCount * 1.0 / impressionCount) DESC LIMIT :limit")
    List<MessageAnalytics> getTopCTRMessages(int limit);
    
    // 获取展示次数最多的消息
    @Query("SELECT * FROM message_analytics ORDER BY impressionCount DESC LIMIT :limit")
    List<MessageAnalytics> getMostImpressionsMessages(int limit);
    
    // 获取点击次数最多的消息
    @Query("SELECT * FROM message_analytics ORDER BY clickCount DESC LIMIT :limit")
    List<MessageAnalytics> getMostClickedMessages(int limit);
    
    // 获取指定日期的未读消息统计
    @Query("SELECT COUNT(*) as unreadCount FROM messages WHERE unread = 1 AND time LIKE :date || '%'")
    int getDailyUnreadCount(String date);
    
    // 获取指定类型消息的召回率相关数据
    @Query("SELECT COUNT(*) as totalCount FROM messages WHERE type = :type")
    int getTotalCountByType(int type);
    
    @Query("SELECT COUNT(*) as clickedCount FROM message_analytics ma JOIN messages m ON ma.messageId = m.id WHERE m.type = :type AND ma.clickCount > 0")
    int getClickedCountByType(int type);
}