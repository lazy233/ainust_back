package org.example.ainust.dto;

import java.time.LocalDateTime;


public class AuditLogQueryRequest {
    private Integer page = 1;           // 页码（从1开始，默认1）
    private Integer pageSize = 10;      // 每页数量（默认10）
    private String userId;              // 用户ID（可选筛选条件）
    private String action;              // 操作类型（可选筛选条件）
    private String resource;            // 资源类型（可选筛选条件）
    private LocalDateTime startTime;    // 开始时间（可选筛选条件）
    private LocalDateTime endTime;      // 结束时间（可选筛选条件）
    
    // 无参构造函数
    public AuditLogQueryRequest() {}
    
    // Getter 和 Setter 方法
    public Integer getPage() {
        return page;
    }
    
    public void setPage(Integer page) {
        this.page = page != null && page > 0 ? page : 1;  // 确保页码至少为1
    }
    
    public Integer getPageSize() {
        return pageSize;
    }
    public void setPageSize(Integer pageSize) {
        // 限制每页数量范围（1-100），防止过大查询
        if (pageSize != null && pageSize > 0 && pageSize <= 100) {
            this.pageSize = pageSize;
        } else {
            this.pageSize = 10;  // 默认10
        }
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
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
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
     
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    /**
     * 计算偏移量（用于 SQL LIMIT 子句）
     * @return (page - 1) * pageSize
     */
    public Integer getOffset() {
        return (page - 1) * pageSize;
    }
}
