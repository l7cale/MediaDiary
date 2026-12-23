package com.example.mediadiary;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "media_records")
public class MediaRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;        // 标题
    private String category;     // 分类：电影 / 动漫 / 书籍
    private String status;       // 状态：想看 / 在看 / 已看完
    private String source;       // 来源：B站、爱奇艺等
    private String wishReason;   // 想看契机
    private String finishTime;   // 看完时间
    private String place;        // 看完地点
    private String companion;    // 同行人
    private String feeling;      // 观后感
    private String imagePath;    // 本地图片路径
    private float rating; // 评分，0-5星
    private boolean isTop; // 是否置顶，默认不置顶

    // getter 和 setter
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
    public boolean isTop() { return isTop; }
    public void setTop(boolean top) { isTop = top; }

    // Room 需要无参构造
    public MediaRecord() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getWishReason() { return wishReason; }
    public void setWishReason(String wishReason) { this.wishReason = wishReason; }
    public String getFinishTime() { return finishTime; }
    public void setFinishTime(String finishTime) { this.finishTime = finishTime; }
    public String getPlace() { return place; }
    public void setPlace(String place) { this.place = place; }
    public String getCompanion() { return companion; }
    public void setCompanion(String companion) { this.companion = companion; }
    public String getFeeling() { return feeling; }
    public void setFeeling(String feeling) { this.feeling = feeling; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
