package com.example.myapplication.db;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.myapplication.model.UserRemark;
import com.example.myapplication.model.Message;
import com.example.myapplication.model.MessageAnalytics;

@Database(entities = {UserRemark.class, Message.class, MessageAnalytics.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;
    
    public abstract UserRemarkDao userRemarkDao();
    public abstract MessageDao messageDao();
    public abstract AnalyticsDao analyticsDao();
    
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "message_database")
                            .allowMainThreadQueries() // 仅用于演示，实际项目中应使用异步查询
                            .fallbackToDestructiveMigration() // 在版本升级时丢弃现有数据并重新创建数据库
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}