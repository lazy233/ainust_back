package org.example.ainust.controller;

import java.util.List;

import org.example.ainust.annotation.AuditLog;
import org.example.ainust.common.Result;
import org.example.ainust.entity.Organization;
import org.example.ainust.service.OrganizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class OrganizationController {
    @Autowired
    private OrganizationService organizationService;

    @GetMapping("/organizations")
    public Result<List<Organization>> getOrganizations() {
        try {
            List<Organization> organizations = organizationService.getOrganizations();
            return Result.success("查询成功", organizations);
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/organizations/{id}")
    public Result<Organization> getOrganizationById(@PathVariable String id) {
        try {
            Organization organization = organizationService.getOrganizationById(id);
            if (organization == null) {
                return Result.badRequest("组织不存在");
            }
            return Result.success("查询成功", organization);
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建新组织
     * POST /api/organizations
     * 
     * @param organization 组织对象（必须包含 id 和 name）
     * @return 创建结果
     */
    @PostMapping("/organizations")
    @AuditLog(
        action = "create",
        resource = "Organization",
        resourceId = "#organization.id",
        details = "'{\"name\":\"' + #organization.name + '\",\"description\":\"' + (#organization.description != null ? #organization.description : '') + '\"}'"
    )
    public Result<Organization> createOrganization(@RequestBody Organization organization) {
        try {
            // 1. 参数验证
            if (organization == null) {
                return Result.badRequest("组织信息不能为空");
            }
            if (organization.getId() == null || organization.getId().trim().isEmpty()) {
                return Result.badRequest("组织ID不能为空");
            }
            if (organization.getName() == null || organization.getName().trim().isEmpty()) {
                return Result.badRequest("组织名称不能为空");
            }
            
            // 2. 调用 Service 创建组织
            boolean success = organizationService.createOrganization(organization);
            
            // 3. 判断创建结果
            if (success) {
                // 返回创建的组织信息
                Organization created = organizationService.getOrganizationById(organization.getId());
                return Result.success("创建成功", created);
            } else {
                return Result.serverError("创建失败");
            }
            
        } catch (RuntimeException e) {
            // 捕获业务异常（如名称重复）
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新组织信息
     * PUT /api/organizations/{id}
     * 
     * @param id 组织ID（路径参数）
     * @param organization 组织对象（包含要更新的字段）
     * @return 更新结果
     */
    @PutMapping("/organizations/{id}")
    @AuditLog(
        action = "update",
        resource = "Organization",
        resourceId = "#id",
        details = "'{\"name\":\"' + (#organization.name != null ? #organization.name : '') + '\",\"description\":\"' + (#organization.description != null ? #organization.description : '') + '\"}'"
    )
    public Result<Organization> updateOrganization(
            @PathVariable String id,
            @RequestBody Organization organization) {
        try {
            // 1. 参数验证
            if (organization == null) {
                return Result.badRequest("组织信息不能为空");
            }
            // 确保路径参数中的 id 与请求体中的 id 一致
            organization.setId(id);
            
            // 2. 检查组织是否存在
            Organization existing = organizationService.getOrganizationById(id);
            if (existing == null) {
                return Result.badRequest("组织不存在");
            }
            
            // 3. 调用 Service 更新组织
            boolean success = organizationService.updateOrganization(organization);
            
            // 4. 判断更新结果
            if (success) {
                // 返回更新后的组织信息
                Organization updated = organizationService.getOrganizationById(id);
                return Result.success("更新成功", updated);
            } else {
                return Result.serverError("更新失败");
            }
            
        } catch (RuntimeException e) {
            // 捕获业务异常（如名称重复）
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除组织
     * DELETE /api/organizations/{id}
     * 
     * @param id 组织ID（路径参数）
     * @return 删除结果
     */
    @DeleteMapping("/organizations/{id}")
    @AuditLog(
        action = "delete",
        resource = "Organization",
        resourceId = "#id",
        details = "'{\"id\":\"' + #id + '\"}'"
    )
    public Result<Void> deleteOrganization(@PathVariable String id) {
        try {
            // 1. 调用 Service 删除组织
            boolean success = organizationService.deleteOrganization(id);
            
            // 2. 判断删除结果
            if (success) {
                return Result.success("删除成功", null);
            } else {
                return Result.badRequest("组织不存在或删除失败");
            }
            
        } catch (DataIntegrityViolationException e) {
            // 捕获外键约束异常，返回友好的错误信息
            String errorMessage = e.getMessage();
            if (errorMessage != null && errorMessage.contains("foreign key constraint")) {
                return Result.badRequest("无法删除该组织：该组织下有关联数据（如用户、项目等），请先清理关联数据后再删除");
            }
            return Result.badRequest("删除失败：数据完整性约束冲突");
            
        } catch (Exception e) {
            return Result.serverError("删除失败：" + e.getMessage());
        }
    }
}
