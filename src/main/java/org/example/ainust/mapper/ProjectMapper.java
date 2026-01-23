package org.example.ainust.mapper;

import org.example.ainust.dto.ProjectQueryRequest;
import org.example.ainust.entity.Project;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProjectMapper {
    
    /**
     * 查询所有项目
     * @return 项目列表
     */
    List<Project> selectAll();
    
    /**
     * 根据ID查询项目
     * @param id 项目ID
     * @return 项目对象
     */
    Project selectById(@Param("id") String id);
    
    /**
     * 根据创建者ID查询项目列表
     * @param createdBy 创建者ID
     * @return 项目列表
     */
    List<Project> selectByCreatedBy(@Param("createdBy") String createdBy);
    
    /**
     * 根据状态查询项目列表
     * @param status 项目状态（active/archived）
     * @return 项目列表
     */
    List<Project> selectByStatus(@Param("status") String status);
    
    /**
     * 插入新项目
     * @param project 项目对象
     * @return 影响行数（1表示插入成功）
     */
    int insert(Project project);
    
    /**
     * 根据ID更新项目信息
     * @param project 项目对象（必须包含 id）
     * @return 影响行数（1表示更新成功，0表示项目不存在）
     */
    int updateById(Project project);
    
    /**
     * 根据ID删除项目
     * @param id 项目ID
     * @return 影响行数（1表示删除成功，0表示项目不存在）
     */
    int deleteById(@Param("id") String id);
    
    /**
     * 检查项目名称是否已存在（用于创建时验证）
     * @param name 项目名称
     * @return 是否存在
     */
    boolean existsByName(@Param("name") String name);
    
    /**
     * 检查项目名称是否已存在（排除指定ID，用于更新时验证）
     * @param name 项目名称
     * @param excludeId 排除的项目ID
     * @return 是否存在
     */
    boolean existsByNameExcludeId(@Param("name") String name, @Param("excludeId") String excludeId);
    List<Project> findBypages(ProjectQueryRequest query);
    Long countByPages(ProjectQueryRequest query);
}
