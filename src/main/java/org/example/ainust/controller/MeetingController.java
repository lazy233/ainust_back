package org.example.ainust.controller;

import org.example.ainust.annotation.AuditLog;
import org.example.ainust.common.Result;
import org.example.ainust.dto.MeetingQueryRequest;
import org.example.ainust.dto.PageResult;
import org.example.ainust.entity.Meeting;
import org.example.ainust.entity.MeetingRecord;
import org.example.ainust.service.MeetingRecordService;
import org.example.ainust.service.MeetingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 组会管理 Controller
 */
@RestController
@RequestMapping("/api/meetings")
public class MeetingController {
    
    @Autowired
    private MeetingService meetingService;
    
    @Autowired
    private MeetingRecordService meetingRecordService;
    
    /**
     * 获取组会列表（分页，支持筛选）
     * GET /api/meetings?page=1&pageSize=10&week=2024-03&title=xxx&startDate=xxx&endDate=xxx
     * 
     * @param page 页码（可选，默认1）
     * @param pageSize 每页数量（可选，默认10）
     * @param week 筛选特定周次（可选，YYYY-WW格式）
     * @param title 模糊搜索标题（可选）
     * @param startDate 开始日期（可选，ISO 8601格式）
     * @param endDate 结束日期（可选，ISO 8601格式）
     * @return 分页结果
     */
    @GetMapping
    public Result<PageResult<Meeting>> getMeetings(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String week,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            // 构建查询请求
            MeetingQueryRequest queryRequest = new MeetingQueryRequest();
            queryRequest.setPage(page);
            queryRequest.setPageSize(pageSize);
            queryRequest.setWeek(week);
            queryRequest.setTitle(title);
            queryRequest.setStartDate(startDate);
            queryRequest.setEndDate(endDate);
            
            PageResult<Meeting> result = meetingService.queryMeetings(queryRequest);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取组会详情
     * GET /api/meetings/{meetingId}
     * 
     * @param meetingId 组会ID
     * @return 组会详情
     */
    @GetMapping("/{meetingId}")
    public Result<Meeting> getMeeting(@PathVariable String meetingId) {
        try {
            Meeting meeting = meetingService.getMeetingById(meetingId);
            return Result.success("查询成功", meeting);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建组会
     * POST /api/meetings
     * 
     * @param meeting 组会对象
     * @param createdBy 创建者ID（从请求头获取，TODO: 实际应从安全上下文获取）
     * @return 创建的组会
     */
    @PostMapping
    @AuditLog(
        action = "create",
        resource = "Meeting",
        resourceId = "#result != null && #result.data != null ? #result.data.id : ''",
        details = "'{\"date\":\"' + (#meeting.date != null ? #meeting.date.toString() : '') + '\",\"week\":\"' + (#meeting.week != null ? #meeting.week : '') + '\",\"title\":\"' + (#meeting.title != null ? #meeting.title : '') + '\"}'"
    )
    public Result<Meeting> createMeeting(
            @RequestBody MeetingCreateRequest createRequest,
            @RequestHeader(value = "X-User-Id", required = false) String createdBy) {
        try {
            // 参数验证
            if (createRequest == null) {
                return Result.badRequest("组会信息不能为空");
            }
            
            // TODO: 从安全上下文获取当前用户ID，这里暂时从请求头获取
            if (createdBy == null || createdBy.trim().isEmpty()) {
                return Result.badRequest("创建者ID不能为空，请提供 X-User-Id 请求头");
            }
            
            // 构建 Meeting 对象
            Meeting meeting = new Meeting();
            meeting.setDate(createRequest.getDate());
            meeting.setWeek(createRequest.getWeek());
            meeting.setTitle(createRequest.getTitle());
            meeting.setSummary(createRequest.getSummary());
            meeting.setNotes(createRequest.getNotes());
            
            Meeting createdMeeting = meetingService.createMeeting(meeting, createRequest.getRelatedProjectIds(), createdBy);
            return Result.success("创建成功", createdMeeting);
            
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新组会
     * PUT /api/meetings/{meetingId}
     * 
     * @param meetingId 组会ID
     * @param updateRequest 更新请求
     * @return 更新结果
     */
    @PutMapping("/{meetingId}")
    @AuditLog(
        action = "edit",
        resource = "Meeting",
        resourceId = "#meetingId",
        details = "'{\"date\":\"' + (#updateRequest.date != null ? #updateRequest.date.toString() : '') + '\",\"week\":\"' + (#updateRequest.week != null ? #updateRequest.week : '') + '\",\"title\":\"' + (#updateRequest.title != null ? #updateRequest.title : '') + '\"}'"
    )
    public Result<Meeting> updateMeeting(
            @PathVariable String meetingId,
            @RequestBody MeetingUpdateRequest updateRequest) {
        try {
            // 参数验证
            if (updateRequest == null) {
                return Result.badRequest("组会信息不能为空");
            }
            
            // 构建 Meeting 对象
            Meeting meeting = new Meeting();
            meeting.setId(meetingId);
            meeting.setDate(updateRequest.getDate());
            meeting.setWeek(updateRequest.getWeek());
            meeting.setTitle(updateRequest.getTitle());
            meeting.setSummary(updateRequest.getSummary());
            meeting.setNotes(updateRequest.getNotes());
            
            // 调用 Service 更新组会
            boolean success = meetingService.updateMeeting(meeting, updateRequest.getRelatedProjectIds());
            
            // 判断更新结果
            if (success) {
                // 返回更新后的组会信息
                Meeting updated = meetingService.getMeetingById(meetingId);
                return Result.success("更新成功", updated);
            } else {
                return Result.serverError("更新失败");
            }
            
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除组会
     * DELETE /api/meetings/{meetingId}
     * 
     * @param meetingId 组会ID
     * @return 删除结果
     */
    @DeleteMapping("/{meetingId}")
    @AuditLog(
        action = "delete",
        resource = "Meeting",
        resourceId = "#meetingId",
        details = "'{\"id\":\"' + #meetingId + '\"}'"
    )
    public Result<Void> deleteMeeting(@PathVariable String meetingId) {
        try {
            // 调用 Service 删除组会
            boolean success = meetingService.deleteMeeting(meetingId);
            
            // 判断删除结果
            if (success) {
                return Result.success("删除成功", null);
            } else {
                return Result.badRequest("组会不存在或删除失败");
            }
            
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("删除失败：" + e.getMessage());
        }
    }
    
    // ==================== 会议记录相关接口 ====================
    
    /**
     * 获取组会的会议记录列表
     * GET /api/meetings/{meetingId}/records
     * 
     * @param meetingId 组会ID
     * @return 会议记录列表
     */
    @GetMapping("/{meetingId}/records")
    public Result<List<MeetingRecord>> getRecords(@PathVariable String meetingId) {
        try {
            List<MeetingRecord> records = meetingRecordService.getRecordsByMeetingId(meetingId);
            return Result.success("查询成功", records);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取会议记录详情
     * GET /api/meetings/{meetingId}/records/{recordId}
     * 
     * @param meetingId 组会ID
     * @param recordId 会议记录ID
     * @return 会议记录详情
     */
    @GetMapping("/{meetingId}/records/{recordId}")
    public Result<MeetingRecord> getRecord(
            @PathVariable String meetingId,
            @PathVariable String recordId) {
        try {
            MeetingRecord record = meetingRecordService.getRecordById(recordId);
            // 验证会议记录是否属于该组会
            if (!record.getMeetingId().equals(meetingId)) {
                return Result.badRequest("会议记录不属于该组会");
            }
            return Result.success("查询成功", record);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建会议记录
     * POST /api/meetings/{meetingId}/records
     * 
     * @param meetingId 组会ID
     * @param record 会议记录对象
     * @param createdBy 创建者ID（从请求头获取，TODO: 实际应从安全上下文获取）
     * @return 创建的会议记录
     */
    @PostMapping("/{meetingId}/records")
    @AuditLog(
        action = "create",
        resource = "MeetingRecord",
        resourceId = "#result != null && #result.data != null ? #result.data.id : ''",
        details = "'{\"meetingId\":\"' + #meetingId + '\",\"type\":\"' + (#record.type != null ? #record.type : '') + '\",\"title\":\"' + (#record.title != null ? #record.title : '') + '\"}'"
    )
    public Result<MeetingRecord> createRecord(
            @PathVariable String meetingId,
            @RequestBody MeetingRecord record,
            @RequestHeader(value = "X-User-Id", required = false) String createdBy) {
        try {
            // 参数验证
            if (record == null) {
                return Result.badRequest("会议记录信息不能为空");
            }
            
            // 确保组会ID一致
            record.setMeetingId(meetingId);
            
            // TODO: 从安全上下文获取当前用户ID，这里暂时从请求头获取
            if (createdBy == null || createdBy.trim().isEmpty()) {
                return Result.badRequest("创建者ID不能为空，请提供 X-User-Id 请求头");
            }
            
            MeetingRecord createdRecord = meetingRecordService.createRecord(record, createdBy);
            return Result.success("创建成功", createdRecord);
            
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新会议记录
     * PUT /api/meetings/{meetingId}/records/{recordId}
     * 
     * @param meetingId 组会ID
     * @param recordId 会议记录ID
     * @param record 会议记录对象（包含要更新的字段）
     * @return 更新结果
     */
    @PutMapping("/{meetingId}/records/{recordId}")
    @AuditLog(
        action = "edit",
        resource = "MeetingRecord",
        resourceId = "#recordId",
        details = "'{\"meetingId\":\"' + #meetingId + '\",\"type\":\"' + (#record.type != null ? #record.type : '') + '\",\"title\":\"' + (#record.title != null ? #record.title : '') + '\"}'"
    )
    public Result<MeetingRecord> updateRecord(
            @PathVariable String meetingId,
            @PathVariable String recordId,
            @RequestBody MeetingRecord record) {
        try {
            // 参数验证
            if (record == null) {
                return Result.badRequest("会议记录信息不能为空");
            }
            
            // 确保ID一致
            record.setId(recordId);
            record.setMeetingId(meetingId);
            
            // 调用 Service 更新会议记录
            boolean success = meetingRecordService.updateRecord(record);
            
            // 判断更新结果
            if (success) {
                // 返回更新后的会议记录信息
                MeetingRecord updated = meetingRecordService.getRecordById(recordId);
                return Result.success("更新成功", updated);
            } else {
                return Result.serverError("更新失败");
            }
            
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除会议记录
     * DELETE /api/meetings/{meetingId}/records/{recordId}
     * 
     * @param meetingId 组会ID
     * @param recordId 会议记录ID
     * @return 删除结果
     */
    @DeleteMapping("/{meetingId}/records/{recordId}")
    @AuditLog(
        action = "delete",
        resource = "MeetingRecord",
        resourceId = "#recordId",
        details = "'{\"meetingId\":\"' + #meetingId + '\",\"id\":\"' + #recordId + '\"}'"
    )
    public Result<Void> deleteRecord(
            @PathVariable String meetingId,
            @PathVariable String recordId) {
        try {
            // 验证会议记录是否属于该组会
            MeetingRecord record = meetingRecordService.getRecordById(recordId);
            if (!record.getMeetingId().equals(meetingId)) {
                return Result.badRequest("会议记录不属于该组会");
            }
            
            // 调用 Service 删除会议记录
            boolean success = meetingRecordService.deleteRecord(recordId);
            
            // 判断删除结果
            if (success) {
                return Result.success("删除成功", null);
            } else {
                return Result.badRequest("会议记录不存在或删除失败");
            }
            
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            return Result.serverError("删除失败：" + e.getMessage());
        }
    }
    
    // ==================== 内部类：请求DTO ====================
    
    /**
     * 创建组会请求DTO
     */
    public static class MeetingCreateRequest {
        private LocalDate date;
        private String week;
        private String title;
        private List<String> relatedProjectIds;
        private String summary;
        private String notes;
        
        // Getter 和 Setter
        public LocalDate getDate() {
            return date;
        }
        
        public void setDate(LocalDate date) {
            this.date = date;
        }
        
        public String getWeek() {
            return week;
        }
        
        public void setWeek(String week) {
            this.week = week;
        }
        
        public String getTitle() {
            return title;
        }
        
        public void setTitle(String title) {
            this.title = title;
        }
        
        public List<String> getRelatedProjectIds() {
            return relatedProjectIds;
        }
        
        public void setRelatedProjectIds(List<String> relatedProjectIds) {
            this.relatedProjectIds = relatedProjectIds;
        }
        
        public String getSummary() {
            return summary;
        }
        
        public void setSummary(String summary) {
            this.summary = summary;
        }
        
        public String getNotes() {
            return notes;
        }
        
        public void setNotes(String notes) {
            this.notes = notes;
        }
    }
    
    /**
     * 更新组会请求DTO
     */
    public static class MeetingUpdateRequest {
        private LocalDate date;
        private String week;
        private String title;
        private List<String> relatedProjectIds;
        private String summary;
        private String notes;
        
        // Getter 和 Setter
        public LocalDate getDate() {
            return date;
        }
        
        public void setDate(LocalDate date) {
            this.date = date;
        }
        
        public String getWeek() {
            return week;
        }
        
        public void setWeek(String week) {
            this.week = week;
        }
        
        public String getTitle() {
            return title;
        }
        
        public void setTitle(String title) {
            this.title = title;
        }
        
        public List<String> getRelatedProjectIds() {
            return relatedProjectIds;
        }
        
        public void setRelatedProjectIds(List<String> relatedProjectIds) {
            this.relatedProjectIds = relatedProjectIds;
        }
        
        public String getSummary() {
            return summary;
        }
        
        public void setSummary(String summary) {
            this.summary = summary;
        }
        
        public String getNotes() {
            return notes;
        }
        
        public void setNotes(String notes) {
            this.notes = notes;
        }
    }
}
