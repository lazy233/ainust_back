package org.example.ainust.service;

import org.example.ainust.entity.ActionItem;
import org.example.ainust.entity.Project;
import org.example.ainust.entity.User;
import org.example.ainust.mapper.ActionItemMapper;
import org.example.ainust.mapper.ProjectMapper;
import org.example.ainust.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 项目行动项服务类
 */
@Service
public class ProjectActionItemService {
    
    @Autowired
    private ActionItemMapper actionItemMapper;
    
    @Autowired
    private ProjectMapper projectMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 根据项目ID查询行动项列表
     * @param projectId 项目ID
     * @return 行动项列表
     */
    public List<ActionItem> getActionItemsByProjectId(String projectId) {
        if (projectId == null || projectId.trim().isEmpty()) {
            throw new IllegalArgumentException("项目ID不能为空");
        }
        return actionItemMapper.selectByProjectId(projectId);
    }
    
    /**
     * 根据组会ID查询行动项列表
     * @param meetingId 组会ID
     * @return 行动项列表
     */
    public List<ActionItem> getActionItemsByMeetingId(String meetingId) {
        if (meetingId == null || meetingId.trim().isEmpty()) {
            throw new IllegalArgumentException("组会ID不能为空");
        }
        return actionItemMapper.selectByMeetingId(meetingId);
    }
    
    /**
     * 根据条件查询行动项列表（支持 projectId 和 meetingId 筛选）
     * @param projectId 项目ID（可选）
     * @param meetingId 组会ID（可选）
     * @return 行动项列表
     */
    public List<ActionItem> getActionItemsByConditions(String projectId, String meetingId) {
        // 至少需要提供一个筛选条件
        if ((projectId == null || projectId.trim().isEmpty()) 
            && (meetingId == null || meetingId.trim().isEmpty())) {
            throw new IllegalArgumentException("至少需要提供项目ID或组会ID");
        }
        return actionItemMapper.selectByConditions(projectId, meetingId);
    }
    
    /**
     * 根据ID查询行动项
     * @param id 行动项ID
     * @return 行动项对象
     */
    public ActionItem getActionItemById(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("行动项ID不能为空");
        }
        ActionItem actionItem = actionItemMapper.selectById(id);
        if (actionItem == null) {
            throw new RuntimeException("行动项不存在: " + id);
        }
        return actionItem;
    }
    
    /**
     * 根据分配人ID查询行动项列表
     * @param assignedTo 分配人ID
     * @return 行动项列表
     */
    public List<ActionItem> getActionItemsByAssignedTo(String assignedTo) {
        if (assignedTo == null || assignedTo.trim().isEmpty()) {
            throw new IllegalArgumentException("分配人ID不能为空");
        }
        return actionItemMapper.selectByAssignedTo(assignedTo);
    }
    
    /**
     * 根据状态查询行动项列表
     * @param status 状态（ToDo/Doing/Done）
     * @return 行动项列表
     */
    public List<ActionItem> getActionItemsByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("状态不能为空");
        }
        return actionItemMapper.selectByStatus(status);
    }
    
    /**
     * 创建行动项
     * @param actionItem 行动项对象
     * @param createdBy 创建者ID
     * @return 创建的行动项对象
     */
    public ActionItem createActionItem(ActionItem actionItem, String createdBy) {
        // 1. 参数验证
        if (actionItem == null) {
            throw new IllegalArgumentException("行动项对象不能为空");
        }
        // projectId 和 meetingId 至少需要提供一个
        if ((actionItem.getProjectId() == null || actionItem.getProjectId().trim().isEmpty()) 
            && (actionItem.getMeetingId() == null || actionItem.getMeetingId().trim().isEmpty())) {
            throw new IllegalArgumentException("项目ID和组会ID至少需要提供一个");
        }
        if (actionItem.getTitle() == null || actionItem.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        if (actionItem.getAssignedTo() == null || actionItem.getAssignedTo().trim().isEmpty()) {
            throw new IllegalArgumentException("分配人ID不能为空");
        }
        if (createdBy == null || createdBy.trim().isEmpty()) {
            throw new IllegalArgumentException("创建者ID不能为空");
        }
        
        // 2. 验证项目是否存在（如果提供了 projectId）
        if (actionItem.getProjectId() != null && !actionItem.getProjectId().trim().isEmpty()) {
            Project project = projectMapper.selectById(actionItem.getProjectId());
            if (project == null) {
                throw new RuntimeException("项目不存在: " + actionItem.getProjectId());
            }
            actionItem.setProjectName(project.getName());
        }
        
        // 3. 验证分配人是否存在
        User assignedUser = userMapper.findById(actionItem.getAssignedTo());
        if (assignedUser == null) {
            throw new RuntimeException("分配人不存在: " + actionItem.getAssignedTo());
        }
        
        // 4. 验证创建者是否存在
        User createdUser = userMapper.findById(createdBy);
        if (createdUser == null) {
            throw new RuntimeException("创建者不存在: " + createdBy);
        }
        
        // 5. 填充冗余字段和生成ID
        String actionItemId = UUID.randomUUID().toString();
        actionItem.setId(actionItemId);
        // projectName 已在上面设置（如果提供了 projectId）
        actionItem.setAssignedToName(assignedUser.getName());
        actionItem.setCreatedBy(createdBy);
        actionItem.setCreatedByName(createdUser.getName());
        
        // 6. 设置默认状态
        if (actionItem.getStatus() == null || actionItem.getStatus().trim().isEmpty()) {
            actionItem.setStatus("ToDo");
        }
        
        // 7. 插入行动项
        int result = actionItemMapper.insert(actionItem);
        if (result != 1) {
            throw new RuntimeException("创建行动项失败");
        }
        
        // 8. 返回创建的行动项
        return getActionItemById(actionItemId);
    }
    
    /**
     * 更新行动项
     * @param actionItem 行动项对象（必须包含 id）
     * @return 是否更新成功
     */
    public boolean updateActionItem(ActionItem actionItem) {
        // 1. 参数验证
        if (actionItem == null) {
            throw new IllegalArgumentException("行动项对象不能为空");
        }
        if (actionItem.getId() == null || actionItem.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("行动项ID不能为空");
        }
        
        // 2. 检查行动项是否存在
        ActionItem existingActionItem = actionItemMapper.selectById(actionItem.getId());
        if (existingActionItem == null) {
            throw new RuntimeException("行动项不存在: " + actionItem.getId());
        }
        
        // 3. 如果项目ID改变，验证新项目是否存在并更新项目名称
        if (actionItem.getProjectId() != null && !actionItem.getProjectId().equals(existingActionItem.getProjectId())) {
            Project project = projectMapper.selectById(actionItem.getProjectId());
            if (project == null) {
                throw new RuntimeException("项目不存在: " + actionItem.getProjectId());
            }
            actionItem.setProjectName(project.getName());
        }
        
        // 4. 如果分配人改变，验证新分配人是否存在并更新分配人名称
        if (actionItem.getAssignedTo() != null && !actionItem.getAssignedTo().equals(existingActionItem.getAssignedTo())) {
            User assignedUser = userMapper.findById(actionItem.getAssignedTo());
            if (assignedUser == null) {
                throw new RuntimeException("分配人不存在: " + actionItem.getAssignedTo());
            }
            actionItem.setAssignedToName(assignedUser.getName());
        }
        
        // 5. 如果状态更新为 Done，设置完成时间
        if (actionItem.getStatus() != null && "Done".equals(actionItem.getStatus()) 
            && !"Done".equals(existingActionItem.getStatus())) {
            actionItem.setCompletedAt(LocalDateTime.now());
        } else if (actionItem.getStatus() != null && !"Done".equals(actionItem.getStatus()) 
            && "Done".equals(existingActionItem.getStatus())) {
            // 如果从 Done 改为其他状态，清除完成时间
            actionItem.setCompletedAt(null);
        }
        
        // 6. 更新行动项
        int result = actionItemMapper.updateById(actionItem);
        return result == 1;
    }
    
    /**
     * 删除行动项
     * @param id 行动项ID
     * @return 是否删除成功
     */
    public boolean deleteActionItem(String id) {
        // 1. 参数验证
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("行动项ID不能为空");
        }
        
        // 2. 检查行动项是否存在
        ActionItem actionItem = actionItemMapper.selectById(id);
        if (actionItem == null) {
            throw new RuntimeException("行动项不存在: " + id);
        }
        
        // 3. 删除行动项
        int result = actionItemMapper.deleteById(id);
        return result == 1;
    }
    
    /**
     * 根据项目ID删除所有行动项
     * @param projectId 项目ID
     * @return 是否删除成功
     */
    public boolean deleteActionItemsByProjectId(String projectId) {
        // 1. 参数验证
        if (projectId == null || projectId.trim().isEmpty()) {
            throw new IllegalArgumentException("项目ID不能为空");
        }
        
        // 2. 删除所有行动项
        int result = actionItemMapper.deleteByProjectId(projectId);
        return result >= 0; // 可能为0（没有行动项），也算成功
    }
}
