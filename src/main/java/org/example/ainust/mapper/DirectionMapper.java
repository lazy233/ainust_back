package org.example.ainust.mapper;

import org.example.ainust.entity.Direction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 研究方向 Mapper 接口
 */
@Mapper
public interface DirectionMapper {
    
    /**
     * 根据项目ID查询研究方向列表（通过 project_directions 关联查询）
     * @param projectId 项目ID
     * @return 研究方向列表
     */
    List<Direction> selectByProjectId(@Param("projectId") String projectId);
    
    /**
     * 查询所有研究方向
     * @return 研究方向列表
     */
    List<Direction> selectAll();
    
    /**
     * 根据ID查询研究方向
     * @param id 研究方向ID
     * @return 研究方向对象
     */
    Direction selectById(@Param("id") String id);
    
    /**
     * 根据名称查询研究方向
     * @param name 研究方向名称
     * @return 研究方向对象
     */
    Direction selectByName(@Param("name") String name);
    
    /**
     * 插入新研究方向
     * @param direction 研究方向对象
     * @return 影响行数（1表示插入成功）
     */
    int insert(Direction direction);
    
    /**
     * 根据ID更新研究方向信息
     * @param direction 研究方向对象（必须包含 id）
     * @return 影响行数（1表示更新成功，0表示研究方向不存在）
     */
    int updateById(Direction direction);
    
    /**
     * 根据ID删除研究方向
     * @param id 研究方向ID
     * @return 影响行数（1表示删除成功，0表示研究方向不存在）
     */
    int deleteById(@Param("id") String id);
    
    /**
     * 检查研究方向名称是否已存在（用于创建时验证）
     * @param name 研究方向名称
     * @return 是否存在
     */
    boolean existsByName(@Param("name") String name);
    
    /**
     * 检查研究方向名称是否已存在（排除指定ID，用于更新时验证）
     * @param name 研究方向名称
     * @param excludeId 排除的研究方向ID
     * @return 是否存在
     */
    boolean existsByNameExcludeId(@Param("name") String name, @Param("excludeId") String excludeId);
}
