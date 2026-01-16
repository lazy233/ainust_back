package org.example.ainust.dto;

/**
 * 注册响应 DTO
 */
public class RegisterResponse {
    private String userId;   // 用户ID
    private String email;    // 邮箱
    
    // Getter 和 Setter
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
}