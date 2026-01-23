package org.example.ainust.mapper;

import org.example.ainust.entity.Organization;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
@Mapper
public interface OrganizationMapper {

    List<Organization> selectAll();

    Organization selectById(@Param("id") String id);
    
    /**
     * 插入新组织
     * @param organization 组织对象
     * @return 影响行数（1表示插入成功）
     */
    int insert(Organization organization);
    
    /**
     * 根据ID更新组织信息
     * @param organization 组织对象（必须包含 id）
     * @return 影响行数（1表示更新成功，0表示组织不存在）
     */
    int updateById(Organization organization);
    
    /**
     * 根据ID删除组织
     * @param id 组织ID
     * @return 影响行数（1表示删除成功，0表示组织不存在）
     */
    int deleteById(@Param("id") String id);
    
    /**
     * 检查组织名称是否已存在（用于创建时验证）
     * @param name 组织名称
     * @return 是否存在
     */
    boolean existsByName(@Param("name") String name);
    
    /**
     * 检查组织名称是否已存在（排除指定ID，用于更新时验证）
     * @param name 组织名称
     * @param excludeId 排除的组织ID
     * @return 是否存在
     */
    boolean existsByNameExcludeId(@Param("name") String name, @Param("excludeId") String excludeId);

} 