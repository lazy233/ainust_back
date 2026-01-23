package org.example.ainust.entity;

import java.time.LocalDateTime;

/**
 * 会议记录实体类
 * 对应数据库 meeting_records 表
 */
public class MeetingRecord {
    private String id;
    private String meetingId;  // 组会ID
    private String type;  // PaperShare, WorkReport, Discussion, Other
    private String title;  // 标题
    private String content;  // 详细内容
    private String presenterId;  // 分享/汇报人ID
    private String presenterName;  // 分享/汇报人名称（冗余字段）
    private String projectId;  // 关联的项目ID
    private String projectName;  // 关联的项目名称（冗余字段）
    private String paperId;  // 如果是论文分享，关联的论文ID
    private String createdBy;  // 创建者ID
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 构造函数
    public MeetingRecord() {}
    
    // Getter 和 Setter 方法
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getMeetingId() {
        return meetingId;
    }
    
    public void setMeetingId(String meetingId) {
        this.meetingId = meetingId;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getPresenterId() {
        return presenterId;
    }
    
    public void setPresenterId(String presenterId) {
        this.presenterId = presenterId;
    }
    
    public String getPresenterName() {
        return presenterName;
    }
    
    public void setPresenterName(String presenterName) {
        this.presenterName = presenterName;
    }
    
    public String getProjectId() {
        return projectId;
    }
    
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    
    public String getProjectName() {
        return projectName;
    }
    
    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }
    
    public String getPaperId() {
        return paperId;
    }
    
    public void setPaperId(String paperId) {
        this.paperId = paperId;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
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
}
