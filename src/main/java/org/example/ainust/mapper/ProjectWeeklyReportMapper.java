package org.example.ainust.mapper;

import org.example.ainust.entity.ProjectWeeklyReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 项目周报 Mapper 接口
 */
@Mapper
public interface ProjectWeeklyReportMapper {
    
    /**
     * 根据项目ID查询周报列表
     * @param projectId 项目ID
     * @return 周报列表
     */
    List<ProjectWeeklyReport> selectByProjectId(@Param("projectId") String projectId);
    
    /**
     * 根据ID查询周报
     * @param id 周报ID
     * @return 周报对象
     */
    ProjectWeeklyReport selectById(@Param("id") String id);
    
    /**
     * 根据项目ID和周次查询周报
     * @param projectId 项目ID
     * @param week 周次（YYYY-WW格式）
     * @return 周报对象
     */
    ProjectWeeklyReport selectByProjectIdAndWeek(@Param("projectId") String projectId, 
                                                  @Param("week") String week);
    
    /**
     * 插入新周报
     * @param report 周报对象
     * @return 影响行数（1表示插入成功）
     */
    int insert(ProjectWeeklyReport report);
    
    /**
     * 根据ID更新周报信息
     * @param report 周报对象（必须包含 id）
     * @return 影响行数（1表示更新成功，0表示周报不存在）
     */
    int updateById(ProjectWeeklyReport report);
    
    /**
     * 根据ID删除周报
     * @param id 周报ID
     * @return 影响行数（1表示删除成功，0表示周报不存在）
     */
    int deleteById(@Param("id") String id);
    
    /**
     * 根据项目ID删除所有周报
     * @param projectId 项目ID
     * @return 影响行数
     */
    int deleteByProjectId(@Param("projectId") String projectId);
    
    /**
     * 检查项目在指定周次是否已有周报
     * @param projectId 项目ID
     * @param week 周次（YYYY-WW格式）
     * @return 是否存在
     */
    boolean existsByProjectIdAndWeek(@Param("projectId") String projectId, 
                                     @Param("week") String week);
}
