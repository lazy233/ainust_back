package org.example.ainust.controller;

import org.example.ainust.annotation.AuditLog;
import org.example.ainust.common.Result;
import org.example.ainust.dto.PageResult;
import org.example.ainust.dto.ProjectCreateDTO;
import org.example.ainust.dto.ProjectQueryRequest;
import org.example.ainust.dto.ProjectResponseDTO;
import org.example.ainust.entity.Project;
import org.example.ainust.entity.ProjectWeeklyReport;
import org.example.ainust.service.ProjectService;
import org.example.ainust.service.ProjectWeeklyReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目管理 Controller
 */
@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    
    @Autowired
    private ProjectService projectService;
    
    @Autowired
    private ProjectWeeklyReportService projectWeeklyReportService;
    
    /**
     * 分页查询项目列表
     * GET /api/projects?page=1&pageSize=10&status=active&createdBy=xxx&name=xxx
     * 
     * @param queryRequest 查询请求参数
     * @return 分页结果
     */
    @GetMapping
    public Result<PageResult<Project>> queryProjects(ProjectQueryRequest queryRequest) {
        try {
            // 设置默认值
            if (queryRequest == null) {
                queryRequest = new ProjectQueryRequest();
            }
            if (queryRequest.getPage() == null || queryRequest.getPage() < 1) {
                queryRequest.setPage(1);
            }
            if (queryRequest.getPageSize() == null || queryRequest.getPageSize() < 1) {
                queryRequest.setPageSize(10);
            }
            
            PageResult<Project> result = projectService.queryProjects(queryRequest);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据ID查询项目详情（包含成员和方向信息）
     * GET /api/projects/{id}
     * 
     * @param id 项目ID
     * @return 项目详情
     */
    @GetMapping("/{id}")
    public Result<ProjectResponseDTO> getProjectDetail(@PathVariable String id) {
        try {
            ProjectResponseDTO project = projectService.getProjectDetailById(id);
            return Result.success("查询成功", project);
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据创建者ID查询项目列表
     * GET /api/projects/created-by/{createdBy}
     * 
     * @param createdBy 创建者ID
     * @return 项目列表
     */
    @GetMapping("/created-by/{createdBy}")
    public Result<List<Project>> getProjectsByCreatedBy(@PathVariable String createdBy) {
        try {
            List<Project> projects = projectService.getProjectsByCreatedBy(createdBy);
            return Result.success("查询成功", projects);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据状态查询项目列表
     * GET /api/projects/status/{status}
     * 
     * @param status 项目状态（active/archived）
     * @return 项目列表
     */
    @GetMapping("/status/{status}")
    public Result<List<Project>> getProjectsByStatus(@PathVariable String status) {
        try {
            List<Project> projects = projectService.getProjectsByStatus(status);
            return Result.success("查询成功", projects);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建新项目
     * POST /api/projects
     * 
     * @param createDTO 创建项目请求DTO
     * @param createdBy 创建者ID（从请求头或参数中获取，TODO: 实际应从安全上下文获取）
     * @return 创建的项目详情
     */
    @PostMapping
    @AuditLog(
        action = "create",
        resource = "Project",
        resourceId = "#result != null && #result.data != null ? #result.data.id : ''",
        details = "'{\"name\":\"' + #createDTO.name + '\",\"description\":\"' + (#createDTO.description != null ? #createDTO.description : '') + '\",\"status\":\"' + (#createDTO.status != null ? #createDTO.status : 'active') + '\"}'"
    )
    public Result<ProjectResponseDTO> createProject(
            @RequestBody ProjectCreateDTO createDTO,
            @RequestHeader(value = "X-User-Id", required = false) String createdBy) {
        try {
            // 参数验证
            if (createDTO == null) {
                return Result.badRequest("创建项目请求不能为空");
            }
            
            // TODO: 从安全上下文获取当前用户ID，这里暂时从请求头获取
            if (createdBy == null || createdBy.trim().isEmpty()) {
                // 如果请求头没有，可以尝试从其他地方获取，或者返回错误
                return Result.badRequest("创建者ID不能为空，请提供 X-User-Id 请求头");
            }
            
            ProjectResponseDTO project = projectService.createProject(createDTO, createdBy);
            return Result.success("创建成功", project);
            
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新项目信息
     * PUT /api/projects/{id}
     * 
     * @param id 项目ID（路径参数）
     * @param project 项目对象（包含要更新的字段）
     * @return 更新结果
     */
    @PutMapping("/{id}")
    @AuditLog(
        action = "edit",
        resource = "Project",
        resourceId = "#id",
        details = "'{\"name\":\"' + (#project.name != null ? #project.name : '') + '\",\"description\":\"' + (#project.description != null ? #project.description : '') + '\",\"status\":\"' + (#project.status != null ? #project.status : '') + '\"}'"
    )
    public Result<ProjectResponseDTO> updateProject(
            @PathVariable String id,
            @RequestBody Project project) {
        try {
            // 参数验证
            if (project == null) {
                return Result.badRequest("项目信息不能为空");
            }
            // 确保路径参数中的 id 与请求体中的 id 一致
            project.setId(id);
            
            // 调用 Service 更新项目
            boolean success = projectService.updateProject(project);
            
            // 判断更新结果
            if (success) {
                // 返回更新后的项目详情
                ProjectResponseDTO updated = projectService.getProjectDetailById(id);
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
     * 删除项目
     * DELETE /api/projects/{id}
     * 
     * @param id 项目ID（路径参数）
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @AuditLog(
        action = "delete",
        resource = "Project",
        resourceId = "#id",
        details = "'{\"id\":\"' + #id + '\"}'"
    )
    public Result<Void> deleteProject(@PathVariable String id) {
        try {
            // 调用 Service 删除项目
            boolean success = projectService.deleteProject(id);
            
            // 判断删除结果
            if (success) {
                return Result.success("删除成功", null);
            } else {
                return Result.badRequest("项目不存在或删除失败");
            }
            
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            // 捕获外键约束异常，返回友好的错误信息
            String errorMessage = e.getMessage();
            if (errorMessage != null && errorMessage.contains("foreign key constraint")) {
                return Result.badRequest("无法删除该项目：该项目下有关联数据，请先清理关联数据后再删除");
            }
            return Result.badRequest("删除失败：数据完整性约束冲突");
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("删除失败：" + e.getMessage());
        }
    }
    
    // ==================== 项目周报相关接口 ====================
    
    /**
     * 获取项目的周报列表
     * GET /api/projects/{projectId}/weekly-reports
     * 
     * @param projectId 项目ID
     * @return 周报列表
     */
    @GetMapping("/{projectId}/weekly-reports")
    public Result<List<ProjectWeeklyReport>> getWeeklyReports(@PathVariable String projectId) {
        try {
            List<ProjectWeeklyReport> reports = projectWeeklyReportService.getReportsByProjectId(projectId);
            return Result.success("查询成功", reports);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取单个周报详情
     * GET /api/projects/{projectId}/weekly-reports/{reportId}
     * 
     * @param projectId 项目ID
     * @param reportId 周报ID
     * @return 周报详情
     */
    @GetMapping("/{projectId}/weekly-reports/{reportId}")
    public Result<ProjectWeeklyReport> getWeeklyReport(
            @PathVariable String projectId,
            @PathVariable String reportId) {
        try {
            ProjectWeeklyReport report = projectWeeklyReportService.getReportById(reportId);
            // 验证周报是否属于该项目
            if (!report.getProjectId().equals(projectId)) {
                return Result.badRequest("周报不属于该项目");
            }
            return Result.success("查询成功", report);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建项目周报
     * POST /api/projects/{projectId}/weekly-reports
     * 
     * @param projectId 项目ID
     * @param report 周报对象
     * @param createdBy 创建者ID（从请求头获取，TODO: 实际应从安全上下文获取）
     * @return 创建的周报
     */
    @PostMapping("/{projectId}/weekly-reports")
    @AuditLog(
        action = "create",
        resource = "ProjectWeeklyReport",
        resourceId = "#result != null && #result.data != null ? #result.data.id : ''",
        details = "'{\"projectId\":\"' + #projectId + '\",\"week\":\"' + (#report.week != null ? #report.week : '') + '\"}'"
    )
    public Result<ProjectWeeklyReport> createWeeklyReport(
            @PathVariable String projectId,
            @RequestBody ProjectWeeklyReport report,
            @RequestHeader(value = "X-User-Id", required = false) String createdBy) {
        try {
            // 参数验证
            if (report == null) {
                return Result.badRequest("周报信息不能为空");
            }
            
            // 确保项目ID一致
            report.setProjectId(projectId);
            
            // TODO: 从安全上下文获取当前用户ID，这里暂时从请求头获取
            if (createdBy == null || createdBy.trim().isEmpty()) {
                return Result.badRequest("创建者ID不能为空，请提供 X-User-Id 请求头");
            }
            System.out.println("开始创建");
            ProjectWeeklyReport createdReport = projectWeeklyReportService.createReport(report, createdBy);
            return Result.success("创建成功", createdReport);
            
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新项目周报
     * PUT /api/projects/{projectId}/weekly-reports/{reportId}
     * 
     * @param projectId 项目ID
     * @param reportId 周报ID
     * @param report 周报对象（包含要更新的字段）
     * @return 更新结果
     */
    @PutMapping("/{projectId}/weekly-reports/{reportId}")
    @AuditLog(
        action = "edit",
        resource = "ProjectWeeklyReport",
        resourceId = "#reportId",
        details = "'{\"projectId\":\"' + #projectId + '\",\"week\":\"' + (#report.week != null ? #report.week : '') + '\"}'"
    )
    public Result<ProjectWeeklyReport> updateWeeklyReport(
            @PathVariable String projectId,
            @PathVariable String reportId,
            @RequestBody ProjectWeeklyReport report) {
        try {
            // 参数验证
            if (report == null) {
                return Result.badRequest("周报信息不能为空");
            }
            
            // 确保ID一致
            report.setId(reportId);
            report.setProjectId(projectId);
            
            // 调用 Service 更新周报
            boolean success = projectWeeklyReportService.updateReport(report);
            
            // 判断更新结果
            if (success) {
                // 返回更新后的周报信息
                ProjectWeeklyReport updated = projectWeeklyReportService.getReportById(reportId);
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
    
}
