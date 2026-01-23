package org.example.ainust.service;

import org.example.ainust.dto.DirectionDTO;
import org.example.ainust.dto.PageResult;
import org.example.ainust.dto.ProjectCreateDTO;
import org.example.ainust.dto.ProjectMemberDTO;
import org.example.ainust.dto.ProjectQueryRequest;
import org.example.ainust.dto.ProjectResponseDTO;
import org.example.ainust.entity.Direction;
import org.example.ainust.entity.Project;
import org.example.ainust.entity.ProjectMember;
import org.example.ainust.mapper.DirectionMapper;
import org.example.ainust.mapper.ProjectDirectionMapper;
import org.example.ainust.mapper.ProjectMapper;
import org.example.ainust.mapper.ProjectMemberMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 项目服务类
 */
@Service
public class ProjectService {
    
    @Autowired
    private ProjectMapper projectMapper;
    @Autowired
    private ProjectMemberMapper projectMemberMapper;
    @Autowired
    private DirectionMapper directionMapper;
    @Autowired
    private ProjectDirectionMapper projectDirectionMapper;
    
    /**
     * 分页查询项目列表
     * @param queryRequest 查询请求（包含分页参数和筛选条件）
     * @return 分页结果
     */
    public PageResult<Project> queryProjects(ProjectQueryRequest queryRequest) {
        // TODO: 实现分页查询项目的逻辑，包括：
        // 1. 查询符合条件的项目列表（分页）
        // 2. 查询符合条件的总记录数
        // 3. 计算总页数
        // 4. 封装成分页结果返回
        List<Project> projects = projectMapper.findBypages(queryRequest);
        Long total = projectMapper.countByPages(queryRequest);
        Integer page = queryRequest.getPage();
        Integer pageSize = queryRequest.getPageSize();
        Long totalPages = total / pageSize;
        Long totalElements = total;
        return new PageResult<>(projects, total, page, pageSize, totalPages, totalElements);
    }
    
    /**
     * 根据ID查询项目
     * @param id 项目ID
     * @return 项目对象
     */
    public Project getProjectById(String id) {
        // TODO: 实现根据ID查询项目的逻辑
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new RuntimeException("Project not found");
        }
        return project;
    }
    
    /**
     * 根据ID查询项目详情（包含成员和方向信息）
     * @param id 项目ID
     * @return 项目响应DTO
     */
    public ProjectResponseDTO getProjectDetailById(String id) {
        // TODO: 实现查询项目详情的逻辑，包括：
        // 1. 查询项目基本信息
        // 2. 查询项目成员列表
        // 3. 查询项目研究方向列表
        // 4. 组装成 ProjectResponseDTO 返回
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new RuntimeException("Project not found");
        }
        
        // 查询项目成员并转换为 DTO
        List<ProjectMember> projectMembers = projectMemberMapper.selectByProjectId(id);
        List<ProjectMemberDTO> projectMemberDTOs = new ArrayList<>();
        for (ProjectMember projectMember : projectMembers) {
            ProjectMemberDTO projectMemberDTO = new ProjectMemberDTO();
            projectMemberDTO.setId(projectMember.getUserId());
            projectMemberDTO.setName(projectMember.getUserName());
            projectMemberDTO.setRole(projectMember.getRole());
            projectMemberDTOs.add(projectMemberDTO);
        }
        
        // 查询研究方向并转换为 DTO
        List<Direction> directions = directionMapper.selectByProjectId(id);
        List<DirectionDTO> directionDTOs = new ArrayList<>();
        for (Direction direction : directions) {
            DirectionDTO directionDTO = new DirectionDTO();
            directionDTO.setId(direction.getId());
            directionDTO.setName(direction.getName());
            directionDTOs.add(directionDTO);
        }
        
        // 组装 ProjectResponseDTO
        ProjectResponseDTO projectResponseDTO = new ProjectResponseDTO();
        projectResponseDTO.setId(project.getId());
        projectResponseDTO.setName(project.getName());
        projectResponseDTO.setDescription(project.getDescription());
        projectResponseDTO.setStatus(project.getStatus());
        projectResponseDTO.setCreatedBy(project.getCreatedBy());
        projectResponseDTO.setCreatedAt(project.getCreatedAt());
        projectResponseDTO.setUpdatedAt(project.getUpdatedAt());
        projectResponseDTO.setMembers(projectMemberDTOs);
        projectResponseDTO.setDirections(directionDTOs);
        
        return projectResponseDTO;
    }
    
    /**
     * 根据创建者ID查询项目列表
     * @param createdBy 创建者ID
     * @return 项目列表
     */
    public List<Project> getProjectsByCreatedBy(String createdBy) {
        if (createdBy == null || createdBy.trim().isEmpty()) {
            throw new IllegalArgumentException("创建者ID不能为空");
        }
        return projectMapper.selectByCreatedBy(createdBy);
    }
    
    /**
     * 根据状态查询项目列表
     * @param status 项目状态（active/archived）
     * @return 项目列表
     */
    public List<Project> getProjectsByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("项目状态不能为空");
        }
        return projectMapper.selectByStatus(status);
    }
    
    /**
     * 创建新项目
     * @param createDTO 创建项目请求DTO
     * @param createdBy 创建者ID（需要从安全上下文或参数中获取）
     * @return 项目响应DTO
     */
    public ProjectResponseDTO createProject(ProjectCreateDTO createDTO, String createdBy) {
        // 1. 参数验证
        if (createDTO == null) {
            throw new IllegalArgumentException("创建项目请求不能为空");
        }
        if (createDTO.getName() == null || createDTO.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("项目名称不能为空");
        }
        if (createdBy == null || createdBy.trim().isEmpty()) {
            throw new IllegalArgumentException("创建者ID不能为空");
        }
        
        // 2. 验证项目名称是否已存在
        if (projectMapper.existsByName(createDTO.getName())) {
            throw new RuntimeException("项目名称已存在: " + createDTO.getName());
        }
        
        // 3. 生成项目ID并创建项目基本信息
        String projectId = UUID.randomUUID().toString();
        Project project = new Project();
        project.setId(projectId);
        project.setName(createDTO.getName());
        project.setDescription(createDTO.getDescription());
        project.setStatus(createDTO.getStatus() != null && !createDTO.getStatus().trim().isEmpty() 
                         ? createDTO.getStatus() : "active");
        project.setCreatedBy(createdBy);
        
        int result = projectMapper.insert(project);
        if (result != 1) {
            throw new RuntimeException("创建项目失败");
        }
        
        // 4. 添加项目成员（如果有）
        if (createDTO.getMemberIds() != null && !createDTO.getMemberIds().isEmpty()) {
            for (String memberId : createDTO.getMemberIds()) {
                // 检查成员是否已存在
                if (!projectMemberMapper.existsByProjectIdAndUserId(projectId, memberId)) {
                    ProjectMember projectMember = new ProjectMember();
                    projectMember.setId(UUID.randomUUID().toString());
                    projectMember.setProjectId(projectId);
                    projectMember.setUserId(memberId);
                    projectMember.setRole(null); // 默认角色，可以根据需要设置
                    projectMemberMapper.insert(projectMember);
                }
            }
        }
        
        // 5. 添加项目研究方向（如果有）
        if (createDTO.getDirectionIds() != null && !createDTO.getDirectionIds().isEmpty()) {
            for (String directionId : createDTO.getDirectionIds()) {
                // 验证研究方向是否存在
                Direction direction = directionMapper.selectById(directionId);
                if (direction == null) {
                    throw new RuntimeException("研究方向不存在: " + directionId);
                }
                projectDirectionMapper.insert(
                    UUID.randomUUID().toString(),
                    projectId,
                    directionId
                );
            }
        }
        
        // 6. 返回项目详情
        return getProjectDetailById(projectId);
    }
    
    /**
     * 更新项目信息
     * @param project 项目对象（必须包含 id）
     * @return 是否更新成功
     */
    public boolean updateProject(Project project) {
        // 1. 参数验证
        if (project == null) {
            throw new IllegalArgumentException("项目对象不能为空");
        }
        if (project.getId() == null || project.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("项目ID不能为空");
        }
        
        // 2. 检查项目是否存在
        Project existingProject = projectMapper.selectById(project.getId());
        if (existingProject == null) {
            throw new RuntimeException("项目不存在: " + project.getId());
        }
        
        // 3. 如果项目名称改变，验证新名称是否已存在（排除当前项目ID）
        if (project.getName() != null && !project.getName().trim().isEmpty() 
            && !project.getName().equals(existingProject.getName())) {
            if (projectMapper.existsByNameExcludeId(project.getName(), project.getId())) {
                throw new RuntimeException("项目名称已存在: " + project.getName());
            }
        }
        
        // 4. 更新项目信息
        int result = projectMapper.updateById(project);
        return result == 1;
    }
    
    /**
     * 删除项目
     * @param id 项目ID
     * @return 是否删除成功
     */
    public boolean deleteProject(String id) {
        // 1. 参数验证
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("项目ID不能为空");
        }
        
        // 2. 检查项目是否存在
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new RuntimeException("项目不存在: " + id);
        }
        
        // 3. 删除关联的项目成员
        projectMemberMapper.deleteByProjectId(id);
        
        // 4. 删除关联的研究方向
        projectDirectionMapper.deleteByProjectId(id);
        
        // 5. 删除项目本身
        int result = projectMapper.deleteById(id);
        return result == 1;
    }
}
