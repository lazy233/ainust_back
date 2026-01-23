package org.example.ainust.service;

import java.util.List;

import org.example.ainust.entity.Organization;
import org.example.ainust.mapper.OrganizationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrganizationService {
    @Autowired
    private OrganizationMapper organizationMapper;

    public List<Organization> getOrganizations() {
        return organizationMapper.selectAll();
    }
    
    public Organization getOrganizationById(String id) {
        return organizationMapper.selectById(id);
    }
    
    /**
     * 创建新组织
     * @param organization 组织对象（必须包含 id 和 name）
     * @return 是否创建成功
     */
    public boolean createOrganization(Organization organization) {
        // 检查组织名称是否已存在
        if (organizationMapper.existsByName(organization.getName())) {
            throw new RuntimeException("组织名称已存在");
        }
        // 插入新组织
        return organizationMapper.insert(organization) > 0;
    }
    
    /**
     * 更新组织信息
     * @param organization 组织对象（必须包含 id）
     * @return 是否更新成功
     */
    public boolean updateOrganization(Organization organization) {
        // 如果更新了名称，检查新名称是否与其他组织冲突
        if (organization.getName() != null && !organization.getName().trim().isEmpty()) {
            if (organizationMapper.existsByNameExcludeId(organization.getName(), organization.getId())) {
                throw new RuntimeException("组织名称已存在");
            }
        }
        // 更新组织信息
        return organizationMapper.updateById(organization) > 0;
    }
    
    /**
     * 根据ID删除组织
     * @param id 组织ID
     * @return 是否删除成功
     */
    public boolean deleteOrganization(String id) {
        // 检查组织是否存在
        Organization org = organizationMapper.selectById(id);
        if (org == null) {
            return false;
        }
        // 删除组织（注意：如果有外键约束，可能会抛出异常）
        return organizationMapper.deleteById(id) > 0;
    }
 
}
