package org.example.ainust.service;

import org.example.ainust.entity.Project;
import org.example.ainust.entity.ProjectWeeklyReport;
import org.example.ainust.mapper.ProjectMapper;
import org.example.ainust.mapper.ProjectWeeklyReportMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * 项目周报服务类
 */
@Service
public class ProjectWeeklyReportService {
    
    @Autowired
    private ProjectWeeklyReportMapper projectWeeklyReportMapper;
    
    @Autowired
    private ProjectMapper projectMapper;
    
    /**
     * 根据项目ID查询周报列表
     * @param projectId 项目ID
     * @return 周报列表
     */
    public List<ProjectWeeklyReport> getReportsByProjectId(String projectId) {
        if (projectId == null || projectId.trim().isEmpty()) {
            throw new IllegalArgumentException("项目ID不能为空");
        }
        return projectWeeklyReportMapper.selectByProjectId(projectId);
    }
    
    /**
     * 根据项目ID和周次查询周报
     * @param projectId 项目ID
     * @param week 周次（YYYY-WW格式）
     * @return 周报对象
     */
    public ProjectWeeklyReport getReportByProjectIdAndWeek(String projectId, String week) {
        if (projectId == null || projectId.trim().isEmpty()) {
            throw new IllegalArgumentException("项目ID不能为空");
        }
        if (week == null || week.trim().isEmpty()) {
            throw new IllegalArgumentException("周次不能为空");
        }
        return projectWeeklyReportMapper.selectByProjectIdAndWeek(projectId, week);
    }
    
    /**
     * 根据ID查询周报
     * @param id 周报ID
     * @return 周报对象
     */
    public ProjectWeeklyReport getReportById(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("周报ID不能为空");
        }
        ProjectWeeklyReport report = projectWeeklyReportMapper.selectById(id);
        if (report == null) {
            throw new RuntimeException("周报不存在: " + id);
        }
        return report;
    }
    
    /**
     * 创建周报
     * @param report 周报对象
     * @param createdBy 创建者ID
     * @return 创建的周报对象
     */
    public ProjectWeeklyReport createReport(ProjectWeeklyReport report, String createdBy) {
        // 1. 参数验证
        if (report == null) {
            throw new IllegalArgumentException("周报对象不能为空");
        }
        if (report.getProjectId() == null || report.getProjectId().trim().isEmpty()) {
            throw new IllegalArgumentException("项目ID不能为空");
        }
        if (report.getWeek() == null || report.getWeek().trim().isEmpty()) {
            throw new IllegalArgumentException("周次不能为空");
        }
        if (report.getProgress() == null || report.getProgress().trim().isEmpty()) {
            throw new IllegalArgumentException("本周进展不能为空");
        }
        if (report.getResults() == null || report.getResults().trim().isEmpty()) {
            throw new IllegalArgumentException("本周成果不能为空");
        }
        if (report.getNextWeekPlan() == null || report.getNextWeekPlan().trim().isEmpty()) {
            throw new IllegalArgumentException("下周计划不能为空");
        }
        if (createdBy == null || createdBy.trim().isEmpty()) {
            throw new IllegalArgumentException("创建者ID不能为空");
        }
        
        // 2. 验证项目是否存在
        Project project = projectMapper.selectById(report.getProjectId());
        if (project == null) {
            throw new RuntimeException("项目不存在: " + report.getProjectId());
        }
        
        // 3. 检查该周次是否已有周报（根据项目ID和周次）
        if (projectWeeklyReportMapper.existsByProjectIdAndWeek(report.getProjectId(), report.getWeek())) {
            throw new RuntimeException("该项目在该周次已存在周报: " + report.getWeek());
        }
        
        // 4. 填充冗余字段和生成ID
        String reportId = UUID.randomUUID().toString();
        report.setId(reportId);
        report.setProjectName(project.getName());
        report.setCreatedBy(createdBy);
        
        // 5. 插入周报
        int result = projectWeeklyReportMapper.insert(report);
        if (result != 1) {
            throw new RuntimeException("创建周报失败");
        }
        
        // 6. 返回创建的周报
        return getReportById(reportId);
    }
    
    /**
     * 更新周报
     * @param report 周报对象（必须包含 id）
     * @return 是否更新成功
     */
    public boolean updateReport(ProjectWeeklyReport report) {
        // 1. 参数验证
        if (report == null) {
            throw new IllegalArgumentException("周报对象不能为空");
        }
        if (report.getId() == null || report.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("周报ID不能为空");
        }
        
        // 2. 检查周报是否存在
        ProjectWeeklyReport existingReport = projectWeeklyReportMapper.selectById(report.getId());
        if (existingReport == null) {
            throw new RuntimeException("周报不存在: " + report.getId());
        }
        
        // 3. 如果周次改变，检查新周次是否已有周报（排除当前周报）
        if (report.getWeek() != null && !report.getWeek().trim().isEmpty() 
            && !report.getWeek().equals(existingReport.getWeek())) {
            if (projectWeeklyReportMapper.existsByProjectIdAndWeek(existingReport.getProjectId(), report.getWeek())) {
                throw new RuntimeException("该项目在该周次已存在周报: " + report.getWeek());
            }
        }
        
        // 4. 如果项目ID改变，更新项目名称
        if (report.getProjectId() != null && !report.getProjectId().equals(existingReport.getProjectId())) {
            Project project = projectMapper.selectById(report.getProjectId());
            if (project == null) {
                throw new RuntimeException("项目不存在: " + report.getProjectId());
            }
            report.setProjectName(project.getName());
        }
        
        // 5. 更新周报
        int result = projectWeeklyReportMapper.updateById(report);
        return result == 1;
    }
    
    /**
     * 删除周报
     * @param id 周报ID
     * @return 是否删除成功
     */
    public boolean deleteReport(String id) {
        // 1. 参数验证
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("周报ID不能为空");
        }
        
        // 2. 检查周报是否存在
        ProjectWeeklyReport report = projectWeeklyReportMapper.selectById(id);
        if (report == null) {
            throw new RuntimeException("周报不存在: " + id);
        }
        
        // 3. 删除周报
        int result = projectWeeklyReportMapper.deleteById(id);
        return result == 1;
    }
    
    /**
     * 根据项目ID删除所有周报
     * @param projectId 项目ID
     * @return 是否删除成功
     */
    public boolean deleteReportsByProjectId(String projectId) {
        // 1. 参数验证
        if (projectId == null || projectId.trim().isEmpty()) {
            throw new IllegalArgumentException("项目ID不能为空");
        }
        
        // 2. 删除所有周报
        int result = projectWeeklyReportMapper.deleteByProjectId(projectId);
        return result >= 0; // 可能为0（没有周报），也算成功
    }
}
