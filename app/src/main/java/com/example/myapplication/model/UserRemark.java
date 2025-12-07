package com.example.myapplication.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_remarks")
public class UserRemark {
    @PrimaryKey
    private int messageId;
    private String remark;

    public UserRemark() {
    }

    @Ignore
    public UserRemark(int messageId, String remark) {
        this.messageId = messageId;
        this.remark = remark;
    }

    // Getters and Setters
    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}