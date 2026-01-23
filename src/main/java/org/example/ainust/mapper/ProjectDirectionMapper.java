package org.example.ainust.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 项目研究方向关联 Mapper 接口
 */
@Mapper
public interface ProjectDirectionMapper {
    
    /**
     * 插入项目研究方向关联
     * @param id 关联ID
     * @param projectId 项目ID
     * @param directionId 研究方向ID
     * @return 影响行数（1表示插入成功）
     */
    int insert(@Param("id") String id, 
               @Param("projectId") String projectId, 
               @Param("directionId") String directionId);
    
    /**
     * 根据项目ID删除所有研究方向关联
     * @param projectId 项目ID
     * @return 影响行数
     */
    int deleteByProjectId(@Param("projectId") String projectId);
    
    /**
     * 根据项目ID和研究方向ID删除关联
     * @param projectId 项目ID
     * @param directionId 研究方向ID
     * @return 影响行数（1表示删除成功，0表示关联不存在）
     */
    int deleteByProjectIdAndDirectionId(@Param("projectId") String projectId, 
                                         @Param("directionId") String directionId);
}
