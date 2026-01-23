package org.example.ainust.dto;

import java.time.LocalDate;

/**
 * 组会查询请求 DTO
 */
public class MeetingQueryRequest {
    private Integer page = 1;           // 页码（从1开始，默认1）
    private Integer pageSize = 10;      // 每页数量（默认10）
    private String week;                // 筛选特定周次（YYYY-WW格式）
    private String title;               // 模糊搜索标题
    private LocalDate startDate;        // 开始日期
    private LocalDate endDate;          // 结束日期
    
    // 构造函数
    public MeetingQueryRequest() {}
    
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
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    /**
     * 计算偏移量（用于 SQL LIMIT 子句）
     * @return (page - 1) * pageSize
     */
    public Integer getOffset() {
        return (page - 1) * pageSize;
    }
}
