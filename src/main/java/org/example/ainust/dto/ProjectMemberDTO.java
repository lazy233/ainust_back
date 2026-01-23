package org.example.ainust.dto;

/**
 * 项目成员 DTO
 * 用于返回项目成员信息（包含ID、名称和项目角色）
 */
public class ProjectMemberDTO {
    private String id;      // 用户ID
    private String name;    // 用户名称
    private String role;    // 成员在项目中的角色
    
    // 构造函数
    public ProjectMemberDTO() {}
    
    public ProjectMemberDTO(String id, String name, String role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }
    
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
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
}
