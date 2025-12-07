package com.example.myapplication.data;

import android.content.Context;
import com.example.myapplication.db.AppDatabase;
import com.example.myapplication.model.Message;
import com.example.myapplication.model.UserRemark;
import java.util.List;
import java.util.concurrent.Executors;

public class MessageRepository {
    private AppDatabase database;
    private JsonDataLoader jsonDataLoader;
    
    public MessageRepository(Context context) {
        database = AppDatabase.getDatabase(context);
        jsonDataLoader = new JsonDataLoader();
    }
    
    /**
     * 获取所有消息（合并JSON数据和数据库中的数据）
     */
    public List<Message> getAllMessages(Context context) {
        // 从JSON加载原始数据
        List<Message> jsonMessages = JsonDataLoader.loadMessagesFromAssets(context);
        
        // 从数据库获取备注信息和消息状态
        List<UserRemark> remarks = database.userRemarkDao().getAllRemarks();
        List<Message> dbMessages = database.messageDao().getAllMessages();
        
        // 合并数据：将备注信息和未读状态应用到消息中
        if (jsonMessages != null) {
            // 应用数据库中的备注信息
            if (remarks != null) {
                for (Message message : jsonMessages) {
                    // 应用备注信息
                    for (UserRemark remark : remarks) {
                        if (message.getId() == remark.getMessageId()) {
                            message.setNickname(remark.getRemark());
                            break;
                        }
                    }
                }
            }
            
            // 应用数据库中的未读状态
            if (dbMessages != null) {
                for (Message jsonMessage : jsonMessages) {
                    for (Message dbMessage : dbMessages) {
                        if (jsonMessage.getId() == dbMessage.getId()) {
                            jsonMessage.setUnread(dbMessage.isUnread());
                            break;
                        }
                    }
                }
            }
            
            // 将JSON消息保存到数据库（如果数据库中还没有这些消息）
            if (dbMessages == null || dbMessages.isEmpty()) {
                Executors.newSingleThreadExecutor().execute(() -> {
                    database.messageDao().insertAll(jsonMessages);
                });
            }
        }
        
        return jsonMessages;
    }
    
    /**
     * 保存用户备注
     */
    public void saveUserRemark(int messageId, String remark) {
        try {
            UserRemark userRemark = database.userRemarkDao().getRemarkByMessageId(messageId);
            if (userRemark != null) {
                userRemark.setRemark(remark);
                database.userRemarkDao().update(userRemark);
            } else {
                userRemark = new UserRemark(messageId, remark);
                database.userRemarkDao().insert(userRemark);
            }
        } catch (Exception e) {
            // 如果保存失败，记录错误日志
            e.printStackTrace();
        }
    }
    
    /**
     * 获取指定消息的备注
     */
    public String getUserRemark(int messageId) {
        UserRemark userRemark = database.userRemarkDao().getRemarkByMessageId(messageId);
        return userRemark != null ? userRemark.getRemark() : null;
    }
    
    /**
     * 更新消息的已读状态
     */
    public void updateMessageUnreadStatus(int messageId, boolean unread) {
        database.messageDao().updateUnreadStatus(messageId, unread);
    }
}