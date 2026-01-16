package org.example.ainust.mapper;

import org.example.ainust.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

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
     * 检查邮箱是否已存在
     */
    boolean existsByEmail(@Param("email") String email);
}