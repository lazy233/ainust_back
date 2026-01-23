-- 检查和修复排序规则冲突的 SQL 脚本
-- 执行前请先检查当前排序规则

-- 1. 检查 project_weekly_reports 表及相关表的排序规则
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    COLLATION_NAME,
    CHARACTER_SET_NAME
FROM 
    INFORMATION_SCHEMA.COLUMNS
WHERE 
    TABLE_SCHEMA = 'aiust'
    AND (
        (TABLE_NAME = 'project_weekly_reports' AND COLUMN_NAME IN ('id', 'project_id', 'created_by', 'week'))
        OR (TABLE_NAME = 'projects' AND COLUMN_NAME = 'id')
        OR (TABLE_NAME = 'users' AND COLUMN_NAME = 'id')
    )
ORDER BY TABLE_NAME, COLUMN_NAME;

-- 2. 修复 project_weekly_reports 表的排序规则，统一为 utf8mb4_0900_ai_ci
-- 注意：执行前请备份数据库
ALTER TABLE `project_weekly_reports` 
    MODIFY COLUMN `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    MODIFY COLUMN `project_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    MODIFY COLUMN `created_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    MODIFY COLUMN `week` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL;

-- 3. 如果 projects 表的 id 字段不是 utf8mb4_0900_ai_ci，也需要修复
-- ALTER TABLE `projects` 
--     MODIFY COLUMN `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL;

-- 4. 如果 users 表的 id 字段不是 utf8mb4_0900_ai_ci，也需要修复
-- ALTER TABLE `users` 
--     MODIFY COLUMN `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL;
