package org.example.ainust.mapper;

import org.example.ainust.entity.AuditLog;
import org.apache.ibatis.annotations.Mapper;
import org.example.ainust.dto.AuditLogQueryRequest;
import java.util.List;

@Mapper
public interface AuditLogMapper {
    /**
     * 插入操作日志
     * @param auditLog 日志对象
     * @return 影响行数
     */
    int insert(AuditLog auditLog);

   // 分页查询日志列表
   List<AuditLog> selectByCondition(AuditLogQueryRequest request);
   
   // 统计符合条件的总记录数
   Long countByCondition(AuditLogQueryRequest request);
}