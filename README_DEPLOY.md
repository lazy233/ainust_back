# 部署说明

## 📦 已完成的配置

✅ **Java 版本**: 已更新为 Java 17 (LTS 版本，更稳定)
✅ **Dockerfile**: 已配置使用 Java 17 镜像
✅ **pom.xml**: 已更新编译版本为 17
✅ **所有配置**: 已优化并测试

## 🚀 在服务器上部署步骤

### 1. 上传文件到服务器

```bash
# 使用 SCP 上传（在本地执行）
scp ainust_back_deploy_*.tar.gz root@your-server:/opt/

# 或者使用其他工具上传
```

### 2. 在服务器上解压

```bash
# SSH 登录服务器
ssh root@your-server

# 进入目录
cd /opt

# 解压文件
tar -xzf ainust_back_deploy_*.tar.gz

# 进入项目目录
cd ainust_back
```

### 3. 配置环境变量

```bash
# 复制环境变量模板
cp env.example .env

# 编辑配置文件（必须修改密码！）
nano .env
```

**重要配置**：
```env
MYSQL_ROOT_PASSWORD=你的强密码
MYSQL_USER=ainust_user
MYSQL_PASSWORD=你的应用密码
```

### 4. 配置 Docker 镜像源（解决拉取问题）

```bash
# 编辑 Docker 配置
sudo nano /etc/docker/daemon.json
```

**添加以下内容**：
```json
{
  "registry-mirrors": [
    "https://dockerproxy.com",
    "https://docker.nju.edu.cn"
  ],
  "dns": ["8.8.8.8", "114.114.114.114", "223.5.5.5"]
}
```

保存后重启：
```bash
sudo systemctl daemon-reload
sudo systemctl restart docker
```

### 5. 拉取 Docker 镜像

```bash
# 拉取 Java 17 镜像（应该更容易拉取）
docker pull openjdk:17-jdk-slim
docker pull maven:3.8-openjdk-17
docker pull mysql:8.0
```

### 6. 构建和启动

```bash
# 构建镜像
docker compose build

# 启动所有服务（后台运行）
docker compose up -d

# 查看服务状态
docker compose ps

# 查看日志
docker compose logs -f app
```

### 7. 验证部署

```bash
# 测试 API 接口
curl http://localhost:8000/api/organizations

# 如果返回 JSON 数据，说明部署成功！
```

## 📋 常用命令

```bash
# 查看日志
docker compose logs -f app

# 重启服务
docker compose restart

# 停止服务
docker compose stop

# 更新应用（重新构建）
docker compose build app
docker compose up -d app
```

## ⚠️ 注意事项

1. **必须修改密码**: 生产环境必须修改 `.env` 文件中的默认密码
2. **防火墙**: 确保服务器防火墙允许 8000 端口访问
3. **网络**: 如果镜像拉取失败，检查网络连接和镜像源配置

## 🆘 遇到问题？

查看以下文档：
- `DOCKER_TROUBLESHOOTING.md` - Docker 故障排查
- `QUICK_FIX_403.md` - 403 错误快速修复

---

**祝部署顺利！** 🎉
