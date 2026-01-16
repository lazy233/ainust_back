package org.example.ainust.dto;

/**
 * 登录响应 DTO
 */
public class LoginResponse {
    private String token;      // JWT Token（暂时为null，后续可以添加）
    private UserInfo user;     // 用户信息
    
    // 内部类：用户信息
    public static class UserInfo {
        private String id;
        private String name;
        private String email;
        private String role;
        private String organization;  // 组织名称
        private String avatar;
        
        // Getter 和 Setter（需要全部生成）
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
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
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
        
        public String getAvatar() {
            return avatar;
        }
        
        public void setAvatar(String avatar) {
            this.avatar = avatar;
        }
    }
    
    // Getter 和 Setter
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public UserInfo getUser() {
        return user;
    }
    
    public void setUser(UserInfo user) {
        this.user = user;
    }
}