package org.example.ainust.controller;

import org.example.ainust.common.Result;
import org.example.ainust.dto.AuditLogQueryRequest;
import org.example.ainust.dto.PageResult;
import org.example.ainust.entity.AuditLog;
import org.example.ainust.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {
    
    @Autowired
    private AuditLogService auditLogService;
    
    @GetMapping
    public Result<PageResult<AuditLog>> queryLogs(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String resource,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime
    ) {
        try {
            // 1. 创建查询请求对象
            AuditLogQueryRequest request = new AuditLogQueryRequest();
            request.setPage(page);
            request.setPageSize(pageSize);
            request.setUserId(userId);
            request.setAction(action);
            request.setResource(resource);
            
            // 2. 解析时间字符串（如果提供了）
            if (startTime != null && !startTime.isEmpty()) {
                request.setStartTime(java.time.LocalDateTime.parse(startTime));
            }
            if (endTime != null && !endTime.isEmpty()) {
                request.setEndTime(java.time.LocalDateTime.parse(endTime));
            }
            
            // 3. 调用 Service 查询日志
            PageResult<AuditLog> result = auditLogService.queryAuditLog(request);
            
            // 4. 返回成功结果
            return Result.success("查询成功", result);
            
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
}