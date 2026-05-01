# Byte Notes - 个人技术博客

一个简洁的技术博客系统，用于记录开发中遇到的问题和解决方案，以及个人项目展示。

## 技术栈

| 层 | 技术 |
|---|------|
| 后端 | Spring Boot 3.2.5 + MyBatis-Plus + SQLite |
| 前端 | Vue 3 + Vite + Element Plus |
| 编辑器 | Vditor (Markdown) |
| 认证 | JWT |

## 项目结构

```
byte-notes/
├── blog-api/          # Spring Boot 后端 (端口 8080)
├── blog-web/          # Vue 3 前端 (端口 3000)
└── README.md
```

## 快速启动

### 环境要求

- JDK 17+
- Maven 3.6+
- Node.js 18+

### 启动后端

```bash
cd blog-api
mvn clean package -DskipTests
java -jar target/blog-api-0.0.1-SNAPSHOT.jar
```

后端启动在 `http://localhost:8080`，首次启动会自动创建 SQLite 数据库。

### 启动前端

```bash
cd blog-web
npm install    # 首次需要
npm run dev
```

前端启动在 `http://localhost:3000`，API 请求会自动代理到后端。

## 功能

### 前台

- 📄 文章列表 - 分类筛选、标签筛选、关键词搜索
- 📖 文章详情 - Markdown 渲染、代码高亮、阅读量统计
- 🚀 项目展示 - 项目卡片、技术栈标签、GitHub/Demo 链接

### 后台 (/admin)

- ✏️ 文章管理 - 新建、编辑、删除、发布/草稿切换
- 📁 项目管理 - CRUD 操作
- 🔐 登录认证 - JWT Token

## 默认账号

| 用户名 | 密码 |
|--------|------|
| admin  | admin123 |

## API 接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /api/auth/login | 登录 | ❌ |
| GET | /api/articles | 文章列表(分页) | ❌ |
| GET | /api/articles/{id} | 文章详情 | ❌ |
| POST | /api/articles | 新建文章 | ✅ |
| PUT | /api/articles/{id} | 更新文章 | ✅ |
| DELETE | /api/articles/{id} | 删除文章 | ✅ |
| GET | /api/tags | 标签列表 | ❌ |
| GET | /api/categories | 分类列表 | ❌ |
| GET | /api/projects | 项目列表 | ❌ |
| POST | /api/projects | 新建项目 | ✅ |
| PUT | /api/projects/{id} | 更新项目 | ✅ |
| DELETE | /api/projects/{id} | 删除项目 | ✅ |

## 部署

### 后端部署

```bash
cd blog-api
mvn clean package -DskipTests
nohup java -jar target/blog-api-0.0.1-SNAPSHOT.jar --server.port=8080 > blog.log 2>&1 &
```

### 前端部署

```bash
cd blog-web
npm run build
# 将 dist/ 目录部署到 Nginx
```

Nginx 配置示例：

```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        root /path/to/blog-web/dist;
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://localhost:8080;
    }
}
```
