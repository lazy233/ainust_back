package org.example.ainust.service;

import org.example.ainust.entity.MeetingRecord;
import org.example.ainust.entity.Project;
import org.example.ainust.entity.User;
import org.example.ainust.mapper.MeetingMapper;
import org.example.ainust.mapper.MeetingRecordMapper;
import org.example.ainust.mapper.ProjectMapper;
import org.example.ainust.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * 会议记录服务类
 */
@Service
public class MeetingRecordService {
    
    @Autowired
    private MeetingRecordMapper meetingRecordMapper;
    
    @Autowired
    private MeetingMapper meetingMapper;
    
    @Autowired
    private ProjectMapper projectMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 根据组会ID查询会议记录列表
     * @param meetingId 组会ID
     * @return 会议记录列表
     */
    public List<MeetingRecord> getRecordsByMeetingId(String meetingId) {
        if (meetingId == null || meetingId.trim().isEmpty()) {
            throw new IllegalArgumentException("组会ID不能为空");
        }
        return meetingRecordMapper.selectByMeetingId(meetingId);
    }
    
    /**
     * 根据ID查询会议记录
     * @param id 会议记录ID
     * @return 会议记录对象
     */
    public MeetingRecord getRecordById(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("会议记录ID不能为空");
        }
        MeetingRecord record = meetingRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("会议记录不存在: " + id);
        }
        return record;
    }
    
    /**
     * 创建会议记录
     * @param record 会议记录对象
     * @param createdBy 创建者ID
     * @return 创建的会议记录对象
     */
    public MeetingRecord createRecord(MeetingRecord record, String createdBy) {
        // 1. 参数验证
        if (record == null) {
            throw new IllegalArgumentException("会议记录对象不能为空");
        }
        if (record.getMeetingId() == null || record.getMeetingId().trim().isEmpty()) {
            throw new IllegalArgumentException("组会ID不能为空");
        }
        if (record.getType() == null || record.getType().trim().isEmpty()) {
            throw new IllegalArgumentException("记录类型不能为空");
        }
        if (record.getTitle() == null || record.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        if (record.getContent() == null || record.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("内容不能为空");
        }
        if (createdBy == null || createdBy.trim().isEmpty()) {
            throw new IllegalArgumentException("创建者ID不能为空");
        }
        
        // 2. 验证组会是否存在
        if (meetingMapper.selectById(record.getMeetingId()) == null) {
            throw new RuntimeException("组会不存在: " + record.getMeetingId());
        }
        
        // 3. 验证分享人是否存在（如果提供了）
        if (record.getPresenterId() != null && !record.getPresenterId().trim().isEmpty()) {
            User presenter = userMapper.findById(record.getPresenterId());
            if (presenter == null) {
                throw new RuntimeException("分享人不存在: " + record.getPresenterId());
            }
            record.setPresenterName(presenter.getName());
        }
        
        // 4. 验证项目是否存在（如果提供了）
        if (record.getProjectId() != null && !record.getProjectId().trim().isEmpty()) {
            Project project = projectMapper.selectById(record.getProjectId());
            if (project == null) {
                throw new RuntimeException("项目不存在: " + record.getProjectId());
            }
            record.setProjectName(project.getName());
        }
        
        // 5. 填充冗余字段和生成ID
        String recordId = UUID.randomUUID().toString();
        record.setId(recordId);
        record.setCreatedBy(createdBy);
        
        // 6. 插入会议记录
        int result = meetingRecordMapper.insert(record);
        if (result != 1) {
            throw new RuntimeException("创建会议记录失败");
        }
        
        // 7. 返回创建的会议记录
        return getRecordById(recordId);
    }
    
    /**
     * 更新会议记录
     * @param record 会议记录对象（必须包含 id）
     * @return 是否更新成功
     */
    public boolean updateRecord(MeetingRecord record) {
        // 1. 参数验证
        if (record == null) {
            throw new IllegalArgumentException("会议记录对象不能为空");
        }
        if (record.getId() == null || record.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("会议记录ID不能为空");
        }
        
        // 2. 检查会议记录是否存在
        MeetingRecord existingRecord = meetingRecordMapper.selectById(record.getId());
        if (existingRecord == null) {
            throw new RuntimeException("会议记录不存在: " + record.getId());
        }
        
        // 3. 如果分享人改变，验证新分享人是否存在并更新分享人名称
        if (record.getPresenterId() != null && !record.getPresenterId().equals(existingRecord.getPresenterId())) {
            User presenter = userMapper.findById(record.getPresenterId());
            if (presenter == null) {
                throw new RuntimeException("分享人不存在: " + record.getPresenterId());
            }
            record.setPresenterName(presenter.getName());
        }
        
        // 4. 如果项目改变，验证新项目是否存在并更新项目名称
        if (record.getProjectId() != null && !record.getProjectId().equals(existingRecord.getProjectId())) {
            Project project = projectMapper.selectById(record.getProjectId());
            if (project == null) {
                throw new RuntimeException("项目不存在: " + record.getProjectId());
            }
            record.setProjectName(project.getName());
        }
        
        // 5. 更新会议记录
        int result = meetingRecordMapper.updateById(record);
        return result == 1;
    }
    
    /**
     * 删除会议记录
     * @param id 会议记录ID
     * @return 是否删除成功
     */
    public boolean deleteRecord(String id) {
        // 1. 参数验证
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("会议记录ID不能为空");
        }
        
        // 2. 检查会议记录是否存在
        MeetingRecord record = meetingRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("会议记录不存在: " + id);
        }
        
        // 3. 删除会议记录
        int result = meetingRecordMapper.deleteById(id);
        return result == 1;
    }
}
