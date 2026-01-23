package org.example.ainust.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.example.ainust.dto.AuditLogQueryRequest;
import org.example.ainust.dto.PageResult;
import org.example.ainust.entity.AuditLog;
import org.example.ainust.entity.User;
import org.example.ainust.mapper.AuditLogMapper;
import org.example.ainust.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 操作日志服务
 * 负责将日志保存到数据库
 */
@Service
public class AuditLogService {
    
    @Autowired
    private AuditLogMapper auditLogMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ObjectMapper objectMapper;  // Jackson 的 JSON 处理工具
    
    // ThreadLocal：用于保存用户邮箱（解决 logout 时 SecurityContext 被清除的问题）
    // AOP 在执行方法前保存用户邮箱，log() 方法在 SecurityContext 被清除时使用它
    private static final ThreadLocal<String> savedUserEmail = new ThreadLocal<>();
    
    /**
     * 设置保存的用户邮箱（供 AOP 调用）
     */
    public static void setSavedUserEmail(String email) {
        if (email != null && !email.isEmpty()) {
            savedUserEmail.set(email);
        }
    }
    
    /**
     * 获取保存的用户邮箱
     */
    private static String getSavedUserEmail() {
        return savedUserEmail.get();
    }
    
    /**
     * 清除保存的用户邮箱（避免内存泄漏）
     */
    public static void clearSavedUserEmail() {
        savedUserEmail.remove();
    }
    
    /**
     * 记录操作日志
     * 这个方法会被 AOP 切面调用
     * 
     * @param action 操作类型：create, edit, delete, permission_change, login, logout
     * @param resource 资源类型：Paper, Project, User, Organization, FAQ等
     * @param resourceId 资源ID
     * @param details 详细信息（JSON格式，可选）
     */
    public void log(String action, String resource, String resourceId, String details) {
        try {
            String email = null;
            String userId = null;
            String userName = null;
            
            // 1. 获取当前登录用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            // 2. 如果 SecurityContext 中有用户信息，从 Authentication 中获取
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof UserDetails) {
                    UserDetails userDetails = (UserDetails) principal;
                    email = userDetails.getUsername();  // 获取邮箱
                }
            }
            
            // 3. 如果 SecurityContext 中获取不到（可能已被清除，如 logout），尝试从 ThreadLocal 获取
            if (email == null || email.isEmpty()) {
                email = getSavedUserEmail();
            }
            
            // 4. 如果还是获取不到用户信息，不记录日志（logout 除外，因为可能已经设置了 savedUserEmail）
            if ((email == null || email.isEmpty()) && !"logout".equals(action)) {
                return;
            }
            
            // 5. 从数据库查询完整用户信息
            if (email != null && !email.isEmpty()) {
                User user = userMapper.findByEmail(email);
                if (user != null) {
                    userId = user.getId();
                    userName = user.getName();
                } else {
                    // 如果查询不到，使用 email 作为备用
                    userId = email;
                    userName = email;
                }
            }
            
            // 如果用户信息还是为空（logout 且没有保存的用户邮箱），不记录日志
            if (userId == null || userName == null) {
                return;
            }
            
            // 4. 处理 details：转换为有效的 JSON 格式
            // 数据库的 details 列是 JSON 类型，必须插入有效的 JSON
            String jsonDetails = convertToJson(details);
            
            // 5. 创建日志对象
            AuditLog auditLog = new AuditLog();
            auditLog.setId(UUID.randomUUID().toString());  // 生成唯一ID
            auditLog.setUserId(userId);
            auditLog.setUserName(userName);
            auditLog.setAction(action);
            auditLog.setResource(resource);
            auditLog.setResourceId(resourceId);
            auditLog.setDetails(jsonDetails);  // 使用转换后的 JSON 字符串
            auditLog.setTimestamp(LocalDateTime.now());
            
            // 6. 插入数据库
            auditLogMapper.insert(auditLog);
            
        } catch (Exception e) {
            // 日志记录失败不应该影响业务逻辑
            // 只打印错误，不抛出异常
            System.err.println("记录操作日志失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 将 details 字符串转换为有效的 JSON 格式
     * 
     * @param details 原始 details 字符串（可能是普通字符串或已经是 JSON）
     * @return JSON 格式的字符串，如果 details 为 null 则返回 null
     */
    private String convertToJson(String details) {
        // 如果 details 为 null 或空，返回 null（数据库允许 NULL）
        if (details == null || details.trim().isEmpty()) {
            return null;
        }
        
        // 如果已经是有效的 JSON 格式（以 { 开头），直接返回
        String trimmed = details.trim();
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            try {
                // 验证是否是有效的 JSON
                objectMapper.readTree(trimmed);
                return trimmed;
            } catch (Exception e) {
                // 不是有效的 JSON，继续处理
            }
        }
        
        // 如果不是 JSON 格式，尝试解析为键值对并转换为 JSON
        // 例如："email:xxx, organization:yyy" -> {"email":"xxx","organization":"yyy"}
        try {
            Map<String, String> map = new HashMap<>();
            
            // 按逗号分割
            String[] pairs = details.split(",");
            for (String pair : pairs) {
                pair = pair.trim();
                if (pair.isEmpty()) {
                    continue;
                }
                
                // 按冒号分割键值对
                int colonIndex = pair.indexOf(':');
                if (colonIndex > 0 && colonIndex < pair.length() - 1) {
                    String key = pair.substring(0, colonIndex).trim();
                    String value = pair.substring(colonIndex + 1).trim();
                    // 去掉可能的引号
                    if (value.startsWith("'") && value.endsWith("'")) {
                        value = value.substring(1, value.length() - 1);
                    } else if (value.startsWith("\"") && value.endsWith("\"")) {
                        value = value.substring(1, value.length() - 1);
                    }
                    map.put(key, value);
                } else {
                    // 如果没有冒号，作为单个值
                    map.put("message", pair);
                }
            }
            
            // 转换为 JSON 字符串
            return objectMapper.writeValueAsString(map);
            
        } catch (Exception e) {
            // 如果解析失败，将整个字符串作为 JSON 对象的值
            try {
                Map<String, String> map = new HashMap<>();
                map.put("details", details);
                return objectMapper.writeValueAsString(map);
            } catch (Exception e2) {
                // 如果还是失败，返回 null（让数据库处理）
                System.err.println("无法将 details 转换为 JSON: " + details);
                return null;
            }
        }
    }

    public PageResult<AuditLog> queryAuditLog(AuditLogQueryRequest request) {
        List<AuditLog> list = auditLogMapper.selectByCondition(request);
        Long total = auditLogMapper.countByCondition(request);
        return new PageResult<>(list, total, request.getPage(), request.getPageSize(), total / request.getPageSize(), total);
    }
}