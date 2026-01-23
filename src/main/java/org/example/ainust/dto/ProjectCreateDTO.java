package org.example.ainust.dto;

import java.util.List;

/**
 * 创建项目请求 DTO
 */
public class ProjectCreateDTO {
    private String name;         // 项目名称（必填）
    private String description;  // 项目描述（必填）
    private String status;       // 项目状态（可选，默认active）
    private List<String> memberIds;      // 成员ID列表
    private List<String> directionIds;   // 研究方向ID列表
    
    // 构造函数
    public ProjectCreateDTO() {}
    
    // Getter 和 Setter
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public List<String> getMemberIds() {
        return memberIds;
    }
    
    public void setMemberIds(List<String> memberIds) {
        this.memberIds = memberIds;
    }
    
    public List<String> getDirectionIds() {
        return directionIds;
    }
    
    public void setDirectionIds(List<String> directionIds) {
        this.directionIds = directionIds;
    }
}
