package com.example.mediadiary;

public class HistoryRecord {
    private int id;
    private int recordId;
    private String browseTime;

    public HistoryRecord(int recordId, String browseTime) {
        this.recordId = recordId;
        this.browseTime = browseTime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }
    public String getBrowseTime() { return browseTime; }
    public void setBrowseTime(String browseTime) { this.browseTime = browseTime; }
}