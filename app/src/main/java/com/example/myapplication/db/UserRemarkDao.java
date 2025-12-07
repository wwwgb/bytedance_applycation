package com.example.myapplication.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.myapplication.model.UserRemark;
import java.util.List;

@Dao
public interface UserRemarkDao {
    @Query("SELECT * FROM user_remarks")
    List<UserRemark> getAllRemarks();

    @Query("SELECT * FROM user_remarks WHERE messageId = :messageId LIMIT 1")
    UserRemark getRemarkByMessageId(int messageId);

    @Insert
    void insert(UserRemark userRemark);

    @Update
    void update(UserRemark userRemark);

    @Query("DELETE FROM user_remarks WHERE messageId = :messageId")
    void deleteByMessageId(int messageId);
}