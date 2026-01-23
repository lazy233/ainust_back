package org.example.ainust.dto;

public class UserQueryRequst {
    private Integer page = 1;           // 页码（从1开始，默认1）
    private Integer pageSize = 10;      // 每页数量（默认10）
    private String role;
    private String organization;
    private String email;

    public UserQueryRequst(Integer page, Integer pageSize, String role, String organization, String email) {
        this.page = page;
        this.pageSize = pageSize;
        this.role = role;
        this.organization = organization;
        this.email = email;
    }


    public UserQueryRequst() {
    }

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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * 计算偏移量（用于 SQL LIMIT 子句）
     * @return (page - 1) * pageSize
     */
    public Integer getOffset() {
        return (page - 1) * pageSize;
    }
}
