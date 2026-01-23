package org.example.ainust.service;

import org.example.ainust.dto.MeetingQueryRequest;
import org.example.ainust.dto.PageResult;
import org.example.ainust.entity.ActionItem;
import org.example.ainust.entity.Meeting;
import org.example.ainust.entity.MeetingRecord;
import org.example.ainust.entity.Project;
import org.example.ainust.entity.User;
import org.example.ainust.mapper.MeetingMapper;
import org.example.ainust.mapper.ProjectMapper;
import org.example.ainust.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 组会服务类
 */
@Service
public class MeetingService {
    
    @Autowired
    private MeetingMapper meetingMapper;
    
    @Autowired
    private ProjectMapper projectMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private MeetingRecordService meetingRecordService;
    
    @Autowired
    private ProjectActionItemService projectActionItemService;
    
    /**
     * 分页查询组会列表
     * @param queryRequest 查询请求
     * @return 分页结果
     */
    public PageResult<Meeting> queryMeetings(MeetingQueryRequest queryRequest) {
        // 设置默认值
        if (queryRequest.getPage() == null || queryRequest.getPage() < 1) {
            queryRequest.setPage(1);
        }
        if (queryRequest.getPageSize() == null || queryRequest.getPageSize() < 1) {
            queryRequest.setPageSize(10);
        }
        
        List<Meeting> meetings = meetingMapper.findByPages(queryRequest);
        Long total = meetingMapper.countByPages(queryRequest);
        Integer page = queryRequest.getPage();
        Integer pageSize = queryRequest.getPageSize();
        Long totalPages = (total + pageSize - 1) / pageSize;  // 向上取整
        Long totalElements = total;
        
        // 为每个组会填充关联数据
        for (Meeting meeting : meetings) {
            fillMeetingRelations(meeting);
        }
        
        return new PageResult<>(meetings, total, page, pageSize, totalPages, totalElements);
    }
    
    /**
     * 根据ID查询组会详情（包含关联数据）
     * @param id 组会ID
     * @return 组会对象
     */
    public Meeting getMeetingById(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("组会ID不能为空");
        }
        
        Meeting meeting = meetingMapper.selectById(id);
        if (meeting == null) {
            throw new RuntimeException("组会不存在: " + id);
        }
        
        // 填充关联数据
        fillMeetingRelations(meeting);
        
        return meeting;
    }
    
    /**
     * 填充组会的关联数据（项目、记录、行动项）
     * @param meeting 组会对象
     */
    private void fillMeetingRelations(Meeting meeting) {
        // 1. 查询关联的项目ID列表
        List<String> projectIds = meetingMapper.selectProjectIdsByMeetingId(meeting.getId());
        meeting.setRelatedProjects(projectIds);
        
        // 2. 查询项目名称列表
        List<String> projectNames = new ArrayList<>();
        for (String projectId : projectIds) {
            Project project = projectMapper.selectById(projectId);
            if (project != null) {
                projectNames.add(project.getName());
            }
        }
        meeting.setRelatedProjectNames(projectNames);
        
        // 3. 查询会议记录列表
        List<MeetingRecord> records = meetingRecordService.getRecordsByMeetingId(meeting.getId());
        meeting.setRecords(records);
        
        // 4. 查询行动项列表
        List<ActionItem> actionItems = projectActionItemService.getActionItemsByMeetingId(meeting.getId());
        meeting.setActionItems(actionItems);
    }
    
    /**
     * 创建组会
     * @param meeting 组会对象
     * @param relatedProjectIds 关联的项目ID列表
     * @param createdBy 创建者ID
     * @return 创建的组会对象
     */
    public Meeting createMeeting(Meeting meeting, List<String> relatedProjectIds, String createdBy) {
        // 1. 参数验证
        if (meeting == null) {
            throw new IllegalArgumentException("组会对象不能为空");
        }
        if (meeting.getDate() == null) {
            throw new IllegalArgumentException("组会日期不能为空");
        }
        if (meeting.getWeek() == null || meeting.getWeek().trim().isEmpty()) {
            throw new IllegalArgumentException("周次不能为空");
        }
        if (createdBy == null || createdBy.trim().isEmpty()) {
            throw new IllegalArgumentException("创建者ID不能为空");
        }
        
        // 2. 验证创建者是否存在
        User createdUser = userMapper.findById(createdBy);
        if (createdUser == null) {
            throw new RuntimeException("创建者不存在: " + createdBy);
        }
        
        // 3. 验证关联的项目是否存在（如果提供了）
        if (relatedProjectIds != null && !relatedProjectIds.isEmpty()) {
            for (String projectId : relatedProjectIds) {
                Project project = projectMapper.selectById(projectId);
                if (project == null) {
                    throw new RuntimeException("项目不存在: " + projectId);
                }
            }
        }
        
        // 4. 填充冗余字段和生成ID
        String meetingId = UUID.randomUUID().toString();
        meeting.setId(meetingId);
        meeting.setCreatedBy(createdBy);
        meeting.setCreatedByName(createdUser.getName());
        
        // 5. 插入组会
        int result = meetingMapper.insert(meeting);
        if (result != 1) {
            throw new RuntimeException("创建组会失败");
        }
        
        // 6. 插入关联项目（如果提供了）
        if (relatedProjectIds != null && !relatedProjectIds.isEmpty()) {
            for (String projectId : relatedProjectIds) {
                String id = UUID.randomUUID().toString();
                meetingMapper.insertMeetingProject(id, meetingId, projectId);
            }
        }
        
        // 7. 返回创建的组会
        return getMeetingById(meetingId);
    }
    
    /**
     * 更新组会
     * @param meeting 组会对象（必须包含 id）
     * @param relatedProjectIds 关联的项目ID列表（可选，如果提供则更新关联关系）
     * @return 是否更新成功
     */
    public boolean updateMeeting(Meeting meeting, List<String> relatedProjectIds) {
        // 1. 参数验证
        if (meeting == null) {
            throw new IllegalArgumentException("组会对象不能为空");
        }
        if (meeting.getId() == null || meeting.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("组会ID不能为空");
        }
        
        // 2. 检查组会是否存在
        Meeting existingMeeting = meetingMapper.selectById(meeting.getId());
        if (existingMeeting == null) {
            throw new RuntimeException("组会不存在: " + meeting.getId());
        }
        
        // 3. 验证关联的项目是否存在（如果提供了）
        if (relatedProjectIds != null && !relatedProjectIds.isEmpty()) {
            for (String projectId : relatedProjectIds) {
                Project project = projectMapper.selectById(projectId);
                if (project == null) {
                    throw new RuntimeException("项目不存在: " + projectId);
                }
            }
        }
        
        // 4. 更新组会
        int result = meetingMapper.updateById(meeting);
        if (result != 1) {
            return false;
        }
        
        // 5. 更新关联项目（如果提供了）
        if (relatedProjectIds != null) {
            // 删除旧的关联关系
            meetingMapper.deleteMeetingProjectsByMeetingId(meeting.getId());
            // 插入新的关联关系
            for (String projectId : relatedProjectIds) {
                String id = UUID.randomUUID().toString();
                meetingMapper.insertMeetingProject(id, meeting.getId(), projectId);
            }
        }
        
        return true;
    }
    
    /**
     * 删除组会
     * @param id 组会ID
     * @return 是否删除成功
     */
    public boolean deleteMeeting(String id) {
        // 1. 参数验证
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("组会ID不能为空");
        }
        
        // 2. 检查组会是否存在
        Meeting meeting = meetingMapper.selectById(id);
        if (meeting == null) {
            throw new RuntimeException("组会不存在: " + id);
        }
        
        // 3. 删除组会（关联数据会通过外键级联删除）
        int result = meetingMapper.deleteById(id);
        return result == 1;
    }
}
