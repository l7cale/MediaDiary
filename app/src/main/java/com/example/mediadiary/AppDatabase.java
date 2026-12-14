package com.example.mediadiary;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// 声明实体和版本号
@Database(entities = {MediaRecord.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    // 暴露 DAO
    public abstract MediaDao mediaDao();

    // 单例模式获取 Database
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "media_diary_database")
                    .fallbackToDestructiveMigration() // 数据库升级时直接重建
                    .build();
        }
        return instance;
    }
}