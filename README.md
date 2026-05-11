# 创作者平台 - Creator Platform

一个前后端分离的创作者入驻与内容发布平台，支持创作者入驻、作品发布、粉丝关注打赏、付费内容、评论互动和数据看板功能。

## 🛠 技术栈

- **Frontend**: Vue2 + ElementUI + Axios + Vue Router + Vuex
- **Backend**: Spring Boot 2.7 + MyBatis
- **Database**: MySQL 8.0

## 🚀 启动指南 (How to Run)

1. 确保 Docker Desktop 已启动
2. 在根目录执行：
```bash
docker compose up --build
```
3. 等待容器启动完成（首次构建约需 3-5 分钟）

## 🔗 服务地址 (Services)

- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8000
- **Database**: localhost:3306 (user: root / pass: root123)

## 🧪 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 创作者 | creator1 | 123456 |
| 普通用户 | user1 | 123456 |

## 📦 主要功能模块

### 1. 创作者入驻与作品发布
- 创作者申请入驻审核
- 作品（图文/视频）发布管理
- 作品编辑与删除

### 2. 粉丝关注与打赏
- 关注/取关创作者
- 打赏功能（虚拟货币）
- 粉丝列表管理

### 3. 付费内容设置
- 设置内容为免费/付费
- 付费内容解锁购买
- 收益统计

### 4. 评论互动
- 作品评论功能
- 评论回复
- 评论点赞

### 5. 数据看板
- 创作者数据统计
- 收益分析图表
- 粉丝增长趋势

## 📁 项目结构

```
taskId659/
├── backend/                 # Spring Boot 后端
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   ├── pom.xml
│   ├── Dockerfile
│   └── settings.xml
├── frontend/                # Vue2 前端
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   ├── views/
│   │   ├── router/
│   │   └── store/
│   ├── package.json
│   ├── Dockerfile
│   └── nginx.conf
├── mysql/
│   └── init.sql            # 数据库初始化脚本
├── docker-compose.yml
└── README.md
```

## 🔧 开发说明

### API 规范
- 遵循 RESTful API 设计规范
- 统一响应格式：`{ code: number, message: string, data: any }`

### 数据库设计
- 用户表 (users)
- 创作者表 (creators)
- 作品表 (works)
- 关注表 (follows)
- 打赏记录表 (tips)
- 评论表 (comments)
- 付费内容表 (paid_contents)
- 购买记录表 (purchases)
