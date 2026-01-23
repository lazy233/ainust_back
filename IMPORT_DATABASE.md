# 数据库导入指南

## 前提条件

1. 确保 SQL 文件已上传到服务器
2. 确保 Docker 容器正在运行
3. 确认数据库容器名称和配置

## 方法一：直接导入（推荐）

这是最简单直接的方法，适合文件已经在服务器上的情况。

```bash
# 方法1.1：使用 docker exec 直接导入
docker exec -i ainust_mysql mysql -uroot -p123456 aiust < database_migration_fixed.sql

# 或者如果密码不同，使用环境变量
docker exec -i ainust_mysql mysql -uroot -p${MYSQL_ROOT_PASSWORD} aiust < database_migration_fixed.sql
```

**注意**：`-i` 参数表示从标准输入读取，这样可以直接将文件内容传递给 MySQL。

## 方法二：先复制文件到容器再导入

如果方法一遇到问题，可以先将文件复制到容器内。

```bash
# 步骤1：复制 SQL 文件到容器
docker cp database_migration_fixed.sql ainust_mysql:/tmp/database_migration_fixed.sql

# 步骤2：在容器内执行导入
docker exec -i ainust_mysql mysql -uroot -p123456 aiust < /tmp/database_migration_fixed.sql

# 或者进入容器执行
docker exec -it ainust_mysql bash
mysql -uroot -p123456 aiust < /tmp/database_migration_fixed.sql
exit

# 步骤3：清理临时文件（可选）
docker exec ainust_mysql rm /tmp/database_migration_fixed.sql
```

## 方法三：使用管道方式

```bash
cat database_migration_fixed.sql | docker exec -i ainust_mysql mysql -uroot -p123456 aiust
```

## 方法四：进入容器交互式导入

```bash
# 进入容器
docker exec -it ainust_mysql bash

# 在容器内执行
mysql -uroot -p123456 aiust

# 在 MySQL 命令行中执行
source /tmp/database_migration_fixed.sql;
# 或者
\. /tmp/database_migration_fixed.sql

# 退出
exit
exit
```

## 验证导入结果

导入完成后，可以验证数据是否正确导入：

```bash
# 检查表是否创建成功
docker exec -it ainust_mysql mysql -uroot -p123456 aiust -e "SHOW TABLES;"

# 检查某个表的数据量
docker exec -it ainust_mysql mysql -uroot -p123456 aiust -e "SELECT COUNT(*) FROM users;"

# 检查中文数据是否正确
docker exec -it ainust_mysql mysql -uroot -p123456 aiust -e "SELECT name FROM users LIMIT 5;"
```

## 常见问题

### 1. 如果容器名称不同

查看容器名称：
```bash
docker ps | grep mysql
```

然后替换命令中的 `ainust_mysql` 为实际的容器名称。

### 2. 如果密码不同

查看 docker-compose.yml 中的 `MYSQL_ROOT_PASSWORD` 配置，或者使用：
```bash
docker exec -i ainust_mysql mysql -uroot -p你的密码 aiust < database_migration_fixed.sql
```

### 3. 如果数据库名称不同

查看 docker-compose.yml 中的 `MYSQL_DATABASE` 配置，替换命令中的 `aiust`。

### 4. 导入时出现字符编码问题

确保 MySQL 容器已配置正确的字符集（docker-compose.yml 中已配置）：
- `--character-set-server=utf8mb4`
- `--collation-server=utf8mb4_unicode_ci`

### 5. 导入时出现外键约束错误

SQL 文件开头已包含 `SET FOREIGN_KEY_CHECKS=0;`，如果仍有问题，可以手动执行：
```bash
docker exec -it ainust_mysql mysql -uroot -p123456 aiust -e "SET FOREIGN_KEY_CHECKS=0;"
```

## 完整导入示例

```bash
# 1. 确认容器运行状态
docker ps | grep mysql

# 2. 确认 SQL 文件位置
ls -lh database_migration_fixed.sql

# 3. 执行导入（推荐方法一）
docker exec -i ainust_mysql mysql -uroot -p123456 aiust < database_migration_fixed.sql

# 4. 验证导入结果
docker exec -it ainust_mysql mysql -uroot -p123456 aiust -e "SHOW TABLES; SELECT COUNT(*) as user_count FROM users;"
```

## 注意事项

1. **备份现有数据**：如果数据库中已有数据，导入前请先备份
2. **字符编码**：确保终端和文件编码都是 UTF-8
3. **文件路径**：确保 SQL 文件路径正确
4. **权限问题**：确保有执行 docker 命令的权限
