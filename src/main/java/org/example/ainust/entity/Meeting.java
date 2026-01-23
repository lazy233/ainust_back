package org.example.ainust.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 组会实体类
 * 对应数据库 meetings 表
 */
public class Meeting {
    private String id;
    private LocalDate date;  // 组会日期
    private String week;  // YYYY-WW格式
    private String title;  // 组会标题
    private String summary;  // 组会总结
    private String notes;  // 会议笔记
    private String createdBy;  // 创建者ID
    private String createdByName;  // 创建者名称（冗余字段）
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 关联数据（不在数据库中，用于返回给前端）
    private List<String> relatedProjects;  // 关联的项目ID列表
    private List<String> relatedProjectNames;  // 关联的项目名称列表
    private List<MeetingRecord> records;  // 会议记录列表
    private List<ActionItem> actionItems;  // 行动项列表
    
    // 构造函数
    public Meeting() {}
    
    // Getter 和 Setter 方法
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public String getWeek() {
        return week;
    }
    
    public void setWeek(String week) {
        this.week = week;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getSummary() {
        return summary;
    }
    
    public void setSummary(String summary) {
        this.summary = summary;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getCreatedByName() {
        return createdByName;
    }
    
    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public List<String> getRelatedProjects() {
        return relatedProjects;
    }
    
    public void setRelatedProjects(List<String> relatedProjects) {
        this.relatedProjects = relatedProjects;
    }
    
    public List<String> getRelatedProjectNames() {
        return relatedProjectNames;
    }
    
    public void setRelatedProjectNames(List<String> relatedProjectNames) {
        this.relatedProjectNames = relatedProjectNames;
    }
    
    public List<MeetingRecord> getRecords() {
        return records;
    }
    
    public void setRecords(List<MeetingRecord> records) {
        this.records = records;
    }
    
    public List<ActionItem> getActionItems() {
        return actionItems;
    }
    
    public void setActionItems(List<ActionItem> actionItems) {
        this.actionItems = actionItems;
    }
}
