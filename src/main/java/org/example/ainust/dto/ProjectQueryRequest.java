package org.example.ainust.dto;

/**
 * 项目查询请求 DTO
 */
public class ProjectQueryRequest {
    private Integer page = 1;           // 页码（从1开始，默认1）
    private Integer pageSize = 10;      // 每页数量（默认10）
    private String status;              // 项目状态筛选（可选：active/archived）
    private String createdBy;           // 创建者ID筛选（可选）
    private String name;                // 项目名称筛选（可选，模糊查询）
    
    // 构造函数
    public ProjectQueryRequest() {}
    
    public ProjectQueryRequest(Integer page, Integer pageSize, String status, String createdBy, String name) {
        this.page = page;
        this.pageSize = pageSize;
        this.status = status;
        this.createdBy = createdBy;
        this.name = name;
    }
    
    // Getter 和 Setter
    public Integer getPage() {
        return page;
    }
    
    public void setPage(Integer page) {
        this.page = page;
    }
    
    public Integer getPageSize() {
        return pageSize;
    }
    
    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * 计算偏移量（用于 SQL LIMIT 子句）
     * @return (page - 1) * pageSize
     */
    public Integer getOffset() {
        return (page - 1) * pageSize;
    }
}
