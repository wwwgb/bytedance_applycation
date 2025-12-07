package com.example.myapplication.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * 消息分析数据模型
 * 用于存储消息的分析数据，如点击次数、展示次数等
 */
@Entity(tableName = "message_analytics")
public class MessageAnalytics {
    @PrimaryKey
    private int messageId;
    
    // 消息展示次数
    private int impressionCount;
    
    // 消息点击次数
    private int clickCount;
    
    // 消息类型（用于分类统计）
    private int messageType;
    
    // 消息发送日期（用于每日统计）
    private String messageDate;
    
    // 是否已读
    private boolean isRead;
    
    public MessageAnalytics() {
    }
    
    @Ignore
    public MessageAnalytics(int messageId, int messageType, String messageDate) {
        this.messageId = messageId;
        this.messageType = messageType;
        this.messageDate = messageDate;
        this.impressionCount = 0;
        this.clickCount = 0;
        this.isRead = false;
    }
    
    // Getters and Setters
    public int getMessageId() {
        return messageId;
    }
    
    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }
    
    public int getImpressionCount() {
        return impressionCount;
    }
    
    public void setImpressionCount(int impressionCount) {
        this.impressionCount = impressionCount;
    }
    
    public int getClickCount() {
        return clickCount;
    }
    
    public void setClickCount(int clickCount) {
        this.clickCount = clickCount;
    }
    
    public int getMessageType() {
        return messageType;
    }
    
    public void setMessageType(int messageType) {
        this.messageType = messageType;
    }
    
    public String getMessageDate() {
        return messageDate;
    }
    
    public void setMessageDate(String messageDate) {
        this.messageDate = messageDate;
    }
    
    public boolean isRead() {
        return isRead;
    }
    
    public void setRead(boolean read) {
        isRead = read;
    }
    
    /**
     * 增加展示次数
     */
    public void incrementImpression() {
        this.impressionCount++;
    }
    
    /**
     * 增加点击次数
     */
    public void incrementClick() {
        this.clickCount++;
    }
    
    /**
     * 计算点击率CTR (Click-Through Rate)
     * @return CTR值，如果展示次数为0则返回0
     */
    public double getCtr() {
        if (impressionCount == 0) {
            return 0.0;
        }
        return (double) clickCount / impressionCount;
    }
}