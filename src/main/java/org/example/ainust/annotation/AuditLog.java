package org.example.ainust.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解
 * 标记在需要记录日志的方法上
 * 
 * 使用示例：
 * @AuditLog(action = "login", resource = "User", resourceId = "#request.email")
 * public Result login(@RequestBody LoginRequest request) { ... }
 */
@Target(ElementType.METHOD)  // 只能用在方法上
@Retention(RetentionPolicy.RUNTIME)  // 运行时保留，AOP 可以读取
public @interface AuditLog {
    /**
     * 操作类型：create, edit, delete, permission_change, login, logout
     * 对应数据库 audit_logs 表的 action 字段（枚举类型）
     */
    String action();
    
    /**
     * 资源类型：Paper, Project, User, Organization, FAQ等
     * 对应数据库 audit_logs 表的 resource 字段
     */
    String resource();
    
    /**
     * 资源ID的表达式（SpEL表达式）
     * 可以从方法参数中提取值
     * 例如：
     * - "#request.email" 从 request 参数中获取 email
     * - "#userId" 从 userId 参数中获取值
     * - "#result.data.userId" 从返回值中获取 userId
     */
    String resourceId() default "";
    
    /**
     * 详细信息的表达式（SpEL表达式，可选）
     * 可以组合多个参数的值
     * 例如：
     * - "#{'email:' + request.email}"
     * - "#{request.name + ' - ' + request.email}"
     */
    String details() default "";
}