package org.example.ainust.service;

import org.example.ainust.dto.LoginRequest;
import org.example.ainust.dto.LoginResponse;
import org.example.ainust.dto.RegisterRequest;
import org.example.ainust.dto.RegisterResponse;
import org.example.ainust.entity.Organization;
import org.example.ainust.entity.User;
import org.example.ainust.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.UUID;
@Service
public class AuthService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrganizationService organizationService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthenticationManager authenticationManager;

    public LoginResponse login(LoginRequest request) {
        // 1. 验证组织是否存在
        Organization org = organizationService.getOrganizationById(request.getOrganization());
        if (org == null) {
            throw new RuntimeException("Organization not found");
        }
        
        // 2. 根据邮箱和组织查询用户
        User user = userMapper.findByEmailAndOrganization(
            request.getEmail(), 
            request.getOrganization()
        );
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        
        // 3. 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid password");
        }
        
        // 4. 【新增】使用 Spring Security 进行认证
        try {
            // 创建认证请求对象
            UsernamePasswordAuthenticationToken authRequest = 
                new UsernamePasswordAuthenticationToken(
                    request.getEmail(),  // 用户名（邮箱）
                    request.getPassword()  // 密码
                );
            
            // 使用 AuthenticationManager 进行认证
            // 这里会调用 UserDetailsServiceImpl.loadUserByUsername()
            // 然后验证密码
            Authentication authentication = authenticationManager.authenticate(authRequest);
            
            // 5. 【新增】保存认证信息到 SecurityContext
            // 这样 Spring Security 就知道用户已登录了
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
        } catch (Exception e) {
            // 如果认证失败，抛出异常
            throw new RuntimeException("认证失败: " + e.getMessage());
        }
        
        // 6. 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(null);  // 暂时为null，后续可以添加JWT
        
        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setName(user.getName());
        userInfo.setEmail(user.getEmail());
        userInfo.setRole(user.getRole());
        userInfo.setOrganization(user.getOrganizationName());
        userInfo.setAvatar(user.getAvatar());
        response.setUser(userInfo);
        
        return response;
    }

    public RegisterResponse register(RegisterRequest request) {
        // 1. 验证姓名长度
        if (request.getName() == null || request.getName().length() < 2) {
            throw new RuntimeException("姓名至少2个字符");
        }
        
        // 2. 验证邮箱格式（简单验证）
        if (request.getEmail() == null || !request.getEmail().contains("@")) {
            throw new RuntimeException("邮箱格式不正确");
        }
        
        // 3. 验证密码长度
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            throw new RuntimeException("密码长度至少6个字符");
        }
        
        // 4. 检查邮箱是否已存在
        if (userMapper.existsByEmail(request.getEmail())) {
            throw new RuntimeException("该邮箱已被注册");
        }
        
        // 5. 验证组织是否存在
        Organization org = organizationService.getOrganizationById(request.getOrganization());
        if (org == null) {
            throw new RuntimeException("组织不存在");
        }
        
        // 6. 创建用户对象
        User user = new User();
        user.setId(UUID.randomUUID().toString());  // 生成唯一ID
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));  // 加密密码
        user.setRole("Visitor");  // 默认角色为Visitor
        user.setOrganizationId(request.getOrganization());
        user.setOrganizationName(org.getName());
        
        // 7. 插入数据库
        int result = userMapper.insert(user);
        if (result <= 0) {
            throw new RuntimeException("注册失败");
        }
        
        // 8. 构建响应
        RegisterResponse response = new RegisterResponse();
        response.setUserId(user.getId());
        response.setEmail(user.getEmail());
        
        return response;
    }

    

}