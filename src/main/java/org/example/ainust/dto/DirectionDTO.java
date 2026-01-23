package org.example.ainust.dto;

/**
 * 研究方向 DTO
 * 用于返回研究方向信息（包含ID和名称）
 */
public class DirectionDTO {
    private String id;      // 研究方向ID
    private String name;    // 研究方向名称
    
    // 构造函数
    public DirectionDTO() {}
    
    public DirectionDTO(String id, String name) {
        this.id = id;
        this.name = name;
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
}
