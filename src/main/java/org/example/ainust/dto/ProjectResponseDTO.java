package org.example.ainust.dto;

import java.util.List;

/**
 * 项目响应 DTO
 * 返回给前端的项目信息
 */
public class ProjectResponseDTO {
    private String id;
    private String name;
    private String description;
    private String status;
    private List<ProjectMemberDTO> members;      // 成员列表（包含ID和名称）
    private List<DirectionDTO> directions;       // 研究方向列表（包含ID和名称）
    private String createdBy;
    private String createdByName;
    private String createdAt;  // ISO格式
    private String updatedAt;  // ISO格式
    
    // 构造函数
    public ProjectResponseDTO() {}
    
    // Getter 和 Setter
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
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
    
    public List<ProjectMemberDTO> getMembers() {
        return members;
    }
    
    public void setMembers(List<ProjectMemberDTO> members) {
        this.members = members;
    }
    
    public List<DirectionDTO> getDirections() {
        return directions;
    }
    
    public void setDirections(List<DirectionDTO> directions) {
        this.directions = directions;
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
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
