package org.example.ainust.mapper;

import org.example.ainust.entity.ActionItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ActionItemMapper {
    
    /**
     * 根据项目ID查询行动项列表
     * @param projectId 项目ID
     * @return 行动项列表
     */
    List<ActionItem> selectByProjectId(@Param("projectId") String projectId);
    
    /**
     * 根据组会ID查询行动项列表
     * @param meetingId 组会ID
     * @return 行动项列表
     */
    List<ActionItem> selectByMeetingId(@Param("meetingId") String meetingId);
    
    /**
     * 根据条件查询行动项列表（支持 projectId 和 meetingId 筛选）
     * @param projectId 项目ID（可选）
     * @param meetingId 组会ID（可选）
     * @return 行动项列表
     */
    List<ActionItem> selectByConditions(@Param("projectId") String projectId, @Param("meetingId") String meetingId);
    
    /**
     * 根据ID查询行动项
     * @param id 行动项ID
     * @return 行动项对象
     */
    ActionItem selectById(@Param("id") String id);
    
    /**
     * 根据分配人ID查询行动项列表
     * @param assignedTo 分配人ID
     * @return 行动项列表
     */
    List<ActionItem> selectByAssignedTo(@Param("assignedTo") String assignedTo);
    
    /**
     * 根据状态查询行动项列表
     * @param status 状态（ToDo/Doing/Done）
     * @return 行动项列表
     */
    List<ActionItem> selectByStatus(@Param("status") String status);
    
    /**
     * 插入新行动项
     * @param actionItem 行动项对象
     * @return 影响行数（1表示插入成功）
     */
    int insert(ActionItem actionItem);
    
    /**
     * 根据ID更新行动项信息
     * @param actionItem 行动项对象（必须包含 id）
     * @return 影响行数（1表示更新成功，0表示行动项不存在）
     */
    int updateById(ActionItem actionItem);
    
    /**
     * 根据ID删除行动项
     * @param id 行动项ID
     * @return 影响行数（1表示删除成功，0表示行动项不存在）
     */
    int deleteById(@Param("id") String id);
    
    /**
     * 根据项目ID删除所有行动项
     * @param projectId 项目ID
     * @return 影响行数
     */
    int deleteByProjectId(@Param("projectId") String projectId);
}
