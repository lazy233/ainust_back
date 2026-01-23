package org.example.ainust.mapper;

import org.example.ainust.dto.MeetingQueryRequest;
import org.example.ainust.entity.Meeting;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MeetingMapper {
    
    /**
     * 分页查询组会列表（支持多条件筛选）
     * @param query 查询请求
     * @return 组会列表
     */
    List<Meeting> findByPages(MeetingQueryRequest query);
    
    /**
     * 统计符合条件的组会总数（用于分页）
     * @param query 查询请求
     * @return 总数
     */
    Long countByPages(MeetingQueryRequest query);
    
    /**
     * 根据ID查询组会
     * @param id 组会ID
     * @return 组会对象
     */
    Meeting selectById(@Param("id") String id);
    
    /**
     * 插入新组会
     * @param meeting 组会对象
     * @return 影响行数（1表示插入成功）
     */
    int insert(Meeting meeting);
    
    /**
     * 根据ID更新组会信息
     * @param meeting 组会对象（必须包含 id）
     * @return 影响行数（1表示更新成功，0表示组会不存在）
     */
    int updateById(Meeting meeting);
    
    /**
     * 根据ID删除组会
     * @param id 组会ID
     * @return 影响行数（1表示删除成功，0表示组会不存在）
     */
    int deleteById(@Param("id") String id);
    
    /**
     * 根据组会ID查询关联的项目ID列表
     * @param meetingId 组会ID
     * @return 项目ID列表
     */
    List<String> selectProjectIdsByMeetingId(@Param("meetingId") String meetingId);
    
    /**
     * 插入组会关联项目
     * @param meetingId 组会ID
     * @param projectId 项目ID
     * @return 影响行数
     */
    int insertMeetingProject(@Param("id") String id, @Param("meetingId") String meetingId, @Param("projectId") String projectId);
    
    /**
     * 根据组会ID删除所有关联项目
     * @param meetingId 组会ID
     * @return 影响行数
     */
    int deleteMeetingProjectsByMeetingId(@Param("meetingId") String meetingId);
}
