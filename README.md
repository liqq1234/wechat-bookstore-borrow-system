# 基于微信小程序的自助书店借阅管理系统

## 1. 项目简介
本项目是一个基于微信小程序、Vue3和SpringBoot开发的自助书店借阅管理系统。它旨在为用户提供便捷的自助借还书、充值余额、查看公告及互动交流平台，同时为管理员提供高效的一站式管理后台。

### 核心功能预览
- **用户端 (微信小程序)**: 首页展示、图书详情、自助借阅、余额充值、个人心愿单、我的订单、图书收藏、在线论坛、系统公告等。
- **管理端 (Web后台)**: 用户资料管理、图书分类及信息管理、借阅记录监控、充值记录管理、论坛帖子及评论审核、轮播图及公告发布等。

---

## 2. 技术架构
项目采用前后端分离的现代化架构，确保系统的高可用性和易维护性。

### 2.1 后端技术栈 (Backend) - `weixinxiaochengxushudian`
- **核心框架**: Spring Boot 
- **持久层框架**: MyBatis Plus (简化 SQL 开发)
- **数据库**: MySQL 5.7+
- **连接池**: Drupal / HikariCP
- **其它**: Maven 3.x, Tomcat 9

### 2.2 管理端技术栈 (Admin Frontend) - `admin_v3`
- **框架**: Vue 3.x (Composition API)
- **构建工具**: Vite
- **UI 组件库**: Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router

### 2.3 小程序端技术栈 (User Frontend) - `front`
- **跨平台框架**: Uni-app (Vue 3 版本)
- **UI 组件库**: @dcloudio/uni-ui
- **开发工具**: HBuilderX 或 VS Code

---

## 3. 环境准备
在运行项目前，请确保本地已安装并配置好以下环境：

| 环境/软件 | 建议版本 | 说明 |
| :--- | :--- | :--- |
| JDK | 1.8 | 必需 |
| MySQL | 5.7 或 8.0 | 必需 |
| Node.js | 16.x - 18.x | 必需 (用于前端开发) |
| Maven | 3.6+ | 必需 |
| 微信开发者工具 | 最新版 | 必需 (用于调试小程序) |

---

## 4. 详细配置说明

### 4.1 数据库配置
1. 创建数据库: `weixinxiaochengxushudian` (字符集选择 `utf8mb4`)。
2. 导入 SQL 文件: 在 `backend/weixinxiaochengxushudian/src/main/resources/sql/` 目录下找到最新的 SQL 文件并运行。
3. 修改后端配置: 
   - 打开 `backend/weixinxiaochengxushudian/src/main/resources/application.yml`。
   - 修改 `spring.datasource.username` 和 `password` 为你的 MySQL 账号密码。

### 4.2 前端基础配置
- **管理端 (admin_v3)**:
  - 接口配置: 检查 `src/utils/http.js` 或类似文件中的 `baseURL`，确保指向后端地址 `http://localhost:8989/weixinxiaochengxushudian/`。
- **小程序端 (front)**:
  - 接口配置: 检查 `src/utils/base.js` 中的 `url` 属性。

---

## 5. 快速启动

### 5.1 启动后端
1. 进入目录: `cd 代码/backend/weixinxiaochengxushudian`
2. 运行项目: 使用 IDE (IntelliJ IDEA) 重载 Maven 依赖后，运行 `WeixinxiaochengxushudianApplication.java` 中的 `main` 方法。
3. 验证: 访问 `http://localhost:8989/weixinxiaochengxushudian/` 看到相关报错或静态页面即代表服务已启动。

### 5.2 启动管理端 (Web)
1. 进入目录: `cd 代码/frontend/admin/admin_v3`
2. 安装依赖: `npm install`
3. 运行项目: `npm run dev`
4. 访问: 浏览器打开控制台输出的地址 (通常是 `http://localhost:5173`)。

### 5.3 启动小程序端 (Front)
1. 进入目录: `cd 代码/frontend/front`
2. 安装依赖: `npm install`
3. 编译运行:
   - **方式一 (推荐)**: 用 HBuilderX 打开目录，点击 "运行 -> 运行到小程序模拟器 -> 微信开发者工具"。
   - **方式二 (命令行)**: `npm run dev:mp-weixin`，然后用微信开发者工具导入生成的 `dist/dev/mp-weixin` 目录。

---

## 6. 系统目录结构
```text
代码/
├── backend/weixinxiaochengxushudian    # 后端项目源码
│   ├── src/main/java                   # Java 业务代码
│   └── src/main/resources              # 配置及 SQL 脚本
├── frontend/admin/admin_v3             # 管理端源码 (Vite+Vue3)
│   ├── src/views/                      # 页面组件
│   └── src/utils/                      # 工具类 (Axios拦截器等)
└── frontend/front                      # 小程序源码 (Uni-app)
    ├── src/pages/                      # 业务页面
    └── src/static/                     # 静态资源
```

---

## 7. 注意事项
- 登录账号提示: 管理员账号通常为 `admin` / `123456`，普通用户请在小程序端注册。
- 图片上传: 确保后端服务正常运行，否则头像和图书封面可能无法正常显示或上传。
- 跨域配置: 若在开发中遇到跨域问题，请检查 `backend` 中的 `config/CorsConfig.java`。

---
祝您开发顺利！如有疑问，请检查数据库连接及 Node.js 版本兼容性。
