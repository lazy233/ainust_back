package org.example.ainust.controller;

import org.example.ainust.annotation.AuditLog;
import org.example.ainust.common.Result;
import org.example.ainust.entity.ActionItem;
import org.example.ainust.service.ProjectActionItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 行动项管理 Controller
 * 统一接口，支持项目和组会的行动项管理
 */
@RestController
@RequestMapping("/api/action-items")
public class ActionItemController {
    
    @Autowired
    private ProjectActionItemService projectActionItemService;
    
    /**
     * 获取行动项列表（通过查询参数筛选）
     * GET /api/action-items?projectId=xxx&meetingId=xxx
     * 
     * @param projectId 项目ID（可选）
     * @param meetingId 组会ID（可选）
     * @return 行动项列表
     */
    @GetMapping
    public Result<List<ActionItem>> getActionItems(
            @RequestParam(required = false) String projectId,
            @RequestParam(required = false) String meetingId) {
        try {
            List<ActionItem> actionItems;
            
            // 如果同时提供了 projectId 和 meetingId，使用条件查询
            if (projectId != null && !projectId.trim().isEmpty() 
                && meetingId != null && !meetingId.trim().isEmpty()) {
                actionItems = projectActionItemService.getActionItemsByConditions(projectId, meetingId);
            }
            // 如果只提供了 projectId
            else if (projectId != null && !projectId.trim().isEmpty()) {
                actionItems = projectActionItemService.getActionItemsByProjectId(projectId);
            }
            // 如果只提供了 meetingId
            else if (meetingId != null && !meetingId.trim().isEmpty()) {
                actionItems = projectActionItemService.getActionItemsByMeetingId(meetingId);
            }
            // 如果都没有提供，返回错误
            else {
                return Result.badRequest("至少需要提供项目ID或组会ID");
            }
            
            return Result.success("查询成功", actionItems);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取单个行动项详情
     * GET /api/action-items/{id}
     * 
     * @param id 行动项ID
     * @return 行动项详情
     */
    @GetMapping("/{id}")
    public Result<ActionItem> getActionItem(@PathVariable String id) {
        try {
            ActionItem actionItem = projectActionItemService.getActionItemById(id);
            return Result.success("查询成功", actionItem);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建行动项
     * POST /api/action-items
     * 从项目页面创建：提供 projectId，meetingId 可选
     * 从组会页面创建：提供 meetingId，projectId 可选
     * 可同时关联项目和组会
     * 
     * @param actionItem 行动项对象
     * @param createdBy 创建者ID（从请求头获取，TODO: 实际应从安全上下文获取）
     * @return 创建的行动项
     */
    @PostMapping
    @AuditLog(
        action = "create",
        resource = "ActionItem",
        resourceId = "#result != null && #result.data != null ? #result.data.id : ''",
        details = "'{\"projectId\":\"' + (#actionItem.projectId != null ? #actionItem.projectId : '') + '\",\"meetingId\":\"' + (#actionItem.meetingId != null ? #actionItem.meetingId : '') + '\",\"title\":\"' + (#actionItem.title != null ? #actionItem.title : '') + '\"}'"
    )
    public Result<ActionItem> createActionItem(
            @RequestBody ActionItem actionItem,
            @RequestHeader(value = "X-User-Id", required = false) String createdBy) {
        try {
            // 参数验证
            if (actionItem == null) {
                return Result.badRequest("行动项信息不能为空");
            }
            
            // TODO: 从安全上下文获取当前用户ID，这里暂时从请求头获取
            if (createdBy == null || createdBy.trim().isEmpty()) {
                return Result.badRequest("创建者ID不能为空，请提供 X-User-Id 请求头");
            }
            
            ActionItem createdActionItem = projectActionItemService.createActionItem(actionItem, createdBy);
            return Result.success("创建成功", createdActionItem);
            
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新行动项
     * PUT /api/action-items/{id}
     * 
     * @param id 行动项ID
     * @param actionItem 行动项对象（包含要更新的字段）
     * @return 更新结果
     */
    @PutMapping("/{id}")
    @AuditLog(
        action = "edit",
        resource = "ActionItem",
        resourceId = "#id",
        details = "'{\"projectId\":\"' + (#actionItem.projectId != null ? #actionItem.projectId : '') + '\",\"meetingId\":\"' + (#actionItem.meetingId != null ? #actionItem.meetingId : '') + '\",\"title\":\"' + (#actionItem.title != null ? #actionItem.title : '') + '\"}'"
    )
    public Result<ActionItem> updateActionItem(
            @PathVariable String id,
            @RequestBody ActionItem actionItem) {
        try {
            // 参数验证
            if (actionItem == null) {
                return Result.badRequest("行动项信息不能为空");
            }
            
            // 确保ID一致
            actionItem.setId(id);
            
            // 调用 Service 更新行动项
            boolean success = projectActionItemService.updateActionItem(actionItem);
            
            // 判断更新结果
            if (success) {
                // 返回更新后的行动项信息
                ActionItem updated = projectActionItemService.getActionItemById(id);
                return Result.success("更新成功", updated);
            } else {
                return Result.serverError("更新失败");
            }
            
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除行动项
     * DELETE /api/action-items/{id}
     * 
     * @param id 行动项ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @AuditLog(
        action = "delete",
        resource = "ActionItem",
        resourceId = "#id",
        details = "'{\"id\":\"' + #id + '\"}'"
    )
    public Result<Void> deleteActionItem(@PathVariable String id) {
        try {
            // 调用 Service 删除行动项
            boolean success = projectActionItemService.deleteActionItem(id);
            
            // 判断删除结果
            if (success) {
                return Result.success("删除成功", null);
            } else {
                return Result.badRequest("行动项不存在或删除失败");
            }
            
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("删除失败：" + e.getMessage());
        }
    }
}
