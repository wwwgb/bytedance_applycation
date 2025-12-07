package com.example.myapplication.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "messages")
public class Message {
    @PrimaryKey
    private int id;
    private int type; // 1: 好友消息, 2: 系统消息
    private String avatar;
    private String nickname;
    private String time;
    private String content;
    private boolean unread;

    public Message() {
    }

    @Ignore
    public Message(int id, int type, String avatar, String nickname, String time, String content, boolean unread) {
        this.id = id;
        this.type = type;
        this.avatar = avatar;
        this.nickname = nickname;
        this.time = time;
        this.content = content;
        this.unread = unread;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isUnread() {
        return unread;
    }

    public void setUnread(boolean unread) {
        this.unread = unread;
    }

    @NonNull
    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", type=" + type +
                ", avatar='" + avatar + '\'' +
                ", nickname='" + nickname + '\'' +
                ", time='" + time + '\'' +
                ", content='" + content + '\'' +
                ", unread=" + unread +
                '}';
    }
}