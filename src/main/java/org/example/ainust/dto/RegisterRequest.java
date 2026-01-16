package org.example.ainust.dto;

/**
 * 注册请求 DTO
 */
public class RegisterRequest {
    private String name;         // 姓名
    private String email;        // 邮箱
    private String password;     // 密码
    private String organization; // 组织ID
    
    // 构造函数
    public RegisterRequest() {}
    
    // Getter 和 Setter（需要全部生成）
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getOrganization() {
        return organization;
    }
    
    public void setOrganization(String organization) {
        this.organization = organization;
    }
}