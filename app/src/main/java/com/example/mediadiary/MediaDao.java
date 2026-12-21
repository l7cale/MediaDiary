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

    // 根据ID查询单条记录
    @Query("SELECT * FROM media_records WHERE id = :id")
    MediaRecord getRecordById(int id);

    // 按分类查询
    @Query("SELECT * FROM media_records WHERE category = :category ORDER BY id DESC")
    List<MediaRecord> getRecordsByCategory(String category);

    // 按状态+分类联合查询
    @Query("SELECT * FROM media_records WHERE status = :status AND category = :category ORDER BY id DESC")
    List<MediaRecord> getRecordsByStatusAndCategory(String status, String category);

    // 联合查询：支持状态筛选、分类筛选、标题模糊搜索
    @Query("SELECT * FROM media_records " +
            "WHERE (:statusAll = 1 OR status = :status) " +
            "AND (:categoryAll = 1 OR category = :category) " +
            "AND (:keyword = '' OR title LIKE '%' || :keyword || '%') " +
            "ORDER BY id DESC")
    List<MediaRecord> getFilteredRecords(boolean statusAll, String status,
                                         boolean categoryAll, String category,
                                         String keyword);

    // 按状态查询
    @Query("SELECT * FROM media_records WHERE status = :status ORDER BY id DESC")
    List<MediaRecord> getRecordsByStatus(String status);

    // 按状态+关键词搜索
    @Query("SELECT * FROM media_records WHERE status = :status AND title LIKE '%' || :keyword || '%' ORDER BY id DESC")
    List<MediaRecord> getRecordsByStatusAndKeyword(String status, String keyword);

    // 按状态+分类筛选
    @Query("SELECT * FROM media_records WHERE status = :status AND category = :category ORDER BY id DESC")
    List<MediaRecord> getRecordsByStatusAndCategory(String status, String category);

}
