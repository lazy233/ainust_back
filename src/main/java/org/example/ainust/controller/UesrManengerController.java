package org.example.ainust.controller;

import org.example.ainust.common.Result;
import org.example.ainust.dto.PageResult;
import org.example.ainust.dto.UserQueryRequst;
import org.example.ainust.entity.User;
import org.example.ainust.service.UserManegerservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UesrManengerController {
    
    @Autowired
    private UserManegerservice userManegerservice;

    /**
     * 分页查询用户列表
     * GET /api/users?page=1&pageSize=10&role=PI&organization=xxx&email=xxx
     * 
     * @param page 页码（默认1）
     * @param pageSize 每页数量（默认10）
     * @param role 角色筛选（可选）
     * @param organization 组织ID筛选（可选）
     * @param email 邮箱筛选（可选，模糊查询）
     * @return 分页查询结果
     */
    @GetMapping("/list") // 最终路径为 /api/users/list
    public Result<PageResult<User>> queryUserPage(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String organization,
            @RequestParam(required = false) String email
    ) {
        try {
            // 1. 创建查询请求对象
            UserQueryRequst request = new UserQueryRequst();
            request.setPage(page);
            request.setPageSize(pageSize);
            request.setRole(role);
            request.setOrganization(organization);
            request.setEmail(email);
            
            // 2. 调用 Service 查询用户
            PageResult<User> pageResult = userManegerservice.queryPageUsers(request);
            
            // 3. 返回成功结果（使用统一的 Result 格式）
            return Result.success("查询成功", pageResult);
            
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }


    /**
     * 根据ID软删除用户（将 deleted 字段设置为 1，不会真正删除数据）
     * DELETE /api/users/{id}
     * 
     * @param id 用户ID（路径参数）
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable String id) {
        try {
            // 1. 调用 Service 软删除用户（更新 deleted 字段为 1）
            boolean success = userManegerservice.delbyId(id);
            
            // 2. 判断删除结果
            if (success) {
                return Result.success("删除成功", null);
            } else {
                return Result.badRequest("用户不存在或已被删除");
            }
            
        } catch (Exception e) {
            return Result.serverError("删除失败：" + e.getMessage());
        }
    }
    /**
     * 更新用户信息
     * POST /api/users/update
     * 
     * @param user 用户对象（必须包含 id，其他字段可选）
     * @return 更新结果
     */
    @PostMapping("/update")
    public Result<Void> upById(@RequestBody User user) {
        try {
            // 1. 参数验证：id 不能为空
            if (user == null || user.getId() == null || user.getId().trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }
            
            // 2. 调用 Service 更新用户
            boolean success = userManegerservice.upById(user);
            
            // 3. 判断更新结果
            if (success) {
                return Result.success("更新成功", null);
            } else {
                return Result.badRequest("用户不存在或已被删除");
            }
            
        } catch (Exception e) {
            return Result.serverError("更新失败：" + e.getMessage());
        }
    }


}
