package org.example.ainust.controller;
import org.example.ainust.annotation.AuditLog;
import org.example.ainust.common.Result;
import org.example.ainust.dto.LoginRequest;
import org.example.ainust.dto.LoginResponse;
import org.example.ainust.dto.RegisterRequest;
import org.example.ainust.dto.RegisterResponse;
import org.example.ainust.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;  // ← 新增导入
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;  // ← 新增导入
import javax.servlet.http.HttpSession;  // ← 新增导入

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * 用户登录
     * POST /api/auth/login
     */
    @PostMapping("/login")
    @AuditLog(
        action = "login",  // 操作类型：用户登录
        resource = "User",  // 资源类型
        resourceId = "#request.email",  // 从请求参数中获取 email
        details = "'{\"email\":\"' + #request.email + '\",\"organization\":\"' + #request.organization + '\"}'"  // JSON 格式的详细信息
    )
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return Result.success("登录成功", response);
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("服务器错误");
        }
    }
    
    /**
     * 用户注册
     * POST /api/auth/register
     */
    @PostMapping("/register")
    @AuditLog(
        action = "create",  // 操作类型
        resource = "User",  // 资源类型
        resourceId = "#result.data.userId",  // 从返回值中获取 userId
        details = "'{\"email\":\"' + #request.email + '\",\"name\":\"' + #request.name + '\"}'"  // JSON 格式的详细信息
    )
    public Result<RegisterResponse> register(@RequestBody RegisterRequest request) {
        try {
            RegisterResponse response = authService.register(request);
            return Result.success("注册成功", response);
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("服务器错误");
        }
    }

   /**
     * 用户退出登录
     * POST /api/auth/logout
     */
   @PostMapping("/logout")
   @AuditLog(
    action = "logout",  // 操作类型：用户退出登录
    resource = "User",  // 资源类型
    resourceId = ""  // 退出时无法从方法参数中获取用户ID，会在 AOP 中从 SecurityContext 获取
)
   public Result<Void> logout(HttpServletRequest request) {
       try {
           // 1. 清除 SecurityContext（清除认证信息）
           SecurityContextHolder.clearContext();
           
           // 2. 使 Session 失效（清除服务器端的 Session）
           HttpSession session = request.getSession(false);
           if (session != null) {
               session.invalidate();
           }
           
           // 3. 返回成功响应
           return Result.success("退出成功", null);
           
       } catch (Exception e) {
           return Result.serverError("退出失败");
       }
   }
   
}