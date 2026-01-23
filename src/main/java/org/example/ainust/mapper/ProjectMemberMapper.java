package org.example.ainust.mapper;

import org.example.ainust.entity.ProjectMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProjectMemberMapper {
    
    /**
     * 根据项目ID查询项目成员列表
     * @param projectId 项目ID
     * @return 项目成员列表
     */
    List<ProjectMember> selectByProjectId(@Param("projectId") String projectId);
    
    /**
     * 根据用户ID查询项目成员列表
     * @param userId 用户ID
     * @return 项目成员列表
     */
    List<ProjectMember> selectByUserId(@Param("userId") String userId);
    
    /**
     * 根据项目ID和用户ID查询项目成员
     * @param projectId 项目ID
     * @param userId 用户ID
     * @return 项目成员对象
     */
    ProjectMember selectByProjectIdAndUserId(@Param("projectId") String projectId, 
                                              @Param("userId") String userId);
    
    /**
     * 根据ID查询项目成员
     * @param id 项目成员ID
     * @return 项目成员对象
     */
    ProjectMember selectById(@Param("id") String id);
    
    /**
     * 插入新项目成员
     * @param projectMember 项目成员对象
     * @return 影响行数（1表示插入成功）
     */
    int insert(ProjectMember projectMember);
    
    /**
     * 根据ID更新项目成员信息
     * @param projectMember 项目成员对象（必须包含 id）
     * @return 影响行数（1表示更新成功，0表示项目成员不存在）
     */
    int updateById(ProjectMember projectMember);
    
    /**
     * 根据ID删除项目成员
     * @param id 项目成员ID
     * @return 影响行数（1表示删除成功，0表示项目成员不存在）
     */
    int deleteById(@Param("id") String id);
    
    /**
     * 根据项目ID删除所有项目成员
     * @param projectId 项目ID
     * @return 影响行数
     */
    int deleteByProjectId(@Param("projectId") String projectId);
    
    /**
     * 根据项目ID和用户ID删除项目成员
     * @param projectId 项目ID
     * @param userId 用户ID
     * @return 影响行数（1表示删除成功，0表示项目成员不存在）
     */
    int deleteByProjectIdAndUserId(@Param("projectId") String projectId, 
                                    @Param("userId") String userId);
    
    /**
     * 检查项目成员是否已存在（根据项目ID和用户ID）
     * @param projectId 项目ID
     * @param userId 用户ID
     * @return 是否存在
     */
    boolean existsByProjectIdAndUserId(@Param("projectId") String projectId, 
                                        @Param("userId") String userId);

    

                                    }
