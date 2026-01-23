package org.example.ainust.service;

import org.example.ainust.dto.PageResult;
import org.example.ainust.dto.UserQueryRequst;
import org.example.ainust.entity.User;
import org.example.ainust.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserManegerservice {

    @Autowired
    UserMapper userMapper;


    public PageResult<User> queryPageUsers(UserQueryRequst request){
        // 1. 查询符合条件的用户列表（分页）
        List<User> list = userMapper.findBypages(request);
        
        // 2. 查询符合条件的总记录数（用于计算总页数）
        Long total = userMapper.countByPages(request);
        
        // 3. 计算总页数（向上取整）
        Long totalPages = (long) Math.ceil((double) total / request.getPageSize());
        
        // 4. 封装成分页结果返回
        return new PageResult<>(list, total, request.getPage(), request.getPageSize(), totalPages, total);
    }

    /**
     * 根据ID软删除用户（将 deleted 字段设置为 1）
     * @param id 用户ID
     * @return 是否删除成功
     */
    public boolean delbyId(String id){
        // MyBatis 的 update 返回影响行数，大于0表示删除成功
        return userMapper.delById(id) > 0;
    }

    /**
     * 根据ID更新用户信息
     * @param user 用户对象（必须包含 id）
     * @return 是否更新成功
     */
    public boolean upById(User user){
        // MyBatis 的 update 返回影响行数，大于0表示更新成功
        return userMapper.upById(user) > 0;
    }

}
