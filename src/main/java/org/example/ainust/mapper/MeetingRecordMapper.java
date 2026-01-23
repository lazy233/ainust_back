package org.example.ainust.mapper;

import org.example.ainust.entity.MeetingRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MeetingRecordMapper {
    
    /**
     * 根据组会ID查询会议记录列表
     * @param meetingId 组会ID
     * @return 会议记录列表
     */
    List<MeetingRecord> selectByMeetingId(@Param("meetingId") String meetingId);
    
    /**
     * 根据ID查询会议记录
     * @param id 会议记录ID
     * @return 会议记录对象
     */
    MeetingRecord selectById(@Param("id") String id);
    
    /**
     * 插入新会议记录
     * @param record 会议记录对象
     * @return 影响行数（1表示插入成功）
     */
    int insert(MeetingRecord record);
    
    /**
     * 根据ID更新会议记录信息
     * @param record 会议记录对象（必须包含 id）
     * @return 影响行数（1表示更新成功，0表示会议记录不存在）
     */
    int updateById(MeetingRecord record);
    
    /**
     * 根据ID删除会议记录
     * @param id 会议记录ID
     * @return 影响行数（1表示删除成功，0表示会议记录不存在）
     */
    int deleteById(@Param("id") String id);
    
    /**
     * 根据组会ID删除所有会议记录
     * @param meetingId 组会ID
     * @return 影响行数
     */
    int deleteByMeetingId(@Param("meetingId") String meetingId);
}
