package com.example.mediadiary;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MediaDao {

    @Insert
    void insert(MediaRecord record);

    @Update
    void update(MediaRecord record);

    @Delete
    void delete(MediaRecord record);

    // 查询所有记录，按 id 倒序排列
    @Query("SELECT * FROM media_records ORDER BY id DESC")
    List<MediaRecord> getAllRecords();

    // 按状态查询（拓展功能用）
    @Query("SELECT * FROM media_records WHERE status = :status")
    List<MediaRecord> getRecordsByStatus(String status);
}
