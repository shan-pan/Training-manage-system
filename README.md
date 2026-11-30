# 企业内部培训管理系统

> 面向企业内部培训的「课程学习 + 班级管理 + 积分商城 + 社区互动」一体化平台
>
> 后端：Spring Boot 3.4.3 · MyBatis · JWT · MySQL 8 · Redis　｜　前端：Vue 3 · Element Plus · Vite（同仓库 [`frontend/`](frontend/)）

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MyBatis](https://img.shields.io/badge/MyBatis-3.0.4-red.svg)](https://mybatis.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Vue](https://img.shields.io/badge/Vue-3.5-42b883.svg)](https://vuejs.org/)
[![JDK](https://img.shields.io/badge/JDK-17%2B-orange.svg)](https://www.oracle.com/java/)

---

## ✨ 项目简介

本系统采用前后端分离架构，包含**教师端管理后台**与**学生端学习门户**两套界面，共用同一套 REST API。

- **教师端**：课程 / 章节 / 实践 / 班级 / 学生管理，资讯发布，话题答疑与采纳，课程评价与学生订单查询，数据看板，个人中心。
- **学生端**：课程商城与搜索、课程详情、购物车与积分结算、我的课程、订单、个人中心、每日签到、学习进度与积分明细、资讯、话题社区、实践报名、课程评价。
- **平台能力**：JWT 无状态鉴权与角色校验、Redis Bitmap 签到、统一积分账本、站内消息、内容风控记录、文件上传与静态资源访问、Swagger/OpenAPI 文档。

后端当前包含 **15 个业务模块、27 个 Controller、约 200 个 REST 接口、34 个 MyBatis Mapper、46 张数据表**。

---

## 🧱 技术栈

| 层次 | 技术选型 |
| :--- | :--- |
| 开发语言 | Java 17+ |
| 应用框架 | Spring Boot 3.4.3（Web / Security / Validation / Actuator / Data Redis） |
| 持久层 | MyBatis 3.0.4 + XML Mapper + PageHelper 1.4.6 |
| 数据库 | MySQL 8（`training_db`，库名可改） |
| 缓存 | Redis（签到 Bitmap、热门搜索 ZSet，非强依赖） |
| 认证 | JWT（jjwt 0.11.5，HS256，默认 24h）+ BCrypt |
| 接口文档 | springdoc-openapi 2.8.6（Swagger UI） |
| 工具 | Lombok、Maven |
| 前端 | Vue 3.5、Element Plus、Axios、Vue Router、Vite 6 |

---

## 🏗️ 系统架构

```mermaid
graph LR
    T[教师端 Web] -->|REST + JWT| API[Spring Boot :8080]
    S[学生端门户] -->|REST + JWT| API
    API --> DB[(MySQL 8<br/>training_db)]
    API --> R[(Redis<br/>签到 Bitmap / 热门搜索)]
    API --> FS[本地文件系统<br/>uploads/]
    API --> DOC[Swagger UI<br/>/swagger-ui/index.html]
```

请求链路：

```text
浏览器 → Vite Dev Server(/api、/uploads 代理) → Spring Boot :8080
       → JwtAuthenticationFilter(校验 token，写入 UserContext)
       → Controller(仅调用 Service 并返回 Result)
       → Service(AuthUtil 角色/归属校验 + 业务 + PageHelper)
       → Service(事务与业务规则) → MyBatis Mapper → MySQL / Redis
```

---

### 代码分层约定

- **Controller**：只负责接收 DTO/路径参数、调用 Service、返回 `Result<VO>`；不再注入 Mapper、不写业务逻辑、不直接取 `HttpServletRequest`。
- **当前用户**：`JwtAuthenticationFilter` 把 `userId` 写入 `UserContext`（ThreadLocal），Service 通过 `AuthUtil.currentUserId()` / `currentStudentId()` / `currentTeacherId()` 获取；请求结束由 Filter 统一 `clear()`。
- **鉴权**：`requireTeacher` / `requireSelfOrTeacher` / `requireCourseAccess` 等统一在 Service 的“用例方法”中调用；Service 之间的内部领域方法不鉴权，避免破坏内部调用。
- **DTO / VO**：请求 DTO 放 `modules/<module>/dto`，响应 VO 放 `modules/<module>/vo`；业务参数超过 3 个或使用 `@RequestBody Map` 时必须使用 DTO，接口不再返回 `Map<String,Object>`。
- **分页**：继续使用 PageHelper 的 `PageInfo<T>`，保持前端 `list/total/...` 契约。

## 📁 目录结构

```text
Training-manage-system-backend-master/
├── src/main/java/com/company/training/
│   ├── TrainingApplication.java          # 启动类（MapperScan / 事务）
│   ├── common/
│   │   ├── config/                       # Security / Web(CORS、静态资源) / Redis / MyBatis
│   │   ├── filter/                       # JwtAuthenticationFilter
│   │   ├── util/                         # AuthUtil、JwtUtil、UserContext
│   │   └── web/                          # Result、BusinessException、GlobalExceptionHandler
│   └── modules/
│       ├── auth/                         # 登录、BCrypt、JWT 签发
│       ├── teacher/                      # 教师资料与账号
│       ├── student/                      # 学生档案、组合建号、购课、班级课程
│       ├── course/                       # 课程、章节、分类、搜索、上下架
│       ├── clazz/                        # 班级、成员、班级课程、教师绑定
│       ├── practice/                     # 实践项目、学生报名
│       ├── order/                        # 购物车、订单、支付/取消/退款
│       ├── interaction/                  # 课程评价、收藏、点赞
│       ├── information/                  # 资讯、评论、点赞/收藏
│       ├── community/                    # 话题问答、回答、采纳、图片
│       ├── learning/                     # 签到、积分账本、学习进度
│       ├── dashboard/                    # 教师/平台看板统计
│       ├── message/                      # 站内信
│       ├── moderation/                   # 文本/图片违规处置
│       └── file/                         # 视频/图片/头像上传与删除
├── src/main/resources/
│   ├── application.yml                   # 数据源、Redis、上传、JWT、端口
│   ├── db/                               # schema.sql（建表）+ data.sql（初始化数据）
│   └── mapper/**/*.xml                   # MyBatis 映射
├── src/test/java/                        # 签到/进度/积分/消息单元测试
├── frontend/                             # Vue 3 教师端 + 学生端
├── uploads/                              # 运行期上传目录（相对项目根目录）
└── pom.xml
```

---

### 1. 环境要求

| 组件 | 版本 | 说明 |
| :--- | :--- | :--- |
| JDK | 17+ | Spring Boot 3.x 最低要求 |
| Maven | 3.6+ | 使用 `mvn` 构建 |
| MySQL | 8.0+ | 默认库名 `training_db` |
| Redis | 6+（推荐） | 签到 Bitmap、热门搜索；不可用时自动降级 |
| Node.js | 18+（推荐 20 LTS） | 仅前端需要 |

### 2. 初始化数据库

默认连接信息见 [`application.yml`](src/main/resources/application.yml)：`localhost:3306/training_db`，账号 `training_db`，密码 `123456`（**部署前请改为环境变量或本地配置**）。

```bash
# 1) 创建库与账号（示例）
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS training_db DEFAULT CHARSET utf8mb4;
CREATE USER IF NOT EXISTS 'training_db'@'localhost' IDENTIFIED BY '123456';
GRANT ALL PRIVILEGES ON training_db.* TO 'training_db'@'localhost'; FLUSH PRIVILEGES;"

# 2) 建表（46 张表，只含结构）
mysql -utraining_db -p training_db < src/main/resources/db/schema.sql

# 3) 写入初始化数据（重点覆盖课程、章节、实践、订单、评价等）
mysql -utraining_db -p training_db < src/main/resources/db/data.sql
```

| 脚本 | 作用 | 是否必须 |
| :--- | :--- | :--- |
| [`schema.sql`](src/main/resources/db/schema.sql) | 46 张表的完整建表语句，只含结构、不含数据 | 必须 |
| [`data.sql`](src/main/resources/db/data.sql) | 初始化数据：6 名教师、30 名学生、24 个分类、40 门课程、220 个章节、40 个实践、6 个班级、120 笔订单及评价/收藏/签到/资讯/话题等 | 建议 |

> `schema.sql` 适用于空数据库；执行前请确认目标库为空。
> `data.sql` 会先 `TRUNCATE` 全部 46 张表再写入，可重复执行。签到记录写在 `student_clock` 表；若 Redis 中尚无签到位，可调用 `POST /api/admin/checkin/rebuild?month=YYYY-MM` 重建，或等待新签到写入。

### 3. 关键配置

| 配置项 | 默认值                                            | 说明 |
| :--- |:-----------------------------------------------| :--- |
| `server.port` | `8080`                                         | 后端端口 |
| `spring.datasource.*` | `localhost:3306/training_db`                   | MySQL 连接 |
| `spring.data.redis.*` | `localhost:6379`，密码 `123456`                   | 支持 `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` 覆盖 |
| `jwt.secret` / `jwt.expiration` | 固定密钥 / `86400000`                              | **生产环境务必替换密钥** |
| `app.auth.enabled` | `true`                                         | 全局 token 校验开关（默认开启） |
| `app.checkin.*` | Bitmap 前缀、TTL 400 天、Redis 降级开关                 | 签到 |
| `file.upload.*` | `uploads/video`、`uploads/img`、`uploads/avatar` | 相对项目根目录 |
| `spring.servlet.multipart.*` | 单文件 520MB                                      | 视频上传上限 |

### 4. 启动后端

```bash
# 开发运行
mvn spring-boot:run

# 打包运行
mvn clean package -DskipTests
java -jar target/training-manage-system-2026-1.0-SNAPSHOT.jar
```

启动后：

- 服务地址：`http://localhost:8080`
- Swagger UI：`http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON：`http://localhost:8080/v3/api-docs`
- 健康检查：`http://localhost:8080/actuator/health`

### 5. 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认访问 `http://localhost:5173`。Vite 已把 `/api`、`/uploads` 代理到 `8080`，前端细节见 [frontend/README.md](frontend/README.md)。

测试账号（统一密码为 `123456`）：

| 端 | 入口 | 账号 |
| :--- | :--- | :--- |
| 教师端 | `/login` | `teacher1` / `teacher2` 等 |
| 学生端 | `/student/login` | `student1` / `student2` 等 |

### 6. 日志

后端默认输出 **INFO 级别、仅控制台** 日志，格式为：

```text
2026-11-26 10:30:15.123 INFO  [http-nio-8080-exec-1] c.c.t.m.a.s.i.AuthServiceImpl - 登录成功: username=teacher1, role=0, userId=1001
```

查看 SQL 或更详细日志：

```bash
# Windows PowerShell
$env:APP_LOG_LEVEL="DEBUG"; mvn spring-boot:run

# Linux / macOS / Git Bash
APP_LOG_LEVEL=DEBUG mvn spring-boot:run
```

`APP_LOG_LEVEL=DEBUG` 会同时打开应用 DEBUG 日志和 MyBatis Mapper 的 SQL/参数输出；默认 INFO 不打印 SQL。

> Windows 终端中文乱码时，先执行 `chcp 65001` 切到 UTF-8。

---


## 🔗 相关文档

- 前端说明与页面/路由清单：[frontend/README.md](frontend/README.md)
- 在线接口文档：`http://localhost:8080/swagger-ui/index.html`

---

<p align="center">企业内部培训管理系统 · 教师端 + 学生端 · Spring Boot 3 + Vue 3</p>
