# Mulin OA 部署文档

本文档用于指导将 Mulin OA 部署到 Linux 云服务器，并提供本地开发、测试环境与生产环境的推荐做法。

## 1. 部署目标

当前项目包含以下部分：

- 后端服务：Spring Boot 3，多模块 Maven 工程
- 管理后台：Vue 3 + Vite
- 移动端：uni-app 骨架
- 基础依赖：MySQL、Redis、MinIO

推荐的一期部署方式：

- 一台 Linux 云服务器
- Docker + Docker Compose 启动 MySQL / Redis / MinIO
- 后端以 Jar 包方式运行
- 前端打包后由 Nginx 提供静态资源
- 域名通过 Nginx 反向代理到后端服务

## 2. 服务器建议配置

开发演示环境建议：

- 2 核 CPU
- 4 GB 内存
- 50 GB SSD
- Ubuntu 22.04 LTS 或 CentOS 7/8

生产初期建议：

- 4 核 CPU
- 8 GB 内存
- 100 GB SSD
- 独立公网 IP
- 已备案域名

## 3. 端口规划

建议统一规划如下：

- Nginx：`80` / `443`
- 后端应用：`1997`
- 前端静态站点：由 Nginx 承载
- MySQL：`3306`
- Redis：`6379`
- MinIO API：`9000`
- MinIO Console：`9001`

生产环境建议只对外开放：

- `80`
- `443`

数据库、Redis、MinIO 管理端口建议只允许内网访问。

## 4. 运行前准备

服务器上需安装：

- Git
- Docker
- Docker Compose
- JDK 17
- Maven 3.9+
- Nginx
- Node.js 18+

Ubuntu 常见安装命令可参考：

```bash
sudo apt update
sudo apt install -y git openjdk-17-jdk maven nginx
```

Docker 与 Docker Compose 建议按官方文档安装。

## 5. 项目目录建议

服务器推荐目录：

```text
/opt/mulin-oa/
  ├─ server/
  ├─ web-admin/
  ├─ mobile-app/
  ├─ db/
  ├─ docs/
  ├─ deploy/
  └─ docker-compose.yml
```

## 6. 拉取代码

```bash
cd /opt
git clone <你的 GitHub 仓库地址> mulin-oa
cd /opt/mulin-oa
```

## 7. 启动基础服务

```bash
docker compose up -d
```

检查容器状态：

```bash
docker ps
```

应至少包含：

- `mulin-oa-mysql`
- `mulin-oa-redis`
- `mulin-oa-minio`

## 8. 初始化数据库

当前 `docker-compose.yml` 已挂载：

- `db/schema.sql`

首次启动 MySQL 时会自动执行建表脚本。若数据库已存在且需要重新初始化，请谨慎清空数据库数据后再重建。

## 9. 后端部署

### 9.1 打包

```bash
cd /opt/mulin-oa/server
mvn -DskipTests clean package
```

### 9.2 生产配置建议

生产环境请重点覆盖以下变量：

- `DB_USERNAME`
- `DB_PASSWORD`
- `REDIS_HOST`
- `REDIS_PORT`
- `JWT_SECRET`

当前生产配置来源：

- `server/mulin-oa-admin/src/main/resources/application-prod.yml`
- 仓库示例环境文件：`.env.example`

### 9.3 启动方式

```bash
cd /opt/mulin-oa/server/mulin-oa-admin
java -jar target/mulin-oa-admin-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

推荐使用 `systemd` 托管。

示例服务文件：

```ini
[Unit]
Description=Mulin OA Backend
After=network.target docker.service

[Service]
Type=simple
WorkingDirectory=/opt/mulin-oa/server/mulin-oa-admin
Environment=DB_USERNAME=root
Environment=DB_PASSWORD=your_password
Environment=REDIS_HOST=127.0.0.1
Environment=REDIS_PORT=6379
Environment=JWT_SECRET=replace_with_strong_secret
ExecStart=/usr/bin/java -jar /opt/mulin-oa/server/mulin-oa-admin/target/mulin-oa-admin-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
Restart=always
RestartSec=5

[Install]
WantedBy=multi-user.target
```

仓库内也已提供现成示例文件：

- `deploy/systemd/mulin-oa-backend.service`

生效命令：

```bash
sudo systemctl daemon-reload
sudo systemctl enable mulin-oa-backend
sudo systemctl start mulin-oa-backend
sudo systemctl status mulin-oa-backend
```

## 10. 前端部署

### 10.1 打包

```bash
cd /opt/mulin-oa/web-admin
npm install
npm run build
```

如需在前端构建时指定正式接口地址，可先复制并修改：

- `web-admin/.env.production.example`

打包结果目录：

- `web-admin/dist`

### 10.2 部署到 Nginx

将前端静态文件部署到例如：

- `/var/www/mulin-oa-admin`

```bash
sudo mkdir -p /var/www/mulin-oa-admin
sudo cp -r /opt/mulin-oa/web-admin/dist/* /var/www/mulin-oa-admin/
```

## 11. Nginx 配置示例

```nginx
server {
    listen 80;
    server_name oa.example.com;

    root /var/www/mulin-oa-admin;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:1997/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    location /uploads/ {
        proxy_pass http://127.0.0.1:1997/uploads/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

仓库内也已提供现成示例文件：

- `deploy/nginx/mulin-oa.conf`

启用配置后执行：

```bash
sudo nginx -t
sudo systemctl reload nginx
```

## 12. HTTPS 建议

建议通过 Let’s Encrypt 配置 HTTPS：

```bash
sudo apt install -y certbot python3-certbot-nginx
sudo certbot --nginx -d oa.example.com
```

## 13. 文件上传与头像存储

当前本地文件上传目录配置：

- `server/mulin-oa-admin/data/uploads/`

后端通过 `/uploads/**` 对外暴露静态资源。

当前已支持：

- 审批佐证图片上传
- 签名图片保存
- 用户头像上传

生产环境建议后续升级为：

- MinIO 正式存储
- 上传路径按业务类型分目录
- 文件访问增加鉴权与签名 URL

## 14. 发布检查清单

上线前建议逐项确认：

- 数据库密码已修改
- `JWT_SECRET` 已改为强随机值
- Nginx 已配置 HTTPS
- MySQL / Redis / MinIO 端口不对公网开放
- 前端接口代理已指向正式域名
- 上传目录具备写权限
- 服务器时区为 `Asia/Shanghai`
- 自动备份策略已配置

## 15. 建议发布流程

建议按以下顺序执行：

1. 从 GitHub 拉取最新代码到服务器
2. 根据 `.env.example` 准备生产环境变量
3. 通过 `docker compose up -d` 启动 MySQL、Redis、MinIO
4. 执行后端 `mvn -DskipTests clean package`
5. 执行前端 `npm install && npm run build`
6. 将前端 `dist` 发布到 Nginx 站点目录
7. 启用 `deploy/systemd/mulin-oa-backend.service`
8. 启用 `deploy/nginx/mulin-oa.conf`
9. 配置 HTTPS 并完成回归验证

## 16. 常见问题

### 15.1 后端无法启动

优先检查：

- Java 版本是否为 17
- MySQL、Redis 是否已启动
- 环境变量是否正确
- 日志中是否存在数据库连接错误

### 15.2 前端打开空白

优先检查：

- 是否执行了 `npm install`
- 是否成功生成 `dist`
- Nginx 是否启用了 `try_files`
- `/api` 代理是否正确

### 15.3 上传图片后无法显示

优先检查：

- 后端 `/uploads/**` 静态资源映射是否生效
- 上传目录是否真实存在
- Nginx 是否转发了 `/uploads/`
- 文件权限是否正确

## 17. 后续优化建议

- 将后端部署改为 Docker 镜像化
- 将前端发布改为 CI 自动化部署
- 将文件上传切换到 MinIO 正式对象存储
- 增加多环境配置管理
- 增加数据库自动备份与日志轮转
