-- 修复排序规则冲突的完整 SQL 脚本
-- 请先执行检查语句，确认问题后再执行修复语句

-- ============================================
-- 第一步：检查当前排序规则
-- ============================================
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

-- ============================================
-- 第二步：修复 project_weekly_reports 表的排序规则
-- 统一为 utf8mb4_0900_ai_ci（与数据库默认一致）
-- ============================================
-- 注意：执行前请备份数据库！

ALTER TABLE `project_weekly_reports` 
    MODIFY COLUMN `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    MODIFY COLUMN `project_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    MODIFY COLUMN `created_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    MODIFY COLUMN `week` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL;

-- ============================================
-- 第三步：确保关联表的排序规则也一致
-- ============================================
-- 如果 projects 表的 id 字段不是 utf8mb4_0900_ai_ci，执行以下语句：
-- ALTER TABLE `projects` 
--     MODIFY COLUMN `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL;

-- 如果 users 表的 id 字段不是 utf8mb4_0900_ai_ci，执行以下语句：
-- ALTER TABLE `users` 
--     MODIFY COLUMN `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL;

-- ============================================
-- 第四步：验证修复结果
-- ============================================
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
