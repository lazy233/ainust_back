#!/bin/bash
# 快速修复数据库连接问题

echo "修复数据库连接配置..."

# 1. 修复 docker-compose.yml（确保只有一个 allowPublicKeyRetrieval=true）
sed -i 's/&allowPublicKeyRetrieval=true&allowPublicKeyRetrieval=true/&allowPublicKeyRetrieval=true/g' docker-compose.yml
sed -i 's/serverTimezone=Asia\/Shanghai$/serverTimezone=Asia\/Shanghai\&allowPublicKeyRetrieval=true/g' docker-compose.yml

# 2. 验证配置
echo ""
echo "当前配置："
grep "SPRING_DATASOURCE_URL" docker-compose.yml

# 3. 完全重启应用
echo ""
echo "重启应用..."
docker compose stop app
docker compose up -d app

# 4. 等待启动
echo "等待应用启动（10秒）..."
sleep 10

# 5. 检查环境变量
echo ""
echo "检查应用容器内的环境变量："
docker compose exec app env | grep SPRING_DATASOURCE_URL

# 6. 查看日志
echo ""
echo "应用日志（最后20行）："
docker compose logs --tail=20 app

echo ""
echo "修复完成！请测试："
echo "  curl http://localhost:8000/api/organizations"
