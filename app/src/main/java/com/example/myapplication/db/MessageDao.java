package com.example.myapplication.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.myapplication.model.Message;
import java.util.List;

@Dao
public interface MessageDao {
    @Query("SELECT * FROM messages")
    List<Message> getAllMessages();

    @Query("SELECT * FROM messages WHERE id = :id LIMIT 1")
    Message getMessageById(int id);

    @Insert
    void insert(Message message);

    @Update
    void update(Message message);

    @Query("DELETE FROM messages WHERE id = :id")
    void deleteById(int id);
    
    @Insert
    void insertAll(List<Message> messages);
    
    @Query("UPDATE messages SET unread = :unread WHERE id = :id")
    void updateUnreadStatus(int id, boolean unread);
}