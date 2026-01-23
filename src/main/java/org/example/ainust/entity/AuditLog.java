package org.example.ainust.entity;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 * 对应数据库 audit_logs 表
 */
public class AuditLog {
    private String id;              // 日志ID
    private String userId;          // 用户ID
    private String userName;        // 用户名
    private String action;          // 操作类型：create, edit, delete, permission_change
    private String resource;        // 资源类型：Paper, Project, User, Organization, FAQ等
    private String resourceId;      // 资源ID
    private String details;         // 详细信息（JSON格式）
    private LocalDateTime timestamp; // 时间戳
    
    // 无参构造函数（MyBatis 需要）
    public AuditLog() {}
    
    // Getter 和 Setter 方法（需要全部生成）
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    public String getResource() {
        return resource;
    }
    
    public void setResource(String resource) {
        this.resource = resource;
    }
    
    public String getResourceId() {
        return resourceId;
    }
    
    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }
    
    public String getDetails() {
        return details;
    }
    
    public void setDetails(String details) {
        this.details = details;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}