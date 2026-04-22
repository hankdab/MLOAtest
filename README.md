# Mulin OA

面向公司内外协同审批场景的 OA 系统，支持外部客户报事、内部采购申请、审批流转、手写电子签名、附件留痕、项目与预算管理，以及 Web / 小程序 / Android / iOS 多端接入。

## 当前能力

- 外部极简报事：外部用户只填写时间、类型、需求，系统自动流转到内部业务条线
- 内部采购申请：支持预设模板、采购明细、人力搬运费、其他附加费、附件上传
- 审批流：同意、驳回、退回、加签、抄送、审批时间线
- 电子签名：审批页直接弹出手写签名板
- 查询导出：按项目、类型、日期跨度、状态筛选，并支持批量导出
- 用户头像：用户可在右上角自己上传头像

## 项目结构

- `server/`：Spring Boot 3 后端，多模块结构
- `web-admin/`：Vue 3 + Vite + Element Plus 管理后台
- `mobile-app/`：uni-app 移动端与小程序骨架
- `db/`：数据库初始化脚本
- `docs/`：需求、架构、接口、页面与 UI 规范文档
- `deploy/`：生产环境示例配置
- `docker-compose.yml`：本地 MySQL / Redis / MinIO 启动编排

## 本地环境

- Java 17
- Maven 3.9+
- Node.js 18+
- Docker Desktop

## 默认端口

- 后端：`1997`
- 前端：`2026`
- MySQL：`3306`
- Redis：`6379`
- MinIO API：`9000`
- MinIO Console：`9001`

## 快速启动

### 1. 启动基础服务

```powershell
docker compose up -d
```

### 2. 启动后端

```powershell
cd server
mvn -DskipTests clean install
cd .\mulin-oa-admin
mvn spring-boot:run -Dspring-boot.run.mainClass=com.mulin.oa.MulinOaApplication
```

### 3. 启动前端

```powershell
cd web-admin
npm install
npm run dev -- --host 0.0.0.0
```

## 访问地址

- 前端首页：[http://127.0.0.1:2026](http://127.0.0.1:2026)
- 后端健康检查：[http://127.0.0.1:1997/api/health](http://127.0.0.1:1997/api/health)

## 数据库说明

- 初始化脚本：`db/schema.sql`
- 默认数据库名：`mulin_oa`
- 后端配置文件：`server/mulin-oa-admin/src/main/resources/application.yml`

## 已完成的核心文档

- `docs/requirements-summary.md`
- `docs/architecture-proposal.md`
- `docs/database-design.md`
- `docs/page-module-list.md`
- `docs/api-list.md`
- `docs/ui-style-guide.md`
- `docs/deployment-guide.md`
- `docs/release-notes-v0.1.0.md`

## 发布辅助文件

- `.env.example`
- `deploy/nginx/mulin-oa.conf`
- `deploy/systemd/mulin-oa-backend.service`
- `web-admin/.env.production.example`

## 推送到 GitHub

如果你已经在 GitHub 上创建了空仓库，可以直接执行：

```powershell
git init
git add .
git commit -m "feat: initialize mulin OA"
git branch -M main
git remote add origin <你的 GitHub 仓库地址>
git push -u origin main
```

如果你希望我下一步继续帮你，我可以直接把这个目录初始化成 Git 仓库、提交首个 commit，并把待推送状态整理好。
