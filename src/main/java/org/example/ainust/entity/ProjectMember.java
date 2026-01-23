package org.example.ainust.entity;

import java.time.LocalDateTime;

/**
 * 项目成员实体类
 * 对应数据库 project_members 表
 */
public class ProjectMember {
    private String id;
    private String projectId;
    private String userId;
    private String userName;
    private String role;
    private LocalDateTime joinedAt;
    
    // 构造函数
    public ProjectMember() {}
    
    public String getUserName() {
        return userName;
    }
    public void setUserName(String userName) {
        this.userName = userName;
    }
    // Getter 和 Setter 方法（需要全部生成）
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getProjectId() {
        return projectId;
    }
    
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
    
    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
