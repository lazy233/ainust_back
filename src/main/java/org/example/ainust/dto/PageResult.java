package org.example.ainust.dto;

import java.util.List;

public class PageResult<T> {
    List<T> list;
    Long total;
    Integer page;
    Integer pageSize;
    Long totalPages;
    Long totalElements;

    public PageResult(List<T> list, Long total, Integer page, Integer pageSize, Long totalPages, Long totalElements) {
        this.list = list;
        this.total = total;
        this.page = page;
        this.pageSize = pageSize;
        this.totalPages = totalPages;
        this.totalElements = totalElements;
    }   
    public List<T> getList() {
        return list;
    }
    public Long getTotal() {
        return total;
    }
    public Integer getPage() {
        return page;
    }

    public Integer getPageSize() {
        return pageSize;
    }
    public Long getTotalPages() {
        return totalPages;
    }
    public Long getTotalElements() {
        return totalElements;
    }   
    public void setList(List<T> list) {
        this.list = list;
    }
    public void setTotal(Long total) {
        this.total = total;
    }
    public void setPage(Integer page) {
        this.page = page;
    }
    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
    public void setTotalPages(Long totalPages) {
        this.totalPages = totalPages;
    }
    public void setTotalElements(Long totalElements) {
        this.totalElements = totalElements;
    }
}
