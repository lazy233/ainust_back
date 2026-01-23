package org.example.ainust.mapper;

import org.example.ainust.dto.UserQueryRequst;
import org.example.ainust.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    /**
     * 根据邮箱查询用户
     */
    User findByEmail(@Param("email") String email);
    
    /**
     * 根据邮箱和组织ID查询用户（登录时需要验证组织）
     */
    User findByEmailAndOrganization(@Param("email") String email, 
                                     @Param("organizationId") String organizationId);
    
    /**
     * 根据ID查询用户
     */
    User findById(@Param("id") String id);
    
    /**
     * 插入新用户（注册）
     */
    int insert(User user);
    
    /**
     * 按照页数查用户（分页查询）
     */
    List<User> findBypages(UserQueryRequst query);
    
    /**
     * 统计符合条件的用户总数（用于分页）
     */
    Long countByPages(UserQueryRequst query);

    /**
     * 根据ID软删除用户（将 deleted 字段设置为 1）
     * @param id 用户ID
     * @return 影响行数（1表示删除成功，0表示用户不存在或已删除）
     */
    int delById(@Param("id") String id);


    /**
     * 根据ID更新用户信息
     * @param user 用户对象（必须包含 id）
     * @return 影响行数（1表示更新成功，0表示用户不存在或已删除）
     */
    int upById(User user);


    /**
     * 检查邮箱是否已存在
     */
    boolean existsByEmail(@Param("email") String email);
}