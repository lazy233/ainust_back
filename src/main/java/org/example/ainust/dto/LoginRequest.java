package org.example.ainust.dto;

/**
 * 登录请求 DTO
 */
public class LoginRequest {
    private String email;        // 邮箱
    private String password;      // 密码
    private String organization; // 组织ID
    
    // 构造函数
    public LoginRequest() {}
    
    // Getter 和 Setter（需要全部生成）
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