package org.example.ainust.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.example.ainust.annotation.AuditLog;
import org.example.ainust.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.example.ainust.service.AuditLogService;
import org.springframework.stereotype.Component;
import java.lang.reflect.Method;

/**
 * 操作日志切面
 * 自动拦截带有 @AuditLog 注解的方法并记录日志
 */
@Aspect  // 标识为切面类
@Component  // 让 Spring 管理这个 Bean
@Order(1)  // 执行顺序，数字越小越先执行
public class AuditLogAspect {
    
    @Autowired
    private AuditLogService auditLogService;
    
    // SpEL 表达式解析器（用于解析注解中的表达式）
    private ExpressionParser parser = new SpelExpressionParser();
    
    /**
     * 定义切点：拦截所有带有 @AuditLog 注解的方法
     * 
     * @Pointcut：定义切点表达式
     * "@annotation(...)"：匹配带有指定注解的方法
     */
    @Pointcut("@annotation(org.example.ainust.annotation.AuditLog)")
    public void auditLogPointcut() {
        // 方法体为空，只是定义切点
    }
    
    /**
     * 方法执行前保存用户信息（用于 logout 等场景）
     * 在执行方法前，如果 SecurityContext 中有用户信息，先保存到 ThreadLocal
     * 这样即使方法中清除了 SecurityContext，@AfterReturning 中也能获取用户信息
     */
    @Before("auditLogPointcut()")
    public void doBefore(JoinPoint joinPoint) {
        try {
            // 获取方法签名和注解
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            AuditLog auditLogAnnotation = method.getAnnotation(AuditLog.class);
            
            if (auditLogAnnotation == null) {
                return;
            }
            
            // 如果是 logout 操作，在执行方法前先保存用户信息
            if ("logout".equals(auditLogAnnotation.action())) {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (authentication != null && authentication.isAuthenticated()) {
                    Object principal = authentication.getPrincipal();
                    if (principal instanceof UserDetails) {
                        UserDetails userDetails = (UserDetails) principal;
                        String email = userDetails.getUsername();
                        // 保存到 AuditLogService 的 ThreadLocal
                        AuditLogService.setSavedUserEmail(email);
                    }
                }
            }
        } catch (Exception e) {
            // 保存失败不影响业务逻辑，只打印错误
            System.err.println("保存用户信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 方法执行成功后记录日志
     * 
     * @param joinPoint 连接点（被拦截的方法）
     * @param result 方法返回值
     * 
     * @AfterReturning：方法成功返回后执行
     * pointcut：指定切点
     * returning：指定返回值参数的名称
     */
    @AfterReturning(pointcut = "auditLogPointcut()", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, Object result) {
        try {
            // 1. 获取方法签名
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            
            // 2. 获取方法上的 @AuditLog 注解
            AuditLog auditLogAnnotation = method.getAnnotation(AuditLog.class);
            
            if (auditLogAnnotation == null) {
                return;  // 如果没有注解，直接返回
            }

            // 3. 获取注解参数
            String action = auditLogAnnotation.action();
            String resource = auditLogAnnotation.resource();
            String resourceIdExpression = auditLogAnnotation.resourceId();
            String detailsExpression = auditLogAnnotation.details();
            
            // 4. 创建 SpEL 表达式上下文
            // 用于存储方法参数和返回值，供表达式使用
            EvaluationContext context = new StandardEvaluationContext();
            
            // 5. 设置方法参数到上下文
            // 这样 SpEL 表达式就可以通过参数名访问参数值
            String[] paramNames = signature.getParameterNames();
            Object[] args = joinPoint.getArgs();
            
            // 将参数设置到上下文中
            for (int i = 0; i < paramNames.length; i++) {
                String paramName = paramNames[i];
                Object argValue = args[i];
                // 设置变量，SpEL 表达式可以通过 #参数名 访问
                if (argValue != null) {
                    context.setVariable(paramName, argValue);
                }
            }
            
            // 6. 设置返回值到上下文
            // 这样 SpEL 表达式就可以通过 #result 访问返回值
            context.setVariable("result", result);
            
            // 7. 解析 resourceId（SpEL 表达式）
            String resourceId = "";
            if (!resourceIdExpression.isEmpty()) {
                try {
                    // 解析表达式，例如 "#request.email"
                    // SpEL 中 # 表示访问变量，所以保留 #
                    Expression expression = parser.parseExpression(resourceIdExpression);
                    Object value = expression.getValue(context);
                    resourceId = value != null ? value.toString() : "";
                } catch (Exception e) {
                    // 如果解析失败，尝试从返回值中获取
                    System.err.println("解析 resourceId 表达式失败: " + resourceIdExpression);
                    System.err.println("可用参数名: " + java.util.Arrays.toString(paramNames));
                    System.err.println("错误: " + e.getMessage());
                    resourceId = extractResourceIdFromResult(result);
                }
            } else {
                // 如果没有指定 resourceId，尝试从返回值中获取
                resourceId = extractResourceIdFromResult(result);
            }
            
            // 8. 解析 details（SpEL 表达式）
            String details = null;
            if (!detailsExpression.isEmpty()) {
                try {
                    // 直接解析表达式，例如 "'email:' + #request.email"
                    // SpEL 中 # 表示访问变量
                    Expression expression = parser.parseExpression(detailsExpression);
                    Object value = expression.getValue(context);
                    details = value != null ? value.toString() : null;
                } catch (Exception e) {
                    // 如果解析失败，记录错误但不影响业务
                    System.err.println("解析 details 表达式失败: " + detailsExpression);
                    System.err.println("可用参数名: " + java.util.Arrays.toString(paramNames));
                    System.err.println("错误: " + e.getMessage());
                    details = null;
                }
            }
            
            // 9. 调用 AuditLogService 记录日志
            // 对于 logout 操作，如果 SecurityContext 已被清除，使用保存的用户信息
            auditLogService.log(action, resource, resourceId, details);
            
            // 10. 清理 ThreadLocal（避免内存泄漏）
            // 对于 logout 操作，清除保存的用户信息
            if ("logout".equals(action)) {
                AuditLogService.clearSavedUserEmail();
            }
            
        } catch (Exception e) {
            // 日志记录失败不应该影响业务逻辑
            System.err.println("记录操作日志失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 确保 ThreadLocal 被清理（避免内存泄漏）
            // 注意：由于 action 变量在 try 块中定义，这里不能访问
            // 但我们在 try 块中已经清理了，所以这里只作为保险措施
            AuditLogService.clearSavedUserEmail();
        }
    }
    
    /**
     * 从返回值中提取 resourceId
     * 尝试从返回值对象中获取 id 或 userId 字段
     */
    private String extractResourceIdFromResult(Object result) {
        if (result == null) {
            return "";
        }
        
        try {
            // 如果返回值是 Result 类型，尝试从 data 中获取
            if (result instanceof org.example.ainust.common.Result) {
                org.example.ainust.common.Result<?> resultObj = 
                    (org.example.ainust.common.Result<?>) result;
                Object data = resultObj.getData();
                
                if (data != null) {
                    // 尝试从 data 对象中获取 id 或 userId
                    return extractIdFromObject(data);
                }
            } else {
                // 直接尝试从返回值对象中获取 id
                return extractIdFromObject(result);
            }
        } catch (Exception e) {
            // 忽略异常
        }
        
        return "";
    }
    
    /**
     * 从对象中提取 id 或 userId
     */
    private String extractIdFromObject(Object obj) {
        try {
            // 尝试获取 getId() 方法
            Method getIdMethod = obj.getClass().getMethod("getId");
            Object id = getIdMethod.invoke(obj);
            if (id != null) {
                return id.toString();
            }
        } catch (Exception e) {
            // 如果 getId() 不存在，尝试 getUserId()
            try {
                Method getUserIdMethod = obj.getClass().getMethod("getUserId");
                Object userId = getUserIdMethod.invoke(obj);
                if (userId != null) {
                    return userId.toString();
                }
            } catch (Exception e2) {
                // 忽略
            }
        }
        return "";
    }
}